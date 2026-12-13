package com.evilis.apollo.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.evilis.apollo.data.Dados
import com.evilis.apollo.data.PontoFuturo
import com.evilis.apollo.data.VistaFuturo
import com.evilis.apollo.data.aporteNecessario
import com.evilis.apollo.data.brl0
import com.evilis.apollo.data.chamadaFuturo
import com.evilis.apollo.data.colunasProjetos
import com.evilis.apollo.data.indiceDe
import com.evilis.apollo.data.limiteVista
import com.evilis.apollo.data.numJs
import com.evilis.apollo.data.ocorrencias
import com.evilis.apollo.data.perfil
import com.evilis.apollo.data.simularFuturo
import com.evilis.apollo.ui.theme.Bom
import com.evilis.apollo.ui.theme.Consumo
import com.evilis.apollo.ui.theme.Renda
import com.evilis.apollo.ui.theme.Reserva
import com.evilis.apollo.ui.theme.Ruim
import java.time.LocalDate

/** Aba Futuro, só leitura (painel: aba Futuro sem os controles de edição). Para mudar, edita-se o Futuro.md. */
@Composable
fun FuturoScreen(dados: Dados, padding: PaddingValues, hoje: Int = indiceDe(LocalDate.now())) {
    var vista by rememberSaveable { mutableStateOf(VistaFuturo.Tudo) }
    val perfil = remember(dados) { dados.perfil() }
    val sim = remember(dados, hoje) { dados.simularFuturo(hoje, perfil.aporte) }
    val ideal = remember(dados, hoje) { dados.simularFuturo(hoje, dados.aporteNecessario(hoje)) }
    val chamada = remember(dados, hoje) { dados.chamadaFuturo(hoje) }
    val colunas = remember(dados, hoje) { dados.colunasProjetos(hoje) }
    val fraco = MaterialTheme.colorScheme.onSurfaceVariant

    LazyColumn(Modifier.fillMaxSize(), contentPadding = padding, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Cartao {
                Text(chamada.principal, fontWeight = FontWeight.SemiBold)
                Text(chamada.situacao, style = MaterialTheme.typography.bodySmall, color = if (chamada.chega) Bom else Ruim)
            }
        }
        item {
            Cartao {
                TituloCartao(
                    "Nosso futuro",
                    "Em dinheiro de hoje: o rendimento já desconta a inflação. Os marcadores são os projetos ligados.",
                )
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    VistaFuturo.entries.forEach { v ->
                        FilterChip(selected = vista == v, onClick = { vista = v }, label = { Text(v.rotulo) })
                    }
                }
                val lim = limiteVista(vista, hoje, sim)
                val marcas = dados.ocorrencias().filter { it.projeto.ativo && it.mes in hoje..lim }.map { it.mes }
                GraficoFuturo(sim.pontos.filter { it.mes <= lim }, ideal.pontos.filter { it.mes <= lim }, hoje, lim, sim.aposentadoria, marcas)
                Row(Modifier.fillMaxWidth()) {
                    Text("${numJs(perfil.idade)} anos", Modifier.weight(1f), style = MaterialTheme.typography.labelSmall, color = fraco)
                    if (sim.aposentadoria <= lim) {
                        Text("aposentadoria · ${numJs(perfil.apos)} anos", Modifier.weight(1f), style = MaterialTheme.typography.labelSmall, color = fraco)
                    }
                    Text(numJs(Math.floor(perfil.idade + (lim - hoje) / 12.0)) + " anos", style = MaterialTheme.typography.labelSmall, color = fraco)
                }
                Legenda(Reserva, "Patrimônio projetado")
                Legenda(Renda, "Do nosso bolso (investido)")
                Legenda(Consumo, "Caminho ideal para a aposentadoria (tracejado)")
            }
        }
        item {
            Cartao {
                TituloCartao("Valores do Futuro.md", "Para mudar, edite o Futuro.md (o app só lê)")
                listOf(
                    "Idade para aposentar" to "${numJs(perfil.apos)} anos",
                    "Renda desejada por mês" to brl0(perfil.renda),
                    "Outras fontes (INSS, aluguel, negócio)" to brl0(perfil.outras),
                    "Investimento mensal" to brl0(perfil.aporte),
                    "Idade hoje" to numJs(perfil.idade),
                    "Viver até (idade)" to numJs(perfil.ate),
                    "Patrimônio investido hoje" to brl0(perfil.patrimonio),
                    "Extra todo dezembro (13º)" to brl0(perfil.extra),
                    "Rendimento acima da inflação" to "${numJs(perfil.rend)}% ao ano",
                ).forEach { (k, v) ->
                    Row(Modifier.fillMaxWidth()) {
                        Text(k, Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, color = fraco)
                        Text(v, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
        item { TituloCartao("Nossos projetos", "O valor sai do patrimônio na data do projeto.") }
        colunas.forEach { col ->
            item {
                Cartao {
                    TituloCartao(col.nome, col.subtitulo)
                    if (col.itens.isEmpty()) Text("Nenhum projeto aqui ainda.", style = MaterialTheme.typography.bodySmall, color = fraco)
                    col.itens.forEach { p ->
                        Column(Modifier.alpha(if (p.ativo) 1f else 0.55f)) {
                            Text(p.quando + if (p.ativo) "" else " · desligado", style = MaterialTheme.typography.bodySmall, color = fraco)
                            Row(Modifier.fillMaxWidth()) {
                                Text(p.nome, Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                                Text(p.valor, fontWeight = FontWeight.SemiBold)
                            }
                            p.situacao?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = if (p.cabe) Bom else Ruim) }
                        }
                    }
                }
            }
        }
    }
}

/** Patrimônio (área), investido (área) e caminho ideal (tracejado), com a linha da aposentadoria e os projetos. */
@Composable
private fun GraficoFuturo(pts: List<PontoFuturo>, ideal: List<PontoFuturo>, hoje: Int, lim: Int, apos: Int, marcas: List<Int>) {
    if (pts.size < 2) return
    val topo = maxOf(pts.maxOf { it.patrimonio }, ideal.maxOfOrNull { it.patrimonio } ?: 0.0, 1.0)
    val linhaApos = MaterialTheme.colorScheme.onSurfaceVariant
    Canvas(Modifier.fillMaxWidth().height(220.dp)) {
        fun x(m: Int) = size.width * (m - hoje) / maxOf(lim - hoje, 1)
        fun y(v: Double) = (size.height * (1 - maxOf(v, 0.0) / topo)).toFloat()
        fun serie(lista: List<PontoFuturo>, cor: Color, valor: (PontoFuturo) -> Double, area: Boolean, tracejada: Boolean = false) {
            if (lista.isEmpty()) return
            val linha = Path()
            lista.forEachIndexed { i, p -> if (i == 0) linha.moveTo(x(p.mes), y(valor(p))) else linha.lineTo(x(p.mes), y(valor(p))) }
            if (area) {
                val a = Path().apply { addPath(linha); lineTo(x(lista.last().mes), y(0.0)); lineTo(x(lista.first().mes), y(0.0)); close() }
                drawPath(a, cor.copy(alpha = 0.18f))
            }
            drawPath(linha, cor, style = Stroke(width = 4f, pathEffect = if (tracejada) PathEffect.dashPathEffect(floatArrayOf(14f, 10f)) else null))
        }
        serie(pts, Reserva, { it.patrimonio }, area = true)
        serie(pts, Renda, { it.investido }, area = true)
        serie(ideal, Consumo, { it.patrimonio }, area = false, tracejada = true)
        if (apos <= lim) {
            drawLine(linhaApos, Offset(x(apos), 0f), Offset(x(apos), size.height), 2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 8f)))
        }
        val porMes = pts.associateBy { it.mes }
        marcas.forEach { m -> drawCircle(Reserva, 9f, Offset(x(m), y(porMes[m - 1]?.patrimonio ?: 0.0))) }
    }
}
