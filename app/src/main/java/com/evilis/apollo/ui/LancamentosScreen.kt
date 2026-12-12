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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.evilis.apollo.data.Dados
import com.evilis.apollo.data.TIPOS_CONSUMO
import com.evilis.apollo.data.brl
import com.evilis.apollo.data.dataBR
import com.evilis.apollo.data.nomeMes
import com.evilis.apollo.ui.theme.Bom

@Composable
fun LancamentosScreen(dados: Dados, padding: PaddingValues) {
    var busca by rememberSaveable { mutableStateOf("") }
    var mes by rememberSaveable { mutableStateOf("") }
    var menuMes by rememberSaveable { mutableStateOf(false) }
    var soConsumo by rememberSaveable { mutableStateOf(false) }
    val todos = remember(dados) { dados.lancamentos.sortedByDescending { it.data } }
    val meses = remember(dados) { todos.map { it.data.take(7) }.distinct() }
    val filtrados = remember(todos, busca, mes, soConsumo) {
        val b = busca.trim().lowercase()
        todos.filter { l ->
            (mes.isEmpty() || l.data.startsWith(mes)) &&
                (!soConsumo || l.tipo in TIPOS_CONSUMO) &&
                (b.isEmpty() || listOf(l.descricao, l.categoria, l.conta, l.tipo).any { it.lowercase().contains(b) })
        }
    }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = padding, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            OutlinedTextField(
                busca, { busca = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Buscar descrição, categoria ou conta") },
                singleLine = true,
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Box {
                    OutlinedButton(onClick = { menuMes = true }) { Text(if (mes.isEmpty()) "Todos os meses" else nomeMes(mes)) }
                    DropdownMenu(expanded = menuMes, onDismissRequest = { menuMes = false }) {
                        DropdownMenuItem(text = { Text("Todos os meses") }, onClick = { mes = ""; menuMes = false })
                        meses.forEach { m -> DropdownMenuItem(text = { Text(nomeMes(m)) }, onClick = { mes = m; menuMes = false }) }
                    }
                }
                FilterChip(selected = soConsumo, onClick = { soConsumo = !soConsumo }, label = { Text("Só consumo") })
            }
        }
        item {
            val total = filtrados.sumOf { it.valor }
            Text(
                "${filtrados.size} lançamentos · soma ${brl(total)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        items(filtrados.take(500)) { l ->
            Column(Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth()) {
                    Text(l.descricao, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, maxLines = 2)
                    Text(
                        brl(l.valor),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (l.valor > 0) Bom else MaterialTheme.colorScheme.onSurface,
                    )
                }
                Text(
                    "${dataBR(l.data)} · ${l.conta} · ${l.tipo} · ${l.categoria}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                HorizontalDivider(Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.outlineVariant)
            }
        }
        if (filtrados.size > 500) {
            item { Text("Mostrando os 500 mais recentes. Use a busca ou o filtro de mês para ver o resto.", style = MaterialTheme.typography.bodySmall) }
        }
    }
}
