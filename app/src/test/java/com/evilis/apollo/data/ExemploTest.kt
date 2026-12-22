package com.evilis.apollo.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** O dados-demo.json vai dentro do APK: tem de ser lido e preencher todas as abas. */
class ExemploTest {
    private val dados = Dados.ler(File("src/main/assets/dados-demo.json").readText())

    @Test fun exemplo_preenche_todas_as_abas() {
        assertEquals("2026-12-19", dados.ultimo_lancamento)
        assertEquals(15, dados.lancamentos.size)
        assertTrue(dados.saldos.isNotEmpty() && dados.tetos.isNotEmpty() && dados.metas.isNotEmpty())
        assertTrue(dados.planejados.isNotEmpty() && dados.futuro.projetos.isNotEmpty())
        assertEquals(100.0, dados.fatiasArca().sumOf { it.pct }, 0.001)
    }

    @Test fun exemplo_igual_ao_da_documentacao() {
        assertEquals(File("../docs/dados-demo.json").readText(), File("src/main/assets/dados-demo.json").readText())
    }

    @Test fun totais_de_dezembro_batem_com_os_lancamentos() {
        val dez = dados.resumo.last()
        val renda = dados.lancamentos.filter { it.tipo == "receita" }.sumOf { it.valor }
        val consumo = -dados.lancamentos.filter { it.tipo == "despesa" || it.tipo == "estorno" }.sumOf { it.valor }
        assertEquals(renda, dez.renda, 0.001)
        assertEquals(consumo, dez.consumo, 0.001)
        assertEquals(dez.consumo, dez.cat.values.sum(), 0.001)
    }
}
