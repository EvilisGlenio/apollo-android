package com.evilis.apollo.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.evilis.apollo.data.ResumoMes
import com.evilis.apollo.data.brl0
import com.evilis.apollo.data.nomeMes
import com.evilis.apollo.ui.theme.Bom
import com.evilis.apollo.ui.theme.Consumo
import com.evilis.apollo.ui.theme.Renda
import com.evilis.apollo.ui.theme.Ruim

@Composable
fun Cartao(modifier: Modifier = Modifier, conteudo: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp), content = conteudo)
    }
}

@Composable
fun TituloCartao(titulo: String, subtitulo: String? = null) {
    Column {
        Text(titulo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        if (!subtitulo.isNullOrBlank()) {
            Text(subtitulo, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun Kpi(rotulo: String, valor: String, detalhe: String, corValor: Color = Color.Unspecified, modifier: Modifier = Modifier) {
    Cartao(modifier) {
        Text(rotulo, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(valor, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = corValor)
        Text(detalhe, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Barra de progresso simples; com teto, desenha o traço do teto como no painel web. */
@Composable
fun Barra(fracao: Float, cor: Color, modifier: Modifier = Modifier, marcador: Float? = null) {
    val trilho = MaterialTheme.colorScheme.surfaceVariant
    val corMarcador = MaterialTheme.colorScheme.onSurface
    Canvas(modifier.fillMaxWidth().height(10.dp)) {
        val r = CornerRadius(size.height / 2, size.height / 2)
        drawRoundRect(trilho, cornerRadius = r)
        val w = size.width * fracao.coerceIn(0f, 1f)
        if (w > 0f) drawRoundRect(cor, size = Size(w, size.height), cornerRadius = r)
        marcador?.let {
            val x = size.width * it.coerceIn(0f, 1f)
            drawLine(corMarcador, Offset(x, -2f), Offset(x, size.height + 2f), strokeWidth = 3f)
        }
    }
}

@Composable
fun Legenda(cor: Color, texto: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(10.dp).clip(CircleShape).background(cor))
        Spacer(Modifier.width(6.dp))
        Text(texto, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Renda × consumo por mês, em barras lado a lado, com a sobra embaixo. */
@Composable
fun GraficoRendaConsumo(meses: List<ResumoMes>, parcial: (String) -> Boolean) {
    if (meses.isEmpty()) return
    val maximo = meses.maxOf { maxOf(it.renda, it.consumo) }.takeIf { it > 0 } ?: 1.0
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Legenda(Renda, "Renda")
            Legenda(Consumo, "Consumo")
        }
        Row(
            Modifier.fillMaxWidth().height(160.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom,
        ) {
            meses.forEach { m ->
                Row(Modifier.fillMaxHeight(), verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    BarraVertical((m.renda / maximo).toFloat(), Renda)
                    BarraVertical((m.consumo / maximo).toFloat(), Consumo)
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            meses.forEach { m ->
                val sobra = m.renda - m.consumo
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        nomeMes(m.mes) + if (parcial(m.mes)) "*" else "",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        (if (sobra >= 0) "+" else "−") + brl0(kotlin.math.abs(sobra)).replace("R$", "").trim(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (sobra >= 0) Bom else Ruim,
                        maxLines = 1,
                        overflow = TextOverflow.Clip,
                    )
                }
            }
        }
    }
}

@Composable
private fun BarraVertical(fracao: Float, cor: Color) {
    Box(
        Modifier
            .width(12.dp)
            .fillMaxHeight(fracao.coerceIn(0.01f, 1f))
            .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
            .background(cor)
    )
}
