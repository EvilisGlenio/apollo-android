package com.evilis.apollo.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.evilis.apollo.data.Dados
import com.evilis.apollo.data.brl
import com.evilis.apollo.data.brl0
import com.evilis.apollo.data.caixa
import com.evilis.apollo.data.kpiDivida
import com.evilis.apollo.data.mesParcial
import com.evilis.apollo.data.detalheCaixa
import com.evilis.apollo.data.mesesComRenda
import com.evilis.apollo.data.resumoTarefas
import com.evilis.apollo.data.metaAtual
import com.evilis.apollo.data.nomeMes
import com.evilis.apollo.data.nomeMesLongo
import com.evilis.apollo.ui.theme.Bom
import com.evilis.apollo.ui.theme.Ruim

@Composable
fun VisaoScreen(dados: Dados, padding: PaddingValues) {
    val meses = dados.mesesComRenda()
    val ultimo = meses.lastOrNull()
    val anterior = meses.getOrNull(meses.size - 2)
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = padding,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (ultimo != null) {
            item {
                val sobra = ultimo.renda - ultimo.consumo
                val parcial = dados.mesParcial(ultimo.mes)
                val prox = dados.metaAtual()
                Cartao {
                    Text(
                        nomeMesLongo(ultimo.mes) + (if (parcial) " até agora: " else ": ") +
                            (if (sobra >= 0) "sobraram " else "faltaram ") + brl0(kotlin.math.abs(sobra)) +
                            " (renda ${brl0(ultimo.renda)} − consumo ${brl0(ultimo.consumo)})." +
                            (prox?.let { " Próxima meta: ${it.nome}." } ?: ""),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }
        item {
            Kpi("Dinheiro nas contas", brl(dados.caixa()), dados.detalheCaixa())
        }
        if (ultimo != null) {
            val sufixo = " · " + nomeMes(ultimo.mes) + if (dados.mesParcial(ultimo.mes)) " (parcial)" else ""
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Kpi(
                        "Renda$sufixo", brl(ultimo.renda),
                        anterior?.let { "Mês anterior: ${brl(it.renda)}" } ?: "",
                        modifier = Modifier.weight(1f),
                    )
                    Kpi(
                        "Consumo$sufixo", brl(ultimo.consumo),
                        "Sobra: ${brl(ultimo.renda - ultimo.consumo)}",
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
        item {
            val k = dados.kpiDivida()
            Kpi(k.rotulo, k.valor, k.detalhe, corValor = if (k.positivo) Bom else Ruim)
        }
        if (meses.isNotEmpty()) {
            item {
                Cartao {
                    TituloCartao("Renda × consumo por mês", "Consumo = despesas − estornos. Fatura, transferências e aplicações ficam fora.")
                    GraficoRendaConsumo(meses.takeLast(6)) { dados.mesParcial(it) }
                    Text(
                        "Linha verde/vermelha = sobra do mês." +
                            (if (ultimo != null && dados.mesParcial(ultimo.mes)) " * mês em andamento." else ""),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        item {
            Cartao {
                TituloCartao("Saldos", dados.conferencia.takeIf { it.isNotBlank() }?.let { "Conferido: $it" })
                dados.saldos.forEachIndexed { i, s ->
                    if (i > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Row(Modifier.fillMaxWidth()) {
                        Column(Modifier.weight(1f)) {
                            Text(s.conta, style = MaterialTheme.typography.bodyMedium)
                            if (s.obs.isNotBlank()) {
                                Text(s.obs, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Text(
                            s.texto,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (s.saldo == 0.0) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
                if (dados.receber.isNotEmpty()) {
                    Text(
                        "A receber: " + dados.receber.joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        val pendentes = dados.tarefas.filterNot { it.feita }
        if (pendentes.isNotEmpty()) {
            item {
                Cartao {
                    TituloCartao("Próximas tarefas", dados.resumoTarefas())
                    pendentes.forEach { Text("○  " + it.texto, style = MaterialTheme.typography.bodyMedium) }
                }
            }
        }
    }
}
