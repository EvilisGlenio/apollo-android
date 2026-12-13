package com.evilis.apollo.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.evilis.apollo.data.Dados
import com.evilis.apollo.ui.theme.ApolloTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Testes de UI das quatro abas com o dados-exemplo.json (dados inventados), sem rede.
 * Cada aba confere pelo menos um número calculado. O mesmo arquivo está em src/test/resources
 * (o FixtureTest garante que os dois são iguais).
 */
@RunWith(AndroidJUnit4::class)
class AbasTest {
    @get:Rule val regra = createComposeRule()

    private val dados: Dados = Dados.ler(
        InstrumentationRegistry.getInstrumentation().context.assets
            .open("dados-exemplo.json").bufferedReader(Charsets.UTF_8).use { it.readText() },
    )

    private fun abrir(tela: @androidx.compose.runtime.Composable () -> Unit) =
        regra.setContent { ApolloTheme(darkTheme = false) { tela() } }

    /** Texto exato, ignorando o espaço inseparável que o formatador de moeda usa. */
    private fun texto(esperado: String) = SemanticsMatcher("texto = $esperado") { no ->
        no.config.getOrNull(SemanticsProperties.Text).orEmpty()
            .any { normalizar(it.text) == esperado }
    }

    private fun normalizar(s: String) = s.replace('\u00A0', ' ').replace('\u202F', ' ')

    /** Rola a lista até o texto e confere que ele aparece. */
    private fun ver(esperado: String) {
        regra.onNode(hasScrollToIndexAction()).performScrollToNode(texto(esperado))
        regra.onNode(texto(esperado)).assertIsDisplayed()
    }

    @Test fun visao_geral_mostra_caixa_e_frase_do_mes() {
        abrir { VisaoScreen(dados, PaddingValues()) }
        ver("R$ 200,00")
        ver(
            "Dezembro até agora: sobraram R$ 3.000 (renda R$ 4.000 − consumo R$ 1.000). " +
                "Dívidas atrasadas quitadas. Próxima meta: Reserva R$ 1.000.",
        )
        ver("25%")
    }

    @Test fun orcamento_mostra_total_do_mes() {
        abrir { OrcamentoScreen(dados, PaddingValues()) }
        ver("Total: R$ 230,00 de R$ 535,00 no teto (transição). Vermelho = acima do teto.")
    }

    @Test fun metas_mostra_percentual_e_conquistas() {
        abrir { MetasScreen(dados, PaddingValues()) }
        ver("25%")
        ver("R$ 250 de R$ 1.000")
        ver("R$ 1.000 · 08/12")
    }

    @Test fun lancamentos_abre_no_ultimo_mes_e_busca() {
        abrir { LancamentosScreen(dados, PaddingValues()) }
        ver("2 lançamentos · entradas R$ 4.000,00 · saídas R$ 45,90 (todos os tipos)")
        regra.onNode(hasSetTextAction()).performTextInput("mercado")
        ver("1 lançamentos · entradas R$ 0,00 · saídas R$ 45,90 (todos os tipos)")
        regra.onNodeWithText("Só consumo").performClick()
        ver("1 lançamentos · entradas R$ 0,00 · saídas R$ 45,90 (só consumo)")
    }

    @Test fun gastos_planejados_mostra_as_linhas_do_vault() {
        abrir { PlanejadosScreen(dados, PaddingValues()) }
        ver("Porta")
        ver("Torneira")
        ver("Casa · R$ 80–120")
        ver("trocar o reparo")
        ver("feito")
        ver("P2")
    }

    @Test fun planos_mostra_passos_marcos_e_cortes() {
        abrir { PlanosScreen(dados, PaddingValues(), hoje = 2026 * 12 + 11) }
        ver("Pago R$ 1.000 · nome limpo")
        ver("previsão: jul/2034")
        ver("daqui a 4 anos")
        ver("Cortar R$ 100 por mês (um delivery por semana, mais ou menos) adianta a meta em 1 ano.")
        ver("80%")
        ver("R$ 150")
        ver("Reserva de 3 meses (R$ 3.000)")
        ver("Rendimento estimado da carteira: 0,5% ao mês. Valores do Planos.md e da Previsão.")
    }

    @Test fun planos_sem_plano_nao_quebra() {
        abrir { PlanosScreen(dados.copy(plano = com.evilis.apollo.data.Plano(), arca = emptyList()), PaddingValues(), hoje = 2026 * 12 + 11) }
        ver("Começar a investir")
    }

    @Test fun futuro_mostra_chamada_e_projetos() {
        abrir { FuturoScreen(dados, PaddingValues(), hoje = 2026 * 12 + 11) }
        ver("┆ aposentadoria · 60 anos")
        ver("85 anos")
        regra.onNodeWithText("10 anos").performClick()
        ver("50 anos") // fim da vista de 10 anos: 40 + 10
        regra.onNode(texto("┆ aposentadoria · 60 anos")).assertDoesNotExist()
        ver("Para se aposentar aos 60 com R$ 3.000 por mês, vocês precisam juntar R$ 529.539 (em dinheiro de hoje) e investir R$ 2.000/mês.")
        ver("Com R$ 300/mês, o dinheiro acaba aos 60 anos. Faltam R$ 1.700/mês.")
        ver("Cabe: nessa data vocês terão ~R$ 9.799")
        ver("Falta ~R$ 76.738 nessa data")
        ver("jun/2027 · desligado")
        ver("R$ 90.000 · 1 projeto")
    }

    @Test fun futuro_sem_perfil_nao_quebra() {
        abrir { FuturoScreen(dados.copy(futuro = com.evilis.apollo.data.Futuro()), PaddingValues(), hoje = 2026 * 12 + 11) }
        ver("Com R$ 50/mês, o dinheiro acaba aos 67 anos. Faltam R$ 997/mês.")
    }
}
