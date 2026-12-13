package com.evilis.apollo.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.evilis.apollo.data.Dados
import com.evilis.apollo.data.nivelPrioridade
import com.evilis.apollo.data.planejadoFeito
import com.evilis.apollo.data.riscado
import com.evilis.apollo.data.textoSimples
import com.evilis.apollo.data.valorPlanejado
import com.evilis.apollo.ui.theme.Alerta
import com.evilis.apollo.ui.theme.Bom
import com.evilis.apollo.ui.theme.Ruim

/** Aba Gastos planejados: as linhas do Gastos planejados.md, na ordem do arquivo (painel: #t-plan). */
@Composable
fun PlanejadosScreen(dados: Dados, padding: PaddingValues) {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = padding, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text(
                "Pagos com o pote de consertos · Gastos planejados.md",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (dados.planejados.isEmpty()) {
            item { Text("Nenhum gasto planejado.", style = MaterialTheme.typography.bodySmall) }
        }
        items(dados.planejados) { p ->
            Cartao {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        p["Prioridade"].orEmpty(),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = when (nivelPrioridade(p["Prioridade"])) {
                            1 -> Ruim
                            2 -> Alerta
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                    val item = p["Item"].orEmpty()
                    Text(
                        textoSimples(item),
                        Modifier.weight(1f),
                        fontWeight = FontWeight.SemiBold,
                        textDecoration = if (riscado(item)) TextDecoration.LineThrough else null,
                    )
                    val status = p["Status"].orEmpty()
                    if (status.isNotBlank()) {
                        Text(
                            status,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (planejadoFeito(status)) Bom else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                listOf(p["Área"].orEmpty(), valorPlanejado(p["Valor (R$)"]))
                    .filter { it.isNotBlank() && it != "—" }
                    .takeIf { it.isNotEmpty() }
                    ?.let { Text(it.joinToString(" · "), style = MaterialTheme.typography.bodySmall) }
                p["Observação"]?.takeIf { it.isNotBlank() }?.let {
                    Text(textoSimples(it), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
