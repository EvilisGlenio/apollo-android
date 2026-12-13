package com.evilis.apollo.data

import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

// Aba Futuro, só leitura: porte do JS "futuro (simulador da aposentadoria + projetos)" do dashboard.py
// (fuPadrao, fuOcorrencias, fuSim, fuNecessario e o texto de #fu-call). Sem os controles de edição do painel.
// Divergência proposital: idade fracionária sai com vírgula ("60,5"), o painel escreve "60.5".

/** Perfil com os padrões do painel (fuPadrao). */
data class Perfil(
    val idade: Double, val apos: Double, val renda: Double, val outras: Double, val aporte: Double,
    val extra: Double, val patrimonio: Double, val rend: Double, val ate: Double,
)

fun Dados.perfil(): Perfil = futuro.perfil.let { p ->
    Perfil(
        idade = p.idade ?: 30.0, apos = p.apos ?: 65.0, renda = p.renda ?: 5000.0, outras = p.outras ?: 0.0,
        aporte = p.aporte ?: plano.aporte, extra = p.extra ?: plano.decimo, patrimonio = p.patrimonio ?: plano.carteira0,
        rend = p.rend ?: 4.0, ate = p.ate ?: 95.0,
    )
}

/** Cada vez que um projeto acontece (projetos que se repetem a cada N anos). Painel: fuOcorrencias. */
data class Ocorrencia(val projeto: Projeto, val mes: Int)

fun Dados.ocorrencias(): List<Ocorrencia> = futuro.projetos.flatMap { p ->
    val k = indiceMes(p.data)
    if (k == null || p.valor <= 0) emptyList()
    else {
        val n = max(1, p.vezes.toInt())
        val c = max(1, p.cada.toInt())
        List(n) { i -> Ocorrencia(p, k + i * c * 12) }
    }
}

data class PontoFuturo(val mes: Int, val patrimonio: Double, val investido: Double)

data class SimFuturo(
    val pontos: List<PontoFuturo>,
    /** Mês da aposentadoria e mês final ("viver até"). */
    val aposentadoria: Int,
    val fim: Int,
    val saque: Double,
    /** Quanto juntar até aposentar para sacar a renda até o fim. */
    val preciso: Double,
    /** Mês em que o dinheiro acaba depois de aposentar, ou null. */
    val acaba: Int?,
    val noAposentar: Double,
)

/** Painel: fuSim. Rendimento anual acima da inflação vira mensal; 13º ("extra") em dezembro; projetos ativos saem na data. */
fun Dados.simularFuturo(hoje: Int, aporte: Double): SimFuturo {
    val p = perfil()
    val r = (1 + p.rend / 100).pow(1.0 / 12) - 1
    val apos = hoje + Math.round((p.apos - p.idade) * 12).toInt()
    val fim = hoje + Math.round((p.ate - p.idade) * 12).toInt()
    val saque = max(p.renda - p.outras, 0.0)
    val gasto = HashMap<Int, Double>()
    ocorrencias().filter { it.projeto.ativo }.forEach { gasto[it.mes] = (gasto[it.mes] ?: 0.0) + it.projeto.valor }
    var v = p.patrimonio
    var inv = p.patrimonio
    var acaba: Int? = null
    val pts = mutableListOf(PontoFuturo(hoje, v, inv))
    for (m in hoje + 1..fim) {
        if (m <= apos) {
            val a = aporte + if (m % 12 == 11) p.extra else 0.0
            v = v * (1 + r) + a; inv += a
        } else {
            v = v * (1 + r) - saque; inv = max(0.0, inv - saque)
        }
        val g = gasto[m] ?: 0.0
        if (g != 0.0) { v -= g; inv = max(0.0, inv - g) }
        if (v < 0 && acaba == null && m > apos) acaba = m
        pts += PontoFuturo(m, v, min(inv, max(v, 0.0)))
    }
    val n = fim - apos
    val preciso = saque * if (r != 0.0) (1 - (1 + r).pow(-n)) / r else n.toDouble()
    val noApos = (pts.firstOrNull { it.mes == apos } ?: pts.last()).patrimonio
    return SimFuturo(pts, apos, fim, saque, preciso, acaba, noApos)
}

/** Aporte mensal que faz chegar ao "preciso" na aposentadoria (busca binária, como fuNecessario). */
fun Dados.aporteNecessario(hoje: Int): Double {
    val s = simularFuturo(hoje, 0.0)
    if (s.noAposentar >= s.preciso) return 0.0
    var lo = 0.0
    var hi = 1e6
    repeat(50) {
        val md = (lo + hi) / 2
        if (simularFuturo(hoje, md).noAposentar >= s.preciso) hi = md else lo = md
    }
    return hi
}

/** Os dois parágrafos de #fu-call; o segundo diz se o dinheiro dura. */
data class Chamada(val principal: String, val situacao: String, val chega: Boolean)

fun Dados.chamadaFuturo(hoje: Int): Chamada {
    val p = perfil()
    val s = simularFuturo(hoje, p.aporte)
    val need = aporteNecessario(hoje)
    val principal = "Para se aposentar aos ${numJs(p.apos)} com ${brl0(p.renda)} por mês, vocês precisam juntar " +
        "${brl0(s.preciso)} (em dinheiro de hoje) e investir ${brl0(need)}/mês."
    val situacao = if (s.acaba == null) "Com ${brl0(p.aporte)}/mês vocês chegam lá: o dinheiro dura até os ${numJs(p.ate)}."
    else "Com ${brl0(p.aporte)}/mês, o dinheiro acaba aos ${p.idadeEm(hoje, s.acaba)} anos. " +
        "Faltam ${brl0(max(need - p.aporte, 0.0))}/mês."
    return Chamada(principal, situacao, s.acaba == null)
}

/** Até onde o gráfico vai: 10 anos, 20 anos, até aposentar (+1 ano) ou tudo. Painel: fuVista. */
enum class VistaFuturo(val rotulo: String) { Dez("10 anos"), Vinte("20 anos"), Apos("Até aposentar"), Tudo("Tudo") }

fun limiteVista(v: VistaFuturo, hoje: Int, s: SimFuturo): Int = when (v) {
    VistaFuturo.Dez -> hoje + 120
    VistaFuturo.Vinte -> hoje + 240
    VistaFuturo.Apos -> s.aposentadoria + 12
    VistaFuturo.Tudo -> s.fim
}

/** Meses dos marcadores: só projetos ligados, de hoje até o fim da vista (painel: o.p.ativo && o.m >= M0 && o.m <= lim). */
fun Dados.marcadores(hoje: Int, lim: Int): List<Int> = ocorrencias().filter { it.projeto.ativo && it.mes in hoje..lim }.map { it.mes }

/** Idade inteira num mês (painel: Math.floor(idadeEm(m))). */
fun Perfil.idadeEm(hoje: Int, m: Int): Int = floor(idade + (m - hoje) / 12.0).toInt()

val PRIORIDADES = listOf("essencial" to "Essencial", "desejo" to "Desejo", "sonho" to "Sonho")

data class ColunaProjetos(val nome: String, val subtitulo: String, val itens: List<ItemProjeto>)

data class ItemProjeto(
    val quando: String, val nome: String, val tipo: String, val valor: String,
    val ativo: Boolean, val situacao: String?, val cabe: Boolean,
)

/** Colunas de projetos por prioridade (painel: #fu-cols), com "Cabe"/"Falta" pela simulação do aporte atual. */
fun Dados.colunasProjetos(hoje: Int): List<ColunaProjetos> {
    val s = simularFuturo(hoje, perfil().aporte)
    return PRIORIDADES.map { (k, nome) ->
        val lista = futuro.projetos.filter { it.prioridade == k }
        val tot = lista.sumOf { it.valor * max(1, it.vezes.toInt()) }
        val sub = brl0(tot) + " · " + lista.size + if (lista.size == 1) " projeto" else " projetos"
        val itens = lista.sortedBy { it.data }.map { p ->
            val k0 = indiceMes(p.data)
            val vezes = max(1, p.vezes.toInt())
            val cada = max(1, p.cada.toInt())
            val rep = if (vezes > 1) " · ${vezes}× a cada $cada" + (if (cada > 1) " anos" else " ano") else ""
            var situacao: String? = null
            var cabe = false
            if (p.ativo && k0 != null) {
                val antes = s.pontos.firstOrNull { it.mes == k0 - 1 }
                cabe = antes != null && antes.patrimonio >= p.valor
                situacao = if (cabe) "Cabe: nessa data vocês terão ~${brl0(antes!!.patrimonio)}"
                else "Falta ~${brl0(p.valor - max(antes?.patrimonio ?: 0.0, 0.0))} nessa data"
            }
            ItemProjeto((k0?.let { nomeIndice(it) } ?: "sem data") + rep, p.nome, p.tipo, brl0(p.valor), p.ativo, situacao, cabe)
        }
        ColunaProjetos(nome, sub, itens)
    }
}
