package com.evilis.apollo.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Valores esperados tirados do JS da aba Futuro do painel, rodado em node com o fixture e hoje = dez/2026. */
class FuturoTest {
    private val dados = Dados.ler(javaClass.classLoader!!.getResource("dados-exemplo.json")!!.readText(Charsets.UTF_8))
    private val hoje = 2026 * 12 + 11
    private fun semNbsp(s: String?) = s?.replace(' ', ' ')

    @Test fun simulacao_como_o_painel() {
        val s = dados.simularFuturo(hoje, dados.perfil().aporte)
        assertEquals(24563, s.aposentadoria)
        assertEquals(24863, s.fim)
        assertEquals(541, s.pontos.size)
        assertEquals(5312.3313, s.pontos[1].patrimonio, 0.001)
        assertEquals(5300.0, s.pontos[1].investido, 0.001)
        assertEquals(9799.2358, s.pontos[12].patrimonio, 0.001)
        assertEquals(9600.0, s.pontos[12].investido, 0.001)
        assertEquals(529539.019, s.preciso, 0.01)
        assertEquals(-26208.554, s.noAposentar, 0.01)
        assertEquals(24564, s.acaba)
        assertEquals(2000.2907, dados.aporteNecessario(hoje), 0.001)
    }

    @Test fun chamada_como_o_painel() {
        val c = dados.chamadaFuturo(hoje)
        assertEquals(
            "Para se aposentar aos 60 com R$ 3.000 por mês, vocês precisam juntar R$ 529.539 (em dinheiro de hoje) e investir R$ 2.000/mês.",
            semNbsp(c.principal),
        )
        assertEquals("Com R$ 300/mês, o dinheiro acaba aos 60 anos. Faltam R$ 1.700/mês.", semNbsp(c.situacao))
        assertFalse(c.chega)
        // Sem projetos que desfalquem, o aporte necessário já chega.
        val semCarro = dados.copy(futuro = dados.futuro.copy(projetos = emptyList(), perfil = dados.futuro.perfil.copy(aporte = 2500.0)))
        val ok = semCarro.chamadaFuturo(hoje)
        assertTrue(ok.chega)
        assertEquals("Com R$ 2.500/mês vocês chegam lá: o dinheiro dura até os 85.", semNbsp(ok.situacao))
    }

    @Test fun projetos_por_prioridade() {
        val cols = dados.colunasProjetos(hoje)
        assertEquals(listOf("Essencial", "Desejo", "Sonho"), cols.map { it.nome })
        assertEquals(listOf("R$ 2.000 · 1 projeto", "R$ 8.000 · 1 projeto", "R$ 90.000 · 1 projeto"), cols.map { semNbsp(it.subtitulo) })
        val reforma = cols[0].itens.single()
        assertEquals("jun/2027", reforma.quando)
        assertNull(reforma.situacao) // desligado: sem "Cabe"/"Falta"
        val viagem = cols[1].itens.single()
        assertEquals("jan/2028 · 2× a cada 2 anos", viagem.quando)
        assertEquals("Cabe: nessa data vocês terão ~R$ 9.799", semNbsp(viagem.situacao))
        assertTrue(viagem.cabe)
        assertEquals("Falta ~R$ 76.738 nessa data", semNbsp(cols[2].itens.single().situacao))
        assertEquals(listOf(24336, 24360), dados.ocorrencias().filter { it.projeto.nome == "Viagem à praia" }.map { it.mes })
    }

    @Test fun perfil_vazio_usa_padroes_e_o_plano() {
        val d = dados.copy(futuro = Futuro())
        val p = d.perfil()
        assertEquals(30.0, p.idade, 0.0)
        assertEquals(65.0, p.apos, 0.0)
        assertEquals(dados.plano.aporte, p.aporte, 0.0)
        assertEquals(dados.plano.decimo, p.extra, 0.0)
        assertEquals(dados.plano.carteira0, p.patrimonio, 0.0)
        assertEquals("Nenhum", if (d.colunasProjetos(hoje).all { it.itens.isEmpty() }) "Nenhum" else "")
        assertEquals(hoje + 120, limiteVista(VistaFuturo.Dez, hoje, d.simularFuturo(hoje, 0.0)))
    }
}
