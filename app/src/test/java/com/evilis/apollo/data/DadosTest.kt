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

    @Test fun orcamento_igual_ao_painel() {
        assertEquals(listOf("2026-12", "2026-11"), dados.mesesDoOrcamento())
        val dez = dados.tetosDoMes("2026-12")
        assertEquals(
            "Total: R\$ 230,00 de R\$ 535,00 no teto (transição). Vermelho = acima do teto.",
            notaOrcamento(dez, "2026-12").replace('\u00A0', ' '),
        )
        val abr = dados.copy(resumo = dados.resumo + dados.resumo[2].copy(mes = "2027-04"))
        val linhasAbr = abr.tetosDoMes("2027-04").associateBy { it.categoria }
        assertEquals(250.0, linhasAbr.getValue("mercado").teto!!, 0.001)
        assertEquals(
            "Total: R\$ 230,00 de R\$ 460,00 no teto (pós-bolsa). Vermelho = acima do teto.",
            notaOrcamento(abr.tetosDoMes("2027-04"), "2027-04").replace('\u00A0', ' '),
        )
        assertEquals(listOf("2027-04", "2026-12", "2026-11"), abr.mesesDoOrcamento())
        assertTrue(dados.copy(resumo = dados.resumo.take(1)).mesesDoOrcamento().isEmpty())
        assertEquals(2, dez.count { it.gasto == 0.0 })
        assertEquals("Mostrar 2 categorias ainda sem gasto", textoZerados(2, false))
        assertEquals("Esconder categorias sem gasto", textoZerados(2, true))
    }

    @Test fun para_onde_vai_o_dinheiro_usa_media_dos_meses_completos() {
        val m = dados.mediasPorCategoria()!!
        assertEquals(listOf("mercado", "energia"), m.itens.map { it.categoria })
        assertEquals(350.0, m.itens[0].media, 0.001)
        assertEquals("Média mensal de nov/26 a nov/26: R\$ 500", m.subtitulo.replace('\u00A0', ' '))
        val muitas = (1..12).associate { "c$it" to it.toDouble() }
        val outra = dados.copy(resumo = listOf(dados.resumo[1].copy(cat = muitas), dados.resumo[2]))
        val itens = outra.mediasPorCategoria()!!.itens
        assertEquals(11, itens.size)
        assertEquals("outras (2)", itens.last().categoria)
        assertEquals(3.0, itens.last().media, 0.001)
        val semGasto = dados.copy(resumo = listOf(dados.resumo[1].copy(cat = mapOf("lazer" to 0.0)), dados.resumo[2]))
        assertNull(semGasto.mediasPorCategoria())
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

    private fun semNbsp(s: String) = s.replace('\u00A0', ' ')

    @Test fun aba_metas_igual_ao_painel() {
        val reserva = dados.metas.first { it.nome == "Reserva R$ 1.000" }
        val semAlvo = dados.metas.first { it.nome == "Sem alvo" }
        val quitar = dados.metas.first { it.nome == "Quitar cartão atrasado" }
        assertEquals(25, reserva.pct)
        assertEquals(0, semAlvo.pct)
        assertTrue(quitar.feita)
        assertFalse(reserva.feita)
        assertEquals(
            listOf("Falta" to "R$ 750", "Prazo" to "jan/2027", "Ritmo" to "R$ 375/mês"),
            dados.fatosMetaAtual(java.time.LocalDate.of(2026, 12, 13)).map { it.first to semNbsp(it.second) },
        )
        // Prazo vencido: o ritmo usa no mínimo 1 mês.
        assertEquals(
            "R$ 750/mês",
            semNbsp(dados.fatosMetaAtual(java.time.LocalDate.of(2027, 3, 1)).first { it.first == "Ritmo" }.second),
        )
        assertEquals("R$ 250 de R$ 1.000 · 25%", semNbsp(linhaMeta(reserva)))
        assertEquals("valor a definir", linhaMeta(semAlvo))
        assertEquals("R$ 1.000 · 08/12", semNbsp(linhaConquista(quitar)))
        assertEquals("quitada em 08/12 · R$ 1.000,00", semNbsp(dados.situacaoDivida(dados.dividas[0])))
        assertEquals("R$ 1.234,56", semParenteses("R$ 1.234,56 (de R$ 5.000)"))
        assertEquals("Pago R$ 1.000,00 em 08/12", semNbsp(dados.copy(metas = listOf(quitar)).kpiDivida().detalhe))
    }

    @Test fun percentual_e_situacao_da_divida() {
        val base = dados.metas.first { it.nome == "Reserva R$ 1.000" }
        assertEquals(13, base.copy(atual = 125.0).pct) // 12,5% -> 13, como Math.round
        assertEquals(100, base.copy(atual = 1500.0).pct)
        // Meta ligada em aberto: dívida não quitada mostra o separado.
        val aberta = dados.copy(metas = dados.metas.map { if (it.nome == "Quitar cartão atrasado") it.copy(status = "em andamento", concluido = "", atual = 300.0) else it })
        assertEquals("separado R$ 300,00", semNbsp(aberta.situacaoDivida(aberta.dividas[0])))
        assertEquals("separado —", dados.situacaoDivida(mapOf("dívida" to "X", "metas" to "Nenhuma")))
        // Ritmo arredonda meio para cima, como o Intl do painel.
        assertEquals("R$ 3", semNbsp(brl0(2.5)))
    }

    @Test fun datas_curtas() {
        assertEquals("jan/2027", mesAno("2027-01"))
        assertEquals("dez/2026", mesAno("2026-12-31"))
        assertEquals("08/12", diaMes("2026-12-08"))
        assertEquals("2027-13", mesAno("2027-13"))
        assertEquals("27-01", mesAno("27-01"))
    }

    private fun linha(l: Lancamento) = kotlinx.serialization.json.buildJsonArray {
        add(kotlinx.serialization.json.JsonPrimitive(l.data)); add(kotlinx.serialization.json.JsonPrimitive(l.conta))
        add(kotlinx.serialization.json.JsonPrimitive(l.valor)); add(kotlinx.serialization.json.JsonPrimitive(l.tipo))
        add(kotlinx.serialization.json.JsonPrimitive(l.categoria)); add(kotlinx.serialization.json.JsonPrimitive(l.descricao))
    }

    private val comLanc = dados.copy(lanc = listOf(
        Lancamento("2026-11-30", "Conta A", -10.0, "despesa", "mercado", "Feira"),
        Lancamento("2026-12-01", "Conta A", -45.9, "despesa", "mercado", "Mercadinho"),
        Lancamento("2026-12-03", "Conta B", 5.0, "estorno", "mercado", "Devolução"),
        Lancamento("2026-12-05", "Conta A", 4000.0, "receita", "salário CLT", "Salário"),
        Lancamento("2026-12-06", "Conta B", -100.0, "transferencia", "", "Pix para Conta A"),
        Lancamento("2026-12-07", "Conta B", -20.0, "despesa", "lazer", "Cinema"),
    ).map(::linha))

    @Test fun lancamentos_igual_ao_painel() {
        val merc = comLanc.filtrarLancamentos(FiltroLanc(mes = "2026-12", busca = " Mercado "))
        assertEquals(listOf("Devolução", "Mercadinho"), merc.map { it.descricao })
        assertEquals("2 lançamentos · entradas R$ 5,00 · saídas R$ 45,90 (todos os tipos)", semNbsp(resumoLancamentos(merc)))
        // Busca também na conta (pedido da #6) e filtros exatos de conta, tipo e categoria.
        assertEquals(3, comLanc.filtrarLancamentos(FiltroLanc(mes = "2026-12", busca = "conta b")).size)
        assertEquals(listOf("Cinema"), comLanc.filtrarLancamentos(FiltroLanc(conta = "Conta B", tipo = "despesa")).map { it.descricao })
        assertEquals(3, comLanc.filtrarLancamentos(FiltroLanc(categoria = "mercado")).size)
        val consumo = comLanc.filtrarLancamentos(FiltroLanc(mes = "2026-12", soConsumo = true))
        assertEquals(listOf("Cinema", "Devolução", "Mercadinho"), consumo.map { it.descricao })
        assertTrue(resumoLancamentos(consumo, soConsumo = true).endsWith("(só consumo)"))
        assertEquals(listOf("2026-12", "2026-11"), comLanc.mesesDosLancamentos())
        assertEquals(listOf("Conta A", "Conta B"), comLanc.opcoesLanc { it.conta })
        assertEquals(listOf("lazer", "mercado", "salário CLT"), comLanc.opcoesLanc { it.categoria })
        assertEquals("0 lançamentos · entradas R$ 0,00 · saídas R$ 0,00 (todos os tipos)", semNbsp(resumoLancamentos(emptyList())))
    }

    @Test fun gastos_planejados() {
        assertEquals(listOf("Porta", "Torneira"), dados.planejados.map { it["Item"] })
        assertTrue(planejadoFeito(dados.planejados[1]["Status"]))
        assertFalse(planejadoFeito(null))
        assertFalse(planejadoFeito("Feito")) // o painel testa /feito/ sem ignorar maiúsculas
        assertEquals("R$ 80–120", valorPlanejado(dados.planejados[1]["Valor (R$)"]))
        assertEquals("", valorPlanejado(dados.planejados[0]["Valor (R$)"]))
        assertEquals("?", valorPlanejado("?"))
        assertEquals("R$ 0", valorPlanejado("0"))
        assertEquals(1, nivelPrioridade("P1"))
        assertEquals(2, nivelPrioridade("p2"))
        assertEquals(0, nivelPrioridade("—"))
        assertTrue(riscado("~~Viagem cancelada~~"))
        assertFalse(riscado("Viagem"))
        assertEquals("Viagem cancelada", textoSimples("~~Viagem cancelada~~"))
        assertEquals("ver veículos", textoSimples("ver `veículos`"))
    }

    @Test fun numero_em_reais() {
        assertEquals(1234.56, numBR("R$ 1.234,56 (de R$ 5.000)")!!, 0.001)
        assertEquals(1500.0, numBR("1.500")!!, 0.001)
        assertNull(numBR(""))
    }

    @Test fun formatos() {
        assertEquals("dez/26", nomeMes("2026-12"))
        assertEquals("10/12/2026", dataBR("2026-12-10"))
    }
}
