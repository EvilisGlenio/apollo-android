package com.evilis.apollo.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DadosTest {
    private val dados: Dados = Dados.ler(
        javaClass.classLoader!!.getResource("dados-exemplo.json")!!.readText(Charsets.UTF_8)
    )

    @Test fun le_campos_basicos_e_ignora_chaves_desconhecidas() {
        assertEquals(1, dados.versao)
        assertEquals("2026-12-10", dados.ultimo_lancamento)
        assertEquals(3, dados.resumo.size)
        assertEquals(listOf(300.0, 250.0), dados.tetos["mercado"])
        assertNull(dados.saldos[1].saldo)
        assertNull(dados.metas[2].alvo)
    }

    @Test fun converte_lancamentos() {
        val l = dados.lancamentos
        assertEquals(2, l.size)
        assertEquals(-45.9, l[0].valor, 0.001)
        assertEquals("mercado", l[0].categoria)
    }

    @Test fun caixa_soma_so_saldos_conhecidos() {
        assertEquals(200.0, dados.caixa(), 0.001)
    }

    @Test fun detalhe_da_caixa_conta_so_saldos_positivos() {
        assertEquals("2 contas com saldo · valores com ~ são estimativa", dados.detalheCaixa())
        val comZeroENegativo = dados.copy(
            saldos = dados.saldos + listOf(Saldo("Zerada", 0.0), Saldo("Negativa", -10.0)),
        )
        assertEquals("2 contas com saldo · valores com ~ são estimativa", comZeroENegativo.detalheCaixa())
        val semPositivas = dados.copy(saldos = listOf(Saldo("Zerada", 0.0), Saldo("Sem valor")))
        assertEquals("Soma dos saldos do Home.md (os com ~ são estimativa)", semPositivas.detalheCaixa())
    }

    @Test fun frase_do_mes_igual_ao_painel() {
        assertEquals(
            "Dezembro até agora: sobraram R\$ 3.000 (renda R\$ 4.000 − consumo R\$ 1.000). " +
                "Dívidas atrasadas quitadas. Próxima meta: Reserva R\$ 1.000.",
            dados.fraseDoMes()?.replace('\u00A0', ' '),
        )
    }

    @Test fun nota_do_grafico() {
        assertEquals(
            "Linha verde/vermelha = sobra do mês. * mês em andamento. Julho fica fora: só há compras do cartão.",
            notaGrafico(true),
        )
        assertEquals("Linha verde/vermelha = sobra do mês. Julho fica fora: só há compras do cartão.", notaGrafico(false))
    }

    @Test fun resumo_das_tarefas() {
        assertEquals("1 pendentes · 1 feitas", dados.resumoTarefas())
    }

    @Test fun meses_com_renda_e_parcial() {
        assertEquals(listOf("2026-11", "2026-12"), dados.mesesComRenda().map { it.mes })
        assertTrue(dados.mesParcial("2026-12"))
        assertFalse(dados.mesParcial("2026-11"))
    }

    @Test fun tetos_usam_a_fase_do_mes() {
        assertEquals(0, faseTeto("2027-03"))
        assertEquals(1, faseTeto("2027-04"))
        val nov = dados.tetosDoMes("2026-11").associateBy { it.categoria }
        assertTrue(nov.getValue("mercado").estourou)
        assertFalse(nov.getValue("energia").estourou)
        val dez = dados.tetosDoMes("2026-12").associateBy { it.categoria }
        assertNull(dez.getValue("categoria nova").teto)
        assertEquals(0.0, dez.getValue("lazer").gasto, 0.001)
    }

    @Test fun metas_e_dividas() {
        assertEquals("Sem alvo", dados.proximasMetas().first().nome)
        assertEquals("Reserva R$ 1.000", dados.metaAtual()?.nome)
        assertTrue(dados.dividaQuitada(dados.dividas[0]))
        val k = dados.kpiDivida()
        assertEquals("Meta de agora", k.rotulo)
        assertEquals("25%", k.valor)
        assertTrue(k.positivo)
    }

    @Test fun numero_em_reais() {
        assertEquals(2067.48, numBR("R$ 2.067,48 (de R$ 6.066)")!!, 0.001)
        assertEquals(1500.0, numBR("1.500")!!, 0.001)
        assertNull(numBR(""))
    }

    @Test fun formatos() {
        assertEquals("dez/26", nomeMes("2026-12"))
        assertEquals("10/12/2026", dataBR("2026-12-10"))
    }
}
