package com.evilis.apollo.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.evilis.apollo.data.Dados
import com.evilis.apollo.data.brl
import com.evilis.apollo.data.brl0
import com.evilis.apollo.data.mesParcial
import com.evilis.apollo.data.nomeMes
import com.evilis.apollo.data.tetosDoMes
import com.evilis.apollo.ui.theme.Consumo
import com.evilis.apollo.ui.theme.Renda
import com.evilis.apollo.ui.theme.Ruim

@Composable
fun OrcamentoScreen(dados: Dados, padding: PaddingValues) {
    val meses = dados.resumo.map { it.mes }.reversed()
    var mes by rememberSaveable { mutableStateOf(meses.firstOrNull().orEmpty()) }
    var menu by rememberSaveable { mutableStateOf(false) }
    var mostrarZerados by rememberSaveable { mutableStateOf(false) }
    val linhas = dados.tetosDoMes(mes)
    val visiveis = if (mostrarZerados) linhas else linhas.filter { it.gasto != 0.0 }
    val maximo = linhas.maxOfOrNull { maxOf(it.gasto, it.teto ?: 0.0) }?.takeIf { it > 0 } ?: 1.0
    val totalGasto = linhas.sumOf { it.gasto }
    val totalTeto = linhas.sumOf { it.teto ?: 0.0 }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = padding, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box {
                    OutlinedButton(onClick = { menu = true }) {
                        Text(if (mes.isBlank()) "Mês" else nomeMes(mes) + if (dados.mesParcial(mes)) " (em andamento)" else "")
                    }
                    DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                        meses.forEach { m ->
                            DropdownMenuItem(text = { Text(nomeMes(m)) }, onClick = { mes = m; menu = false })
                        }
                    }
                }
                FilterChip(selected = mostrarZerados, onClick = { mostrarZerados = !mostrarZerados }, label = { Text("Mostrar zerados") })
            }
        }
        item {
            Cartao {
                TituloCartao("Gastos do mês × teto", "Barra = gasto · traço = teto (Orçamento.md)")
                Text(
                    "Total: ${brl0(totalGasto)} de ${brl0(totalTeto)}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (totalGasto > totalTeto) Ruim else MaterialTheme.colorScheme.onSurface,
                )
            }
        }
        items(visiveis, key = { it.categoria }) { l ->
            Cartao {
                Row(Modifier.fillMaxWidth()) {
                    Text(l.categoria, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                    Text(
                        brl0(l.gasto) + (l.teto?.let { " / " + brl0(it) } ?: ""),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (l.estourou) Ruim else MaterialTheme.colorScheme.onSurface,
                    )
                }
                Barra(
                    (l.gasto / maximo).toFloat(),
                    if (l.estourou) Ruim else Renda,
                    marcador = l.teto?.let { (it / maximo).toFloat() },
                )
                Text(
                    when {
                        l.teto == null -> "Sem teto definido"
                        l.estourou -> "Estourou ${brl(l.gasto - l.teto)}"
                        else -> "Resta ${brl(l.teto - l.gasto)}"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (l.estourou) Ruim else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        val gastos = linhas.filter { it.gasto > 0 }
        if (gastos.isNotEmpty() && totalGasto > 0) {
            item {
                Cartao {
                    TituloCartao("Para onde vai o dinheiro", "Parte de cada categoria no consumo de ${nomeMes(mes)}")
                    gastos.take(8).forEach { l ->
                        val parte = l.gasto / totalGasto
                        Column {
                            Row(Modifier.fillMaxWidth()) {
                                Text(l.categoria, Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                                Text("${(parte * 100).toInt()}%", style = MaterialTheme.typography.bodySmall)
                            }
                            Barra(parte.toFloat(), Consumo)
                        }
                    }
                }
            }
        }
    }
}
