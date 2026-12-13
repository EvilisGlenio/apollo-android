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

/** Sem centavos, arredondando meio para cima como o Intl do painel (o Java arredonda HALF_EVEN). */
fun brl0(v: Double): String = NumberFormat.getCurrencyInstance(LOCALE_BR)
    .apply { maximumFractionDigits = 0; roundingMode = java.math.RoundingMode.HALF_UP }.format(v)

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

/**
 * Frase do topo da Visão geral. Painel (dashboard.py, JS de #finding): sobra do último mês com renda,
 * "Dívidas atrasadas quitadas." quando todas as metas "Quitar…" estão concluídas e a primeira meta
 * em aberto com alvo, na ordem do arquivo.
 */
fun Dados.fraseDoMes(): String? {
    val ultimo = mesesComRenda().lastOrNull() ?: return null
    val sobra = ultimo.renda - ultimo.consumo
    val nome = nomeMesLongo(ultimo.mes)
    val sb = StringBuilder()
    sb.append(nome).append(if (mesParcial(ultimo.mes)) " até agora: " else ": ")
    sb.append(if (sobra >= 0) "sobraram " else "faltaram ").append(brl0(kotlin.math.abs(sobra)))
    sb.append(" (renda ").append(brl0(ultimo.renda)).append(" − consumo ").append(brl0(ultimo.consumo)).append(").")
    val quitar = metas.filter { it.nome.startsWith("Quitar") }
    if (quitar.isNotEmpty() && quitar.all { it.feita }) sb.append(" Dívidas atrasadas quitadas.")
    metas.firstOrNull { !it.feita && (it.alvo ?: 0.0) > 0 }?.let { sb.append(" Próxima meta: ").append(it.nome).append('.') }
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

/** Meses do seletor do Orçamento. Painel (dashboard.py, JS de #sel-mes): de nov/2026 em diante, o mais novo primeiro. */
fun Dados.mesesDoOrcamento(): List<String> = resumo.map { it.mes }.filter { it >= "2026-11" }.reversed()

/** Nota sob os tetos. Painel (dashboard.py, JS de drawTetos): total gasto × soma dos tetos definidos. */
fun notaOrcamento(linhas: List<LinhaTeto>, mes: String): String {
    val gasto = linhas.sumOf { it.gasto }
    val teto = linhas.sumOf { it.teto ?: 0.0 }
    val fase = if (faseTeto(mes) == 1) "pós-bolsa" else "transição"
    return "Total: ${brl(gasto)} de ${brl(teto)} no teto ($fase). Vermelho = acima do teto."
}

/** Botão das categorias zeradas. Painel (dashboard.py, JS de drawTetos). */
fun textoZerados(quantas: Int, mostrando: Boolean): String =
    if (mostrando) "Esconder categorias sem gasto" else "Mostrar $quantas categorias ainda sem gasto"

data class MediaCategoria(val categoria: String, val media: Double, val outras: Boolean = false)
data class MediasCategorias(val itens: List<MediaCategoria>, val subtitulo: String)

/**
 * "Para onde vai o dinheiro". Painel (dashboard.py, JS de drawCat): média mensal por categoria nos meses
 * completos com renda, as 10 maiores e o resto somado em "outras (N)".
 */
fun Dados.mediasPorCategoria(): MediasCategorias? {
    val completos = mesesComRenda().filterNot { mesParcial(it.mes) }
    if (completos.isEmpty()) return null
    val soma = linkedMapOf<String, Double>()
    completos.forEach { r -> r.cat.forEach { (c, v) -> soma[c] = (soma[c] ?: 0.0) + v } }
    val lista = soma.map { (c, v) -> MediaCategoria(c, v / completos.size) }.filter { it.media > 0 }.sortedByDescending { it.media }
    if (lista.isEmpty()) return null
    val total = lista.sumOf { it.media }
    val itens = lista.take(10).toMutableList()
    val resto = lista.drop(10).sumOf { it.media }
    if (resto > 0) itens += MediaCategoria("outras (${lista.size - 10})", resto, outras = true)
    val sub = "Média mensal de ${nomeMes(completos.first().mes)} a ${nomeMes(completos.last().mes)}: ${brl0(total)}"
    return MediasCategorias(itens, sub)
}

fun Dados.metaDaDivida(d: Map<String, String>): Meta? = metas.firstOrNull { it.nome == d["metas"].orEmpty().trim() }

fun Dados.dividaQuitada(d: Map<String, String>): Boolean = metaDaDivida(d)?.concluida == true

/** Metas em aberto, na ordem do plano (o dashboard.py já ordena por ordem e nome). Painel: JS de #l-metas. */
fun Dados.proximasMetas(): List<Meta> = metas.filter { !it.feita }.sortedWith(compareBy({ it.ordem }, { it.nome }))

/** "2026-12" ou "2026-12-31" -> "dez/2026" (painel: fm). */
fun mesAno(data: String): String {
    val p = data.split('-')
    val m = p.getOrNull(1)?.toIntOrNull()?.takeIf { it in 1..12 } ?: return data
    if (p[0].length != 4) return data
    return MESES[m - 1] + "/" + p[0]
}

/** "2026-12-08" -> "08/12" (painel: fd). */
fun diaMes(data: String): String = data.split('-').reversed().take(2).joinToString("/")

/**
 * Fatos da meta de agora. Painel (JS de #meta-hero): Falta, Prazo, Ritmo (falta ÷ meses até o prazo,
 * contando o mês atual, mínimo 1) e Depois (a meta aberta seguinte).
 */
fun Dados.fatosMetaAtual(hoje: java.time.LocalDate): List<Pair<String, String>> {
    val atual = metaAtual() ?: return emptyList()
    val alvo = atual.alvo ?: 0.0
    val falta = maxOf(alvo - atual.atual, 0.0)
    val fatos = mutableListOf("Falta" to brl0(falta))
    val partes = atual.prazo.split('-')
    val ano = partes.getOrNull(0)?.toIntOrNull()
    val mes = partes.getOrNull(1)?.toIntOrNull()
    if (atual.prazo.isNotBlank() && ano != null && mes != null) {
        fatos += "Prazo" to mesAno(atual.prazo)
        val meses = maxOf((ano - hoje.year) * 12 + (mes - hoje.monthValue) + 1, 1)
        if (falta > 0) fatos += "Ritmo" to brl0(falta / meses) + "/mês"
    }
    val abertas = proximasMetas()
    abertas.getOrNull(abertas.indexOf(atual) + 1)?.let { fatos += "Depois" to it.nome }
    return fatos
}

/** Linha de uma meta aberta. Painel (JS de #l-metas). */
fun linhaMeta(m: Meta): String =
    if ((m.alvo ?: 0.0) > 0) "${brl0(m.atual)} de ${brl0(m.alvo!!)} · ${m.pct}%" else "valor a definir"

/** Linha de uma meta conquistada. Painel (JS de #l-conq): maior entre guardado e alvo, e o dia. */
fun linhaConquista(m: Meta): String {
    val valor = m.alvo?.takeIf { it > 0 }?.let { brl0(maxOf(m.atual, it)) }.orEmpty()
    val dia = m.concluido.takeIf { it.isNotBlank() }?.let { " · " + diaMes(it) }.orEmpty()
    return (valor + dia).removePrefix(" · ") // o painel deixa " · dd/mm" quando não há alvo; aqui sem o separador solto
}

/** Situação de uma dívida. Painel (JS de #t-div). */
fun Dados.situacaoDivida(d: Map<String, String>): String {
    val meta = metaDaDivida(d)
    return if (dividaQuitada(d)) {
        "quitada" + (meta?.concluido?.takeIf { it.isNotBlank() }?.let { " em " + diaMes(it) } ?: "") + " · " + brl(meta?.alvo)
    } else {
        "separado " + (meta?.let { brl(it.atual) } ?: "—")
    }
}

/** "R$ 1.234,00 (à vista até 10/12)" -> "R$ 1.234,00" (painel: tira o parêntese do Negociado). */
fun semParenteses(s: String): String = s.replace(Regex("""\s*\(.*\)"""), "")

fun Dados.metaAtual(): Meta? = proximasMetas().firstOrNull { (it.alvo ?: 0.0) > 0 }

/** O cartão de dívida da visão geral, com a mesma lógica do painel web. */
data class KpiDivida(val rotulo: String, val valor: String, val detalhe: String, val positivo: Boolean)

/** Painel: JS de #k-divida (Meta de agora com Math.round; "Pago … em dd/mm" da última conclusão). */
fun Dados.kpiDivida(): KpiDivida {
    val abertas = dividas.filterNot { dividaQuitada(it) }
    if (dividas.isNotEmpty() && abertas.isEmpty()) {
        val nm = metaAtual()
        if (nm != null) {
            val alvo = nm.alvo ?: 0.0
            return KpiDivida(
                "Meta de agora", "${nm.pct}%",
                "${nm.nome}: ${brl0(nm.atual)} de ${brl0(alvo)} · dívidas atrasadas já quitadas", true,
            )
        }
        val pago = dividas.sumOf { metaDaDivida(it)?.alvo ?: 0.0 }
        val ultima = dividas.mapNotNull { metaDaDivida(it)?.concluido?.takeIf { c -> c.isNotBlank() } }.maxOrNull()
        return KpiDivida("Dívidas atrasadas", "Quitadas ✓", "Pago ${brl(pago)}" + (ultima?.let { " em " + diaMes(it) } ?: ""), true)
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

// ---- lançamentos (painel: JS de drawLanc)

/** Filtros da aba Lançamentos. Vazio = todos. */
data class FiltroLanc(
    val mes: String = "",
    val conta: String = "",
    val tipo: String = "",
    val categoria: String = "",
    val busca: String = "",
    val soConsumo: Boolean = false,
)

/** Meses dos lançamentos, do mais recente ao mais antigo (painel: opções de #f-mes). */
fun Dados.mesesDosLancamentos(): List<String> = lancamentos.map { it.data.take(7) }.distinct().sortedDescending()

/** Valores distintos de um campo, em ordem alfabética pt-BR (painel: uniq). */
fun Dados.opcoesLanc(campo: (Lancamento) -> String): List<String> {
    val col = java.text.Collator.getInstance(LOCALE_BR)
    return lancamentos.map(campo).filter { it.isNotBlank() }.distinct().sortedWith(col)
}

/**
 * Painel: mesmo filtro de drawLanc (busca na descrição e na categoria; aqui também na conta, pedido da #6),
 * mais recentes primeiro. "Só consumo" é do app: despesa e estorno, como o fin.py.
 */
fun Dados.filtrarLancamentos(f: FiltroLanc): List<Lancamento> {
    val q = f.busca.trim().lowercase()
    return lancamentos.filter { l ->
        (f.mes.isEmpty() || l.data.startsWith(f.mes)) &&
            (f.conta.isEmpty() || l.conta == f.conta) &&
            (f.tipo.isEmpty() || l.tipo == f.tipo) &&
            (f.categoria.isEmpty() || l.categoria == f.categoria) &&
            (!f.soConsumo || l.tipo in TIPOS_CONSUMO) &&
            (q.isEmpty() || "${l.descricao} ${l.categoria} ${l.conta}".lowercase().contains(q))
    }.sortedByDescending { it.data }
}

/** Painel: #lanc-sub, "N lançamentos · entradas X · saídas Y (todos os tipos)". */
fun resumoLancamentos(l: List<Lancamento>, soConsumo: Boolean = false): String {
    val ent = l.filter { it.valor > 0 }.sumOf { it.valor }
    val sai = l.filter { it.valor < 0 }.sumOf { it.valor }
    return "${l.size} lançamentos · entradas ${brl(ent)} · saídas ${brl(-sai + 0.0)}" + // + 0.0: sem "-R$ 0,00"
        if (soConsumo) " (só consumo)" else " (todos os tipos)"
}

// ---- gastos planejados (painel: JS de #t-plan)

/** Painel: status com "feito" ganha a pílula verde (teste com /feito/, sensível a maiúsculas). */
fun planejadoFeito(status: String?): Boolean = status.orEmpty().contains("feito")

/**
 * O painel mostra o texto da coluna "Valor (R$)" como está, sob o título "(R$)". Aqui não há coluna,
 * então número ganha "R$ " na frente ("1000–1400" -> "R$ 1000–1400"); texto como "?" fica como está.
 */
fun valorPlanejado(v: String?): String {
    val t = v?.trim().orEmpty()
    return if (t.firstOrNull()?.isDigit() == true) "R$ $t" else t
}

/** Painel: pílula da prioridade é vermelha em P1, amarela em P2 e neutra nas outras. */
fun nivelPrioridade(p: String?): Int = when (p?.trim()?.uppercase()) { "P1" -> 1; "P2" -> 2; else -> 0 }

/** Item cancelado no vault vem como "~~texto~~" (Markdown riscado). */
fun riscado(s: String): Boolean = s.trim().let { it.length > 4 && it.startsWith("~~") && it.endsWith("~~") }

/** Tira a marcação de Markdown que o painel mostra crua: "~~" e crases. */
fun textoSimples(s: String): String = s.replace("~~", "").replace("`", "").trim()
