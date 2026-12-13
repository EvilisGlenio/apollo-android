package com.evilis.apollo.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonPrimitive

/**
 * Espelho do dados.json que o dashboard.py grava no vault do Apollo.
 * O Json ignora chaves desconhecidas.
 */
@Serializable
data class Dados(
    val versao: Int = 0,
    val gerado: String = "",
    val ultimo_lancamento: String = "",
    val conferencia: String = "",
    val resumo: List<ResumoMes> = emptyList(),
    /** categoria -> [teto até mar/2027, teto a partir de abr/2027] */
    val tetos: Map<String, List<Double>> = emptyMap(),
    val saldos: List<Saldo> = emptyList(),
    val tarefas: List<Tarefa> = emptyList(),
    val receber: List<String> = emptyList(),
    val metas: List<Meta> = emptyList(),
    /** Linhas da tabela "Dívidas atrasadas" do Finanças.md: cabeçalho -> célula. */
    val dividas: List<Map<String, String>> = emptyList(),
    /** Linhas da tabela do Gastos planejados.md. */
    val planejados: List<Map<String, String>> = emptyList(),
    /** Planos.md: reserva, início dos investimentos, aporte, 13º e marcos. */
    val plano: Plano = Plano(),
    /** Tabela da carteira ARCA: grupo, "%" e "em R$ 10 mil". */
    val arca: List<Map<String, String>> = emptyList(),
    /** Futuro.md: perfil da aposentadoria e projetos do casal. */
    val futuro: Futuro = Futuro(),
    /** [data, conta, valor, tipo, categoria, descricao] */
    val lanc: List<JsonArray> = emptyList(),
) {
    val lancamentos: List<Lancamento> by lazy {
        lanc.mapNotNull { l ->
            if (l.size < 6) return@mapNotNull null
            Lancamento(
                data = l[0].jsonPrimitive.content,
                conta = l[1].jsonPrimitive.content,
                valor = l[2].jsonPrimitive.doubleOrNull ?: 0.0,
                tipo = l[3].jsonPrimitive.content,
                categoria = l[4].jsonPrimitive.content,
                descricao = l[5].jsonPrimitive.content,
            )
        }
    }

    companion object {
        val json = Json { ignoreUnknownKeys = true; coerceInputValues = true }
        fun ler(texto: String): Dados = json.decodeFromString(serializer(), texto)
    }
}

@Serializable
data class ResumoMes(
    val mes: String,
    val renda: Double = 0.0,
    val consumo: Double = 0.0,
    val cat: Map<String, Double> = emptyMap(),
    val n: Int = 0,
)

@Serializable
data class Saldo(
    val conta: String,
    val saldo: Double? = null,
    val texto: String = "",
    val obs: String = "",
)

@Serializable
data class Tarefa(val feita: Boolean = false, val texto: String = "")

@Serializable
data class Meta(
    val nome: String,
    val status: String = "",
    val alvo: Double? = null,
    val atual: Double = 0.0,
    val prazo: String = "",
    val concluido: String = "",
    val ordem: Double = 99.0,
) {
    /** Para dívida quitada (painel: quitada = status "conclu…" ou data de conclusão). */
    val concluida: Boolean get() = feita || concluido.isNotBlank()

    /** Para as listas de metas (painel: só o status "conclu…" conta). */
    val feita: Boolean get() = status.contains("conclu", ignoreCase = true)

    /** Percentual inteiro como o painel: Math.round(min(atual / alvo, 1) * 100). */
    val pct: Int get() = alvo?.takeIf { it > 0 }?.let { Math.round(minOf(atual / it, 1.0) * 100).toInt() } ?: 0
}

data class Lancamento(
    val data: String,
    val conta: String,
    val valor: Double,
    val tipo: String,
    val categoria: String,
    val descricao: String,
)

@Serializable
data class Plano(
    val reserva: Double = 0.0,
    val inicio: String = "",
    val carteira0: Double = 0.0,
    val aporte: Double = 0.0,
    val aporte_desde: String = "",
    val decimo: Double = 0.0,
    /** Rendimento da carteira, em % ao mês. */
    val rend: Double = 0.0,
    val reserva_meses: List<ReservaMes> = emptyList(),
    val marcos: List<Marco> = emptyList(),
)

@Serializable
data class ReservaMes(val mes: String = "", val valor: Double = 0.0)

@Serializable
data class Marco(val nome: String = "", val valor: Double = 0.0)

@Serializable
data class Futuro(val perfil: PerfilFuturo = PerfilFuturo(), val projetos: List<Projeto> = emptyList())

/** Campos que faltam no Futuro.md caem no padrão do painel (alguns vêm do Planos.md). */
@Serializable
data class PerfilFuturo(
    val idade: Double? = null,
    val apos: Double? = null,
    val renda: Double? = null,
    val outras: Double? = null,
    val aporte: Double? = null,
    val extra: Double? = null,
    val patrimonio: Double? = null,
    /** % ao ano acima da inflação. */
    val rend: Double? = null,
    val ate: Double? = null,
)

@Serializable
data class Projeto(
    val nome: String = "",
    val tipo: String = "",
    val prioridade: String = "",
    val data: String = "",
    val valor: Double = 0.0,
    val ativo: Boolean = false,
    val vezes: Double = 1.0,
    val cada: Double = 1.0,
)
