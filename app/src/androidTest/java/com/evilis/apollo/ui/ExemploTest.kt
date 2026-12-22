package com.evilis.apollo.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.evilis.apollo.MainActivity
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ExemploTest {
    @get:Rule val regra = createAndroidComposeRule<MainActivity>()

    @Test fun abre_com_dados_de_exemplo_e_sai_ao_salvar_as_configuracoes() {
        // Num aparelho já conectado, a tela "Conecte o Apollo" não aparece: não mexer no token dele.
        assumeTrue(regra.onAllNodesWithText("Conecte o Apollo").fetchSemanticsNodes().isNotEmpty())
        regra.onNodeWithText("Ver com dados de exemplo").performClick()
        regra.waitUntil(5_000) {
            regra.onAllNodes(hasText("Dados de exemplo", substring = true)).fetchSemanticsNodes().isNotEmpty()
        }
        regra.onNodeWithText("Dados de exemplo: nomes e valores inventados.").assertIsDisplayed()
        regra.onNodeWithText("Lançamentos até 19/12/2026", substring = true).assertIsDisplayed()

        // Salvar sem token não usa a rede e volta para a tela inicial.
        regra.onNodeWithContentDescription("Abrir menu").performClick()
        regra.onNodeWithText("Configurações do GitHub").performClick()
        regra.onNodeWithText("Salvar e atualizar").performClick()
        regra.waitUntil(5_000) { regra.onAllNodesWithText("Conecte o Apollo").fetchSemanticsNodes().isNotEmpty() }
        regra.onNodeWithText("Dados de exemplo: nomes e valores inventados.").assertDoesNotExist()
    }
}
