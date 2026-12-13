package com.evilis.apollo.data

import java.text.NumberFormat
import java.util.Locale

// Regras portadas do JavaScript do dashboard.py, para o app mostrar os mesmos números.

private val LOCALE_BR: Locale = Locale.forLanguageTag("pt-BR")
private val MESES = listOf("jan", "fev", "mar", "abr", "mai", "jun", "jul", "ago", "set", "out", "nov", "dez")
private val MESES_LONGOS = listOf(
    "Janeiro", "Fevereiro", "Março", "Abril", "Maio", "Junho",
    "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro",
)

fun brl(v: Double?): String = if (v == null) "?" else NumberFormat.getCurrencyInstance(LOCALE_BR).format(v)

fun brl0(v: Double): String = NumberFormat.getCurrencyInstance(LOCALE_BR).apply { maximumFractionDigits = 0 }.format(v)

/** "2026-12" -> "dez/26" */
fun nomeMes(mes: String): String {
    val i = mes.substring(5, 7).toIntOrNull() ?: return mes
    return MESES[i - 1] + "/" + mes.substring(2, 4)
}

/** "2026-12" -> "Dezembro" */
fun nomeMesLongo(mes: String): String = mes.substring(5, 7).toIntOrNull()?.let { MESES_LONGOS[it - 1] } ?: mes

/** "2026-12-10" -> "10/12/2026" */
fun dataBR(data: String): String = data.split('-').reversed().joinToString("/")

/** Igual ao numBR do painel: "R$ 4.847,01 (de R$ 32.278)" -> 4847.01 */
fun numBR(s: String?): Double? {
    if (s.isNullOrBlank()) return null
    var t = s.replace(Regex("""R\$|~|\(.*?\)"""), "").trim()
    if (t.contains(',') || Regex("""^\d{1,3}(\.\d{3})+$""").matches(t)) t = t.replace(".", "").replace(',', '.')
    return Regex("""-?[\d.]+""").find(t)?.value?.toDoubleOrNull()
}

/** Meses completos o bastante para comparar: os que têm renda. */
fun Dados.mesesComRenda(): List<ResumoMes> = resumo.filter { it.renda > 0 }

fun Dados.mesParcial(mes: String): Boolean = ultimo_lancamento.startsWith(mes)

/** Soma dos saldos do Home.md (os com ~ são estimativa). */
fun Dados.caixa(): Double = saldos.mapNotNull { it.saldo }.sum()

/** Legenda do KPI "Dinheiro nas contas". Painel (dashboard.py, JS de #k-saldo): conta só saldos > 0. */
fun Dados.detalheCaixa(): String {
    val positivas = saldos.filter { (it.saldo ?: 0.0) > 0 }
    return if (positivas.isEmpty()) "Soma dos saldos do Home.md (os com ~ são estimativa)"
    else "${positivas.size} contas com saldo · valores com ~ são estimativa"
}

/** Cabeçalho das tarefas. Painel (dashboard.py, JS de #tarefas .hd): "N pendentes · M feitas". */
fun Dados.resumoTarefas(): String {
    val feitas = tarefas.count { it.feita }
    return "${tarefas.size - feitas} pendentes · $feitas feitas"
}

private val NOMES_MES_LONGO = listOf(
    "Janeiro", "Fevereiro", "Março", "Abril", "Maio", "Junho",
    "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro",
)

private fun Meta.concluidaPeloStatus(): Boolean = Regex("conclu", RegexOption.IGNORE_CASE).containsMatchIn(status)

/**
 * Frase do topo da Visão geral. Painel (dashboard.py, JS de #finding): sobra do último mês com renda,
 * "Dívidas atrasadas quitadas." quando todas as metas "Quitar…" estão concluídas e a primeira meta
 * em aberto com alvo, na ordem do arquivo.
 */
fun Dados.fraseDoMes(): String? {
    val ultimo = mesesComRenda().lastOrNull() ?: return null
    val sobra = ultimo.renda - ultimo.consumo
    val nome = NOMES_MES_LONGO[ultimo.mes.substring(5, 7).toInt() - 1]
    val sb = StringBuilder()
    sb.append(nome).append(if (mesParcial(ultimo.mes)) " até agora: " else ": ")
    sb.append(if (sobra >= 0) "sobraram " else "faltaram ").append(brl0(kotlin.math.abs(sobra)))
    sb.append(" (renda ").append(brl0(ultimo.renda)).append(" − consumo ").append(brl0(ultimo.consumo)).append(").")
    val quitar = metas.filter { it.nome.startsWith("Quitar") }
    if (quitar.isNotEmpty() && quitar.all { it.concluidaPeloStatus() }) sb.append(" Dívidas atrasadas quitadas.")
    metas.firstOrNull { !it.concluidaPeloStatus() && (it.alvo ?: 0.0) > 0 }?.let { sb.append(" Próxima meta: ").append(it.nome).append('.') }
    return sb.toString()
}

/** Nota sob o gráfico renda × consumo. Painel (dashboard.py, JS de #evolucao). */
fun notaGrafico(ultimoParcial: Boolean): String =
    "Linha verde/vermelha = sobra do mês. " + (if (ultimoParcial) "* mês em andamento. " else "") +
        "Julho fica fora: só há compras do cartão."

/** O Orçamento.md tem dois tetos: até março/2027 e a partir de abril/2027. */
fun faseTeto(mes: String): Int = if (mes < "2027-04") 0 else 1

data class LinhaTeto(val categoria: String, val gasto: Double, val teto: Double?) {
    val estourou: Boolean get() = teto != null && gasto > teto
}

fun Dados.tetosDoMes(mes: String): List<LinhaTeto> {
    val r = resumo.firstOrNull { it.mes == mes } ?: return emptyList()
    val fase = faseTeto(mes)
    return (tetos.keys + r.cat.keys).distinct()
        .map { c -> LinhaTeto(c, r.cat[c] ?: 0.0, tetos[c]?.getOrNull(fase)) }
        .sortedWith(compareByDescending<LinhaTeto> { it.gasto }.thenByDescending { it.teto ?: 0.0 })
}

fun Dados.metaDaDivida(d: Map<String, String>): Meta? = metas.firstOrNull { it.nome == d["metas"].orEmpty().trim() }

fun Dados.dividaQuitada(d: Map<String, String>): Boolean = metaDaDivida(d)?.concluida == true

/** Metas em aberto, na ordem do plano. */
fun Dados.proximasMetas(): List<Meta> = metas.filter { !it.concluida }.sortedWith(compareBy({ it.ordem }, { it.nome }))

fun Dados.metaAtual(): Meta? = proximasMetas().firstOrNull { (it.alvo ?: 0.0) > 0 }

/** O cartão de dívida da visão geral, com a mesma lógica do painel web. */
data class KpiDivida(val rotulo: String, val valor: String, val detalhe: String, val positivo: Boolean)

fun Dados.kpiDivida(): KpiDivida {
    val abertas = dividas.filterNot { dividaQuitada(it) }
    if (dividas.isNotEmpty() && abertas.isEmpty()) {
        val nm = metaAtual()
        if (nm != null) {
            val alvo = nm.alvo ?: 0.0
            return KpiDivida(
                "Meta de agora", "${(nm.progresso * 100).toInt()}%",
                "${nm.nome}: ${brl0(nm.atual)} de ${brl0(alvo)} · dívidas atrasadas já quitadas", true,
            )
        }
        val pago = dividas.sumOf { metaDaDivida(it)?.alvo ?: 0.0 }
        return KpiDivida("Dívidas atrasadas", "Quitadas ✓", "Pago ${brl(pago)}", true)
    }
    val total = abertas.sumOf { numBR(it["à vista"]) ?: 0.0 }
    val guardado = abertas.sumOf { metaDaDivida(it)?.atual ?: 0.0 }
    return KpiDivida(
        "Dívidas atrasadas (à vista)", brl(total),
        "Já separado: ${brl(guardado)} · falta ${brl(maxOf(total - guardado, 0.0))}", false,
    )
}

/** Tipos que entram no consumo do mês (mesma regra do fin.py). */
val TIPOS_CONSUMO = setOf("despesa", "estorno")
