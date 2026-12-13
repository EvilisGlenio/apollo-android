package com.evilis.apollo.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.evilis.apollo.data.Dados
import com.evilis.apollo.data.Meta
import com.evilis.apollo.data.brl0
import com.evilis.apollo.data.dataBR
import com.evilis.apollo.data.dividaQuitada
import com.evilis.apollo.data.fatosMetaAtual
import com.evilis.apollo.data.linhaConquista
import com.evilis.apollo.data.linhaMeta
import com.evilis.apollo.data.mesAno
import com.evilis.apollo.data.metaAtual
import com.evilis.apollo.data.proximasMetas
import com.evilis.apollo.data.semParenteses
import com.evilis.apollo.data.situacaoDivida
import com.evilis.apollo.ui.theme.Bom
import com.evilis.apollo.ui.theme.Ruim
import java.time.LocalDate

@Composable
fun MetasScreen(dados: Dados, padding: PaddingValues) {
    val atual = dados.metaAtual()
    val proximas = dados.proximasMetas().filter { it != atual }
    val conquistadas = dados.metas.filter { it.feita }.sortedByDescending { it.concluido }
    val fatos = remember(dados) { dados.fatosMetaAtual(LocalDate.now()) }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = padding, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (atual != null) {
            item {
                Cartao {
                    Text("Meta de agora", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(atual.nome, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Row(verticalAlignment = androidx.compose.ui.Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("${atual.pct}%", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                        Text(
                            "${brl0(atual.atual)} de ${brl0(atual.alvo ?: 0.0)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Barra(atual.pct / 100f, MaterialTheme.colorScheme.primary)
                    fatos.forEach { (k, v) ->
                        Row {
                            Text("$k ", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(v, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
        item { TituloCartao("Próximas metas", "Na ordem do plano · Metas/ do vault") }
        if (proximas.isEmpty()) {
            item { Text("Nenhuma outra meta aberta.", style = MaterialTheme.typography.bodySmall) }
        } else {
            items(proximas, key = { "p-" + it.nome }) { CartaoMeta(it) }
        }
        if (conquistadas.isNotEmpty()) {
            item { TituloCartao("Conquistadas", "${conquistadas.size} de ${dados.metas.size} metas") }
            items(conquistadas, key = { "c-" + it.nome }) { m ->
                Cartao {
                    Text("✓  " + m.nome, color = Bom, fontWeight = FontWeight.SemiBold)
                    linhaConquista(m).takeIf { it.isNotBlank() }?.let {
                        Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        if (dados.dividas.isNotEmpty()) {
            item { TituloCartao("Dívidas atrasadas (histórico)", "Finanças.md") }
            items(dados.dividas) { d ->
                val quitada = dados.dividaQuitada(d)
                Cartao {
                    Text(d["dívida"].orEmpty(), fontWeight = FontWeight.SemiBold)
                    Column {
                        d["vencida em"]?.takeIf { it.isNotBlank() }?.let {
                            Text("Venceu: ${dataBR(it)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text("Negociado: ${semParenteses(d["à vista"].orEmpty())}", style = MaterialTheme.typography.bodySmall)
                        Text(dados.situacaoDivida(d), style = MaterialTheme.typography.bodySmall, color = if (quitada) Bom else Ruim)
                    }
                }
            }
        }
    }
}

@Composable
private fun CartaoMeta(m: Meta) {
    Cartao {
        Row(Modifier.fillMaxWidth()) {
            Text(m.nome, Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
            Text(m.status.ifBlank { "—" }, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(linhaMeta(m), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Barra(m.pct / 100f, MaterialTheme.colorScheme.primary)
        if (m.prazo.isNotBlank()) {
            Text("Prazo: ${mesAno(m.prazo)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
