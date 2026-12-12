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
import androidx.compose.ui.unit.dp
import com.evilis.apollo.data.Dados
import com.evilis.apollo.data.Meta
import com.evilis.apollo.data.brl0
import com.evilis.apollo.data.dataBR
import com.evilis.apollo.data.dividaQuitada
import com.evilis.apollo.data.metaAtual
import com.evilis.apollo.data.proximasMetas
import com.evilis.apollo.ui.theme.Bom
import com.evilis.apollo.ui.theme.Ruim

@Composable
fun MetasScreen(dados: Dados, padding: PaddingValues) {
    val atual = dados.metaAtual()
    val proximas = dados.proximasMetas().filter { it != atual }
    val conquistadas = dados.metas.filter { it.concluida }.sortedByDescending { it.concluido }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = padding, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (atual != null) {
            item {
                Cartao {
                    Text("Meta de agora", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(atual.nome, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text("${brl0(atual.atual)} de ${brl0(atual.alvo ?: 0.0)} · ${(atual.progresso * 100).toInt()}%")
                    Barra(atual.progresso, MaterialTheme.colorScheme.primary)
                    if (atual.prazo.isNotBlank()) {
                        Text("Prazo: ${atual.prazo}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        if (proximas.isNotEmpty()) {
            item { TituloCartao("Próximas metas", "Na ordem do plano · Metas/ do vault") }
            items(proximas, key = { "p-" + it.nome }) { CartaoMeta(it) }
        }
        if (conquistadas.isNotEmpty()) {
            item { TituloCartao("Conquistadas", "${conquistadas.size} metas") }
            items(conquistadas, key = { "c-" + it.nome }) { m ->
                Cartao {
                    Row(Modifier.fillMaxWidth()) {
                        Text("✓  " + m.nome, Modifier.weight(1f), color = Bom, fontWeight = FontWeight.SemiBold)
                        Text(brl0(m.alvo ?: m.atual), style = MaterialTheme.typography.bodyMedium)
                    }
                    if (m.concluido.isNotBlank()) {
                        Text("Em ${dataBR(m.concluido)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        if (dados.dividas.isNotEmpty()) {
            item { TituloCartao("Dívidas atrasadas", "Finanças.md") }
            items(dados.dividas) { d ->
                val quitada = dados.dividaQuitada(d)
                Cartao {
                    Row(Modifier.fillMaxWidth()) {
                        Text(d["dívida"].orEmpty(), Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                        Text(if (quitada) "Quitada" else "Em aberto", color = if (quitada) Bom else Ruim)
                    }
                    Text("À vista: ${d["à vista"].orEmpty()}", style = MaterialTheme.typography.bodySmall)
                    d["vencida em"]?.takeIf { it.isNotBlank() }?.let {
                        Text("Vencida em ${dataBR(it)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
            Text(m.alvo?.let { brl0(it) } ?: "sem alvo", style = MaterialTheme.typography.bodyMedium)
        }
        if ((m.alvo ?: 0.0) > 0) {
            Barra(m.progresso, MaterialTheme.colorScheme.primary)
            Text(
                "${brl0(m.atual)} guardados · ${(m.progresso * 100).toInt()}%" + if (m.prazo.isNotBlank()) " · prazo ${m.prazo}" else "",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
