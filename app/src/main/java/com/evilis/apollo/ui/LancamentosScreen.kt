package com.evilis.apollo.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import com.evilis.apollo.data.FiltroLanc
import com.evilis.apollo.data.TIPOS_CONSUMO
import com.evilis.apollo.data.brl
import com.evilis.apollo.data.diaMes
import com.evilis.apollo.data.filtrarLancamentos
import com.evilis.apollo.data.mesesDosLancamentos
import com.evilis.apollo.data.nomeMes
import com.evilis.apollo.data.opcoesLanc
import com.evilis.apollo.data.resumoLancamentos
import com.evilis.apollo.ui.theme.Bom

@Composable
fun LancamentosScreen(dados: Dados, padding: PaddingValues) {
    var busca by rememberSaveable { mutableStateOf("") }
    // Como o painel, abre no mês do último lançamento (e volta para ele quando chegam dados de um mês novo).
    var mes by rememberSaveable(dados.ultimo_lancamento) { mutableStateOf(dados.ultimo_lancamento.take(7)) }
    var conta by rememberSaveable { mutableStateOf("") }
    var tipo by rememberSaveable { mutableStateOf("") }
    var categoria by rememberSaveable { mutableStateOf("") }
    var soConsumo by rememberSaveable { mutableStateOf(false) }
    val meses = remember(dados) { dados.mesesDosLancamentos() }
    val contas = remember(dados) { dados.opcoesLanc { it.conta } }
    val tipos = remember(dados) { dados.opcoesLanc { it.tipo } }
    val categorias = remember(dados) { dados.opcoesLanc { it.categoria } }
    val filtro = FiltroLanc(mes, conta, tipo, categoria, busca, soConsumo)
    val filtrados = remember(dados, filtro) { dados.filtrarLancamentos(filtro) }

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
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Seletor("Todos os meses", mes, meses, ::nomeMes) { mes = it }
                FilterChip(
                    selected = soConsumo,
                    onClick = { soConsumo = !soConsumo; if (soConsumo && tipo.isNotEmpty() && tipo !in TIPOS_CONSUMO) tipo = "" },
                    label = { Text("Só consumo") },
                )
                Seletor("Todas as contas", conta, contas) { conta = it }
                Seletor("Todos os tipos", tipo, tipos) { tipo = it; if (it.isNotEmpty() && it !in TIPOS_CONSUMO) soConsumo = false }
                Seletor("Todas as categorias", categoria, categorias) { categoria = it }
            }
        }
        item {
            Text(
                resumoLancamentos(filtrados, soConsumo),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (filtrados.isEmpty()) {
            item { Text("Nenhum lançamento com esses filtros.", style = MaterialTheme.typography.bodySmall) }
        }
        // Lista preguiçosa: só compõe o que está na tela, então mostra todos, sem o corte de 500 do painel.
        items(filtrados, contentType = { "lanc" }) { l ->
            Column(Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth()) {
                    Text(l.descricao, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, maxLines = 2)
                    Text(
                        brl(l.valor),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (l.valor < 0) MaterialTheme.colorScheme.onSurface else Bom,
                    )
                }
                Text(
                    "${diaMes(l.data)} · ${l.conta} · ${l.tipo} · ${l.categoria.ifBlank { "—" }}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                HorizontalDivider(Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.outlineVariant)
            }
        }
    }
}

/** Botão com menu de opções; "" = todos. */
@Composable
private fun Seletor(todos: String, valor: String, opcoes: List<String>, fmt: (String) -> String = { it }, onChange: (String) -> Unit) {
    var aberto by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { aberto = true }) { Text(if (valor.isEmpty()) todos else fmt(valor), maxLines = 1) }
        DropdownMenu(expanded = aberto, onDismissRequest = { aberto = false }) {
            DropdownMenuItem(text = { Text(todos) }, onClick = { onChange(""); aberto = false })
            opcoes.forEach { o -> DropdownMenuItem(text = { Text(fmt(o)) }, onClick = { onChange(o); aberto = false }) }
        }
    }
}
