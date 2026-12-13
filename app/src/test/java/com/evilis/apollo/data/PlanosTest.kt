package com.evilis.apollo.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Valores esperados tirados do JS do painel ("nosso plano"), rodado em node com o plano do fixture
 * e hoje = dez/2026.
 */
class PlanosTest {
    private val dados = Dados.ler(javaClass.classLoader!!.getResource("dados-exemplo.json")!!.readText(Charsets.UTF_8))
    private val p = dados.plano
    private val hoje = 2026 * 12 + 11
    private fun semNbsp(s: String?) = s?.replace(' ', ' ')

    @Test fun meses_e_anos() {
        assertEquals(hoje, indiceMes("2026-12"))
        assertEquals(hoje, indiceDe(java.time.LocalDate.of(2026, 12, 13)))
        assertNull(indiceMes("dez"))
        assertEquals("abr/2027", nomeIndice(indiceMes("2027-04")!!))
        assertEquals("7 anos e 7 meses", anos(91))
        assertEquals("1 ano", anos(12))
        assertEquals("1 mês", anos(1))
        assertEquals("agora", anos(0))
    }

    @Test fun carteira_como_o_painel() {
        val sim = p.simular(hoje)
        assertEquals(1000.0, sim.valores[indiceMes("2027-04")]!!, 0.001)
        assertEquals(1055.0, sim.valores[indiceMes("2027-05")]!!, 0.001)
        assertEquals(1110.275, sim.valores[indiceMes("2027-06")]!!, 0.001)
        assertEquals("dez/2030", nomeIndice(sim.quando(10000.0)!!))
        assertEquals(2100.0, p.reservaEm(indiceMes("2027-01")!!)!!, 0.001)
        assertNull(p.reservaEm(indiceMes("2026-11")!!))
        assertEquals(indiceMes("2027-02"), p.mesReservaCompleta())
    }

    @Test fun passos_do_plano() {
        val passos = dados.passosDoPlano(hoje)
        assertEquals(
            listOf(
                "Dívidas atrasadas quitadas", "Reserva de R$ 1.000", "Reserva de 3 meses (R$ 3.000)",
                "Começar a investir", "Primeiros R$ 10 mil investidos", "R$ 20 mil investidos",
            ),
            passos.map { semNbsp(it.nome) },
        )
        assertEquals(
            listOf(EstadoPasso.Feito, EstadoPasso.Agora, EstadoPasso.Depois, EstadoPasso.Depois, EstadoPasso.Depois, EstadoPasso.Depois),
            passos.map { it.estado },
        )
        assertEquals("feito em 08/12", passos[0].quando)
        assertEquals("Pago R$ 1.000 · nome limpo", semNbsp(passos[0].detalhe))
        assertEquals("meta: fev/2027", passos[2].quando)
        assertEquals("abr/2027", passos[3].quando)
        assertEquals("Carteira ARCA, começando com ~R$ 1.000", semNbsp(passos[3].detalhe))
        assertEquals("previsão: jul/2034", passos[5].quando)
    }

    @Test fun numeros_grafico_e_cortes() {
        val nums = p.numeros(hoje)
        assertEquals(listOf("Aporte por mês", "13º na carteira", "R$ 10 mil investidos", "R$ 20 mil investidos"), nums.map { semNbsp(it.rotulo) })
        assertEquals("a partir de mai/2027", nums[0].detalhe)
        assertEquals("dez/2030", nums[2].valor)
        assertEquals("daqui a 4 anos", nums[2].detalhe)
        assertEquals("Rendimento estimado da carteira: 0,5% ao mês. Valores do Planos.md e da Previsão.", p.subtituloGrafico())
        val g = p.grafico(hoje)
        assertEquals(57, g.reserva.size)
        assertEquals(listOf(1200.0, 2100.0, 3000.0, 3000.0, 3000.0), g.reserva.take(5))
        assertEquals(3000.0, g.reserva.last()!!, 0.001)
        assertEquals(listOf(null, null, null, null, 1000.0), g.carteira.take(5))
        assertEquals(10277.61, g.carteira[g.mesAlvo - hoje]!!, 0.01)
        assertEquals(
            listOf("dez/2030", "dez/2029", "fev/2029", "dez/2028", "jun/2028"),
            p.cortes(hoje).map { it.quando },
        )
        assertEquals("+ R$ 100", semNbsp(p.cortes(hoje)[1].rotulo))
        assertEquals("R$ 150", semNbsp(p.cortes(hoje)[1].aporte))
        assertEquals("Cortar R$ 100 por mês (um delivery por semana, mais ou menos) adianta a meta em 1 ano.", semNbsp(p.notaCortes(hoje)))
    }

    @Test fun carteira_arca() {
        val f = dados.fatiasArca()
        assertEquals(listOf("A: Ações", "C: Caixa"), f.map { it.grupo })
        assertEquals(20.0, f[0].pct, 0.001)
        assertEquals(2000.0, f[0].valor, 0.001)
        assertEquals("20%", pctArca(20.0))
        assertEquals("12.5%", pctArca(12.5))
    }

    @Test fun plano_vazio_nao_quebra() {
        val vazio = Plano()
        assertEquals(hoje, vazio.simular(hoje).ini)
        assertEquals(69, vazio.grafico(hoje).carteira.size)
        assertEquals("", vazio.notaCortes(hoje))
    }
}
