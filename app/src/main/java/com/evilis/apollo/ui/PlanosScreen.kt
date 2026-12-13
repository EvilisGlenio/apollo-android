package com.evilis.apollo.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.evilis.apollo.data.Dados
import com.evilis.apollo.data.EstadoPasso
import com.evilis.apollo.data.GraficoPlano
import com.evilis.apollo.data.brl0
import com.evilis.apollo.data.cortes
import com.evilis.apollo.data.fatiasArca
import com.evilis.apollo.data.grafico
import com.evilis.apollo.data.indiceDe
import com.evilis.apollo.data.nomeIndice
import com.evilis.apollo.data.notaCortes
import com.evilis.apollo.data.notaGrafico
import com.evilis.apollo.data.numeros
import com.evilis.apollo.data.passosDoPlano
import com.evilis.apollo.data.pctArca
import com.evilis.apollo.data.subtituloGrafico
import com.evilis.apollo.ui.theme.Bom
import com.evilis.apollo.ui.theme.Consumo
import com.evilis.apollo.ui.theme.Renda
import com.evilis.apollo.ui.theme.Reserva
import com.evilis.apollo.ui.theme.Serie7
import java.time.LocalDate

/** Aba Planos (painel: seção "nosso plano"): passos, reserva e carteira, cortes e carteira ARCA. */
@Composable
fun PlanosScreen(dados: Dados, padding: PaddingValues, hoje: Int = indiceDe(LocalDate.now())) {
    val p = dados.plano
    val passos = remember(dados, hoje) { dados.passosDoPlano(hoje) }
    val numeros = remember(dados, hoje) { p.numeros(hoje) }
    val grafico = remember(dados, hoje) { p.grafico(hoje) }
    val cortes = remember(dados, hoje) { p.cortes(hoje) }
    val arca = remember(dados) { dados.fatiasArca() }
    val fraco = MaterialTheme.colorScheme.onSurfaceVariant

    LazyColumn(Modifier.fillMaxSize(), contentPadding = padding, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Cartao {
                TituloCartao("Nosso plano", "Do nome limpo aos primeiros investimentos, passo a passo")
                passos.forEach { s ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        val (marca, cor) = when (s.estado) {
                            EstadoPasso.Feito -> "✓" to Bom
                            EstadoPasso.Agora -> "●" to MaterialTheme.colorScheme.primary
                            EstadoPasso.Depois -> "○" to fraco
                        }
                        Text(marca, Modifier.width(18.dp), color = cor, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                        Column(Modifier.weight(1f)) {
                            Text(s.nome, fontWeight = if (s.estado == EstadoPasso.Agora) FontWeight.Bold else FontWeight.SemiBold)
                            if (s.quando.isNotBlank()) Text(s.quando, style = MaterialTheme.typography.bodySmall, color = fraco)
                            s.detalhe?.takeIf { it.isNotBlank() }?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                        }
                    }
                }
            }
        }
        item {
            Cartao {
                TituloCartao("Reserva e carteira, mês a mês", p.subtituloGrafico())
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Legenda(Reserva, "Reserva de emergência")
                    Legenda(Renda, "Carteira de investimentos")
                }
                numeros.chunked(2).forEach { par ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        par.forEach { n ->
                            Column(Modifier.weight(1f)) {
                                Text(n.rotulo, style = MaterialTheme.typography.bodySmall, color = fraco)
                                Text(n.valor, fontWeight = FontWeight.Bold)
                                n.detalhe?.takeIf { it.isNotBlank() }?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = fraco) }
                            }
                        }
                        if (par.size == 1) Column(Modifier.weight(1f)) {}
                    }
                }
                GraficoReservaCarteira(grafico)
                Text(p.notaGrafico(), style = MaterialTheme.typography.bodySmall, color = fraco)
            }
        }
        item {
            Cartao {
                TituloCartao("E se a gente cortar mais?", "Cada real cortado do mês vai para a carteira")
                Linha("Cortando por mês", "Aporte", "R$ 10 mil em", cabecalho = true)
                cortes.forEach { c -> Linha(c.rotulo, c.aporte, c.quando, negrito = c.atual) }
                p.notaCortes(hoje).takeIf { it.isNotBlank() }?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = fraco) }
            }
        }
        if (arca.isNotEmpty()) item {
            Cartao {
                TituloCartao("Carteira ARCA", "Como os R$ 10 mil se dividem (Finclass)")
                val cores = listOf(Renda, Consumo, Reserva, Serie7)
                Row(Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(6.dp))) {
                    arca.forEachIndexed { i, a -> Row(Modifier.weight(a.pct.toFloat()).height(12.dp).background(cores[i % 4])) {} }
                }
                arca.forEachIndexed { i, a ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Legenda(cores[i % 4], "")
                        Text(a.grupo, Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                        Text(pctArca(a.pct), style = MaterialTheme.typography.bodySmall)
                        Text(brl0(a.valor), Modifier.width(72.dp), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.End)
                    }
                }
            }
        }
    }
}

@Composable
private fun Linha(a: String, b: String, c: String, cabecalho: Boolean = false, negrito: Boolean = false) {
    val estilo = if (cabecalho) MaterialTheme.typography.labelSmall else MaterialTheme.typography.bodySmall
    val peso = if (negrito) FontWeight.SemiBold else null
    val cor = if (cabecalho) MaterialTheme.colorScheme.onSurfaceVariant else Color.Unspecified
    Row(Modifier.fillMaxWidth()) {
        Text(a, Modifier.weight(1.2f), style = estilo, fontWeight = peso, color = cor)
        Text(b, Modifier.weight(1f), style = estilo, fontWeight = peso, color = cor, textAlign = TextAlign.End)
        Text(c, Modifier.weight(1f), style = estilo, fontWeight = peso, color = cor, textAlign = TextAlign.End)
    }
}

/** Reserva e carteira de hoje até 8 meses depois do 1º marco, com a linha tracejada do marco (painel: #pg-ch). */
@Composable
private fun GraficoReservaCarteira(g: GraficoPlano) {
    val n = g.carteira.size - 1
    if (n <= 0) return
    val topo = (listOf(g.alvo, g.reserva.filterNotNull().maxOrNull() ?: 0.0) + g.carteira.filterNotNull()).max() * 1.1
    val fraco = MaterialTheme.colorScheme.onSurfaceVariant
    Text("${g.nomeAlvo} · ${brl0(g.alvo)}", style = MaterialTheme.typography.labelSmall, color = Renda)
    Canvas(Modifier.fillMaxWidth().height(200.dp)) {
        fun x(k: Int) = size.width * k / n
        fun y(v: Double) = (size.height * (1 - v / topo)).toFloat()
        drawLine(Renda.copy(alpha = 0.7f), Offset(0f, y(g.alvo)), Offset(size.width, y(g.alvo)), 1.5f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f)))
        fun serie(vals: List<Double?>, cor: Color) {
            val linha = Path()
            val area = Path()
            var k0 = -1
            var k1 = -1
            vals.forEachIndexed { k, v ->
                if (v == null) return@forEachIndexed
                if (k0 < 0) { k0 = k; linha.moveTo(x(k), y(v)); area.moveTo(x(k), y(v)) } else { linha.lineTo(x(k), y(v)); area.lineTo(x(k), y(v)) }
                k1 = k
            }
            if (k0 < 0) return
            area.lineTo(x(k1), y(0.0)); area.lineTo(x(k0), y(0.0)); area.close()
            drawPath(area, cor.copy(alpha = 0.1f))
            drawPath(linha, cor, style = Stroke(width = 5f))
        }
        serie(g.reserva, Reserva)
        serie(g.carteira, Renda)
        g.mesReserva?.let { m -> if (m - g.inicio in 0..n) drawCircle(Reserva, 10f, Offset(x(m - g.inicio), y(g.reserva[m - g.inicio] ?: 0.0))) }
        val ka = g.mesAlvo - g.inicio
        if (ka in 0..n) g.carteira[ka]?.let { drawCircle(Renda, 12f, Offset(x(ka), y(it))) }
    }
    Row(Modifier.fillMaxWidth()) {
        Text(nomeIndice(g.inicio), Modifier.weight(1f), style = MaterialTheme.typography.labelSmall, color = fraco)
        Text(nomeIndice(g.inicio + n), style = MaterialTheme.typography.labelSmall, color = fraco)
    }
}
