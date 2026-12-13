package com.evilis.apollo.data

import kotlin.math.max
import kotlin.math.min

// Aba Planos: porte do JS "nosso plano (concreto)" do dashboard.py (simCarteira, quando, reservaEm, drawPlano).
// Meses viram um índice único: ano * 12 + (mês - 1), como o mi() do painel.
// Data fora do formato AAAA-MM vira "—" (o painel mostraria "undefined/…"): divergência proposital.

private val MESES_CURTOS = listOf("jan", "fev", "mar", "abr", "mai", "jun", "jul", "ago", "set", "out", "nov", "dez")

/** "2027-03" -> 24314 (painel: mi). */
fun indiceMes(s: String?): Int? {
    val m = Regex("""^(\d{4})-(\d{2})""").find(s.orEmpty()) ?: return null
    return m.groupValues[1].toInt() * 12 + m.groupValues[2].toInt() - 1
}

/** 24314 -> "mar/2027" (painel: mnome). */
fun nomeIndice(i: Int): String = MESES_CURTOS[i % 12] + "/" + i / 12

/** Índice do mês de uma data. */
fun indiceDe(hoje: java.time.LocalDate): Int = hoje.year * 12 + hoje.monthValue - 1

/** 27 -> "2 anos e 3 meses" (painel: anos). Negativo vira "agora" (o painel escreveria "-1 ano e -5 mês"). */
fun anos(meses: Int): String {
    val a = meses / 12
    val m = meses % 12
    val t = (if (a > 0) "$a " + (if (a > 1) "anos" else "ano") else "") +
        (if (a > 0 && m > 0) " e " else "") +
        (if (m > 0) "$m " + (if (m > 1) "meses" else "mês") else "")
    return t.ifEmpty { "agora" }
}

/** Carteira mês a mês desde o início, com aporte fixo (+ extra) e 13º em dezembro (painel: simCarteira). */
class SimCarteira(val ini: Int, val valores: Map<Int, Double>) {
    /** Primeiro mês em que a carteira chega ao alvo (painel: quando). */
    fun quando(alvo: Double): Int? = valores.entries.firstOrNull { it.value >= alvo }?.key
}

fun Plano.simular(hoje: Int, extra: Double = 0.0, maxMeses: Int = 40 * 12): SimCarteira {
    val ini = indiceMes(inicio) ?: hoje
    val apIni = indiceMes(aporte_desde) ?: (ini + 1)
    val r = rend / 100
    val ap = aporte + extra
    val out = LinkedHashMap<Int, Double>()
    var c = carteira0
    out[ini] = c
    for (m in ini + 1..ini + maxMeses) {
        c = c * (1 + r) + (if (m >= apIni) ap else 0.0) + (if (m % 12 == 11) decimo else 0.0)
        out[m] = c
    }
    return SimCarteira(ini, out)
}

/** Reserva prevista no mês: o último valor da tabela até ele (painel: reservaEm). */
fun Plano.reservaEm(m: Int): Double? {
    var v: Double? = null
    for (r in reserva_meses) { val k = indiceMes(r.mes); if (k != null && k <= m) v = r.valor }
    return v
}

/** Mês em que a reserva de 3 meses fica completa. */
fun Plano.mesReservaCompleta(): Int? = reserva_meses.firstOrNull { it.valor >= reserva }?.let { indiceMes(it.mes) }

val Plano.marcosValidos: List<Marco> get() = marcos.filter { it.valor > 0 }

enum class EstadoPasso { Feito, Agora, Depois }

data class Passo(val nome: String, val quando: String, val detalhe: String?, val estado: EstadoPasso)

/** "Nosso plano", passo a passo (painel: #pp-steps). */
fun Dados.passosDoPlano(hoje: Int): List<Passo> {
    val p = plano
    val sim = p.simular(hoje)
    val out = mutableListOf<Passo>()
    val feita = { m: Meta -> m.feita }
    val dq = metas.filter { it.nome.startsWith("Quitar") }
    if (dq.isNotEmpty()) {
        val ok = dq.all(feita)
        val pago = dq.sumOf { it.alvo ?: 0.0 }
        val dt = dq.map { it.concluido }.filter { it.isNotBlank() }.maxOrNull()
        out += Passo(
            "Dívidas atrasadas quitadas",
            if (ok) "feito em " + diaMes(dt.orEmpty()) else "em andamento",
            if (ok) "Pago ${brl0(pago)} · nome limpo" else null,
            if (ok) EstadoPasso.Feito else EstadoPasso.Agora,
        )
    }
    var atualMarcado = false
    fun estado(m: Meta?): EstadoPasso = when {
        m == null -> EstadoPasso.Depois
        m.feita -> EstadoPasso.Feito
        !atualMarcado -> { atualMarcado = true; EstadoPasso.Agora }
        else -> EstadoPasso.Depois
    }
    fun meta(n: String) = metas.firstOrNull { it.nome == n }
    meta("Reserva R$ 1.000")?.let { r1 ->
        val e = estado(r1)
        out += Passo("Reserva de R$ 1.000", if (e == EstadoPasso.Feito) "feito em " + diaMes(r1.concluido) else "", null, e)
    }
    meta("Reserva de 1 mês")?.let { r2 ->
        val e = estado(r2)
        val q = if (e == EstadoPasso.Feito) "feito em " + diaMes(r2.concluido)
        else "meta: " + (indiceMes(r2.prazo)?.let { nomeIndice(it) } ?: "—")
        out += Passo("Reserva de 1 mês (${brl0(r2.alvo ?: 0.0)})", q, "Gastos essenciais de um mês \"basição\"", e)
    }
    val e3 = if (atualMarcado) EstadoPasso.Depois else { atualMarcado = true; EstadoPasso.Agora }
    val mesRes3 = p.mesReservaCompleta()
    out += Passo("Reserva de 3 meses (${brl0(p.reserva)})", mesRes3?.let { "meta: " + nomeIndice(it) } ?: "—", "R$ 1.300 por mês de jan a mar", e3)
    out += Passo(
        "Começar a investir", indiceMes(p.inicio)?.let { nomeIndice(it) } ?: "—",
        "Carteira ARCA, começando com ~" + brl0(p.carteira0), EstadoPasso.Depois,
    )
    p.marcosValidos.forEach { x ->
        out += Passo(x.nome, sim.quando(x.valor)?.let { "previsão: " + nomeIndice(it) } ?: "—", null, EstadoPasso.Depois)
    }
    return out
}

data class Numero(val rotulo: String, val valor: String, val detalhe: String?)

/** Números acima do gráfico (painel: #pg-res). */
fun Plano.numeros(hoje: Int): List<Numero> {
    val sim = simular(hoje)
    return listOf(
        Numero("Aporte por mês", brl0(aporte), "a partir de " + (indiceMes(aporte_desde)?.let { nomeIndice(it) } ?: "—")),
        Numero("13º na carteira", brl0(decimo), "todo dezembro"),
    ) + marcosValidos.take(3).map { x ->
        val q = sim.quando(x.valor)
        Numero(x.nome.replaceFirst("Primeiros ", ""), q?.let { nomeIndice(it) } ?: "—", q?.let { "daqui a " + anos(it - hoje) } ?: "")
    }
}

/** "0.8" -> "0,8"; "1.0" -> "1" (painel: String(PLN.rend).replace('.', ',')). */
internal fun numJs(v: Double): String = (if (v == Math.floor(v)) v.toLong().toString() else v.toString()).replace('.', ',')

fun Plano.subtituloGrafico(): String =
    "Rendimento estimado da carteira: ${numJs(rend)}% ao mês. Valores do Planos.md e da Previsão."

fun Plano.notaGrafico(): String =
    "Até março a sobra enche a reserva (R$ 1.300/mês, conta da Previsão). Depois ela fica parada em ${brl0(reserva)} " +
        "numa caixinha separada, e tudo o que sobrar vai para a carteira: ${brl0(aporte)} por mês mais o 13º. " +
        "Se a renda mudar (aumento, Upzzer, SaaS), o aporte é atualizado no Planos.md e o gráfico anda junto."

/** Séries do gráfico, de hoje até 8 meses depois do 1º marco (mínimo 2 anos). Painel: gráfico de #pg-ch. */
data class GraficoPlano(
    val inicio: Int,
    val reserva: List<Double?>,
    val carteira: List<Double?>,
    val alvo: Double,
    val nomeAlvo: String,
    val mesAlvo: Int,
    val mesReserva: Int?,
)

fun Plano.grafico(hoje: Int): GraficoPlano {
    val sim = simular(hoje)
    val alvo1 = marcosValidos.firstOrNull()?.valor ?: 10000.0
    val q1 = sim.quando(alvo1) ?: (sim.ini + 60)
    val n = max(q1 + 8, hoje + 24) - hoje
    val res = MutableList<Double?>(n + 1) { k -> reservaEm(hoje + k)?.let { min(it, reserva) } }
    for (k in 1..n) if (res[k] == null && res[k - 1] != null) res[k] = res[k - 1]
    val car = List(n + 1) { k -> sim.valores[hoje + k] }
    return GraficoPlano(hoje, res, car, alvo1, marcosValidos.firstOrNull()?.nome ?: "meta", q1, mesReservaCompleta())
}

data class Corte(val rotulo: String, val aporte: String, val quando: String, val atual: Boolean)

/** "E se a gente cortar mais?" (painel: #pc-t). */
fun Plano.cortes(hoje: Int): List<Corte> {
    val alvo1 = marcosValidos.firstOrNull()?.valor ?: 10000.0
    return listOf(0, 100, 200, 300, 500).map { c ->
        val q = simular(hoje, c.toDouble()).quando(alvo1)
        Corte(if (c == 0) "plano de hoje" else "+ " + brl0(c.toDouble()), brl0(aporte + c), q?.let { nomeIndice(it) } ?: "—", c == 0)
    }
}

/** Painel: #pc-nota. */
fun Plano.notaCortes(hoje: Int): String {
    val alvo1 = marcosValidos.firstOrNull()?.valor ?: 10000.0
    val sim = simular(hoje)
    val q1 = sim.quando(alvo1) ?: (sim.ini + 60)
    val q100 = simular(hoje, 100.0).quando(alvo1) ?: return ""
    // Sem ganho (ex.: plano sem carteira, q1 é só o "início + 60" do painel), sem nota; o painel escreveria tempo negativo.
    if (q100 >= q1) return ""
    return "Cortar R$ 100 por mês (um delivery por semana, mais ou menos) adianta a meta em ${anos(q1 - q100)}."
}

data class FatiaArca(val grupo: String, val pct: Double, val valor: Double)

/** Carteira ARCA (painel: #pa-t), só grupos com % > 0. */
fun Dados.fatiasArca(): List<FatiaArca> = arca.map {
    FatiaArca(it["grupo"].orEmpty(), numBR(it["%"]) ?: 0.0, numBR(it["em R$ 10 mil"]) ?: 0.0)
}.filter { it.pct > 0 }

/** "15%" como o painel escreve (a.p + '%'). */
fun pctArca(p: Double): String = numJs(p).replace(',', '.') + "%"
