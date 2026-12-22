package com.evilis.apollo

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.evilis.apollo.data.ConfigGithub
import com.evilis.apollo.data.Dados
import com.evilis.apollo.data.dataBR
import com.evilis.apollo.ui.ApolloViewModel
import com.evilis.apollo.ui.FuturoScreen
import com.evilis.apollo.ui.LancamentosScreen
import com.evilis.apollo.ui.MetasScreen
import com.evilis.apollo.ui.OrcamentoScreen
import com.evilis.apollo.ui.PlanejadosScreen
import com.evilis.apollo.ui.PlanosScreen
import com.evilis.apollo.ui.VisaoScreen
import com.evilis.apollo.ui.theme.ApolloTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val sistemaEscuro = isSystemInDarkTheme()
            var modo by remember {
                mutableStateOf(
                    context.getSharedPreferences("aparencia", Context.MODE_PRIVATE)
                        .getString("tema", "sistema").orEmpty()
                )
            }
            val escuro = when (modo) {
                "escuro" -> true
                "claro" -> false
                else -> sistemaEscuro
            }
            SideEffect {
                WindowInsetsControllerCompat(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !escuro
                    isAppearanceLightNavigationBars = !escuro
                }
            }
            ApolloTheme(darkTheme = escuro) {
                TelaApollo(escuro = escuro, onAlternarTema = {
                    modo = if (escuro) "claro" else "escuro"
                    context.getSharedPreferences("aparencia", Context.MODE_PRIVATE)
                        .edit().putString("tema", modo).apply()
                })
            }
        }
    }
}

/** Abas principais ficam na barra de baixo; as outras, no item "Mais". */
private enum class Aba(val titulo: String, val simbolo: String, val principal: Boolean = true) {
    Visao("Visão geral", "◉"),
    Orcamento("Orçamento", "▤"),
    Metas("Metas", "◎"),
    Lancamentos("Lançamentos", "≡"),
    Planos("Planos", "↗", principal = false),
    Futuro("Futuro", "☼", principal = false),
    Planejados("Gastos planejados", "✎", principal = false),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelaApollo(escuro: Boolean, onAlternarTema: () -> Unit, vm: ApolloViewModel = viewModel()) {
    val estado by vm.estado.collectAsStateWithLifecycle()
    var aba by rememberSaveable { mutableStateOf(Aba.Visao) }
    var menuAberto by remember { mutableStateOf(false) }
    var maisAberto by remember { mutableStateOf(false) }
    // Guarda o estado de cada aba (filtros, rolagem) ao trocar de aba.
    val estadoAbas = rememberSaveableStateHolder()
    var mostrarConfiguracoes by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Row(
                Modifier.fillMaxWidth().statusBarsPadding().padding(start = 16.dp, end = 4.dp, top = 12.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        subtitulo(estado.dados),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(aba.titulo, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                }
                if (estado.carregando) CircularProgressIndicator(Modifier.padding(8.dp), strokeWidth = 2.dp)
                Box {
                    IconButton(onClick = { menuAberto = true }, modifier = Modifier.semantics { contentDescription = "Abrir menu" }) {
                        Text("☰", fontSize = 27.sp, color = MaterialTheme.colorScheme.primary)
                    }
                    DropdownMenu(expanded = menuAberto, onDismissRequest = { menuAberto = false }) {
                        DropdownMenuItem(
                            text = { Text("Atualizar") },
                            enabled = !estado.carregando,
                            onClick = { menuAberto = false; vm.atualizar() },
                        )
                        DropdownMenuItem(
                            text = { Text(if (escuro) "Ativar modo claro" else "Ativar modo escuro") },
                            onClick = { menuAberto = false; onAlternarTema() },
                        )
                        DropdownMenuItem(
                            text = { Text("Configurações do GitHub") },
                            onClick = { menuAberto = false; mostrarConfiguracoes = true },
                        )
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar {
                Aba.entries.filter { it.principal }.forEach { a ->
                    NavigationBarItem(
                        selected = aba == a,
                        onClick = { aba = a },
                        icon = { Text(a.simbolo, fontSize = 20.sp) },
                        label = { Text(a.titulo, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) },
                    )
                }
                NavigationBarItem(
                    selected = !aba.principal,
                    onClick = { maisAberto = true },
                    icon = {
                        Box {
                            Text("⋯", fontSize = 20.sp)
                            DropdownMenu(expanded = maisAberto, onDismissRequest = { maisAberto = false }) {
                                Aba.entries.filterNot { it.principal }.forEach { a ->
                                    DropdownMenuItem(
                                        text = { Text("${a.simbolo}  ${a.titulo}") },
                                        onClick = { aba = a; maisAberto = false },
                                    )
                                }
                            }
                        }
                    },
                    label = { Text("Mais", style = MaterialTheme.typography.labelSmall) },
                )
            }
        },
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = estado.carregando,
            onRefresh = { vm.atualizar() },
            modifier = Modifier.fillMaxSize().padding(padding),
        ) {
            val conteudo = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp)
            val dados = estado.dados
            Column(Modifier.fillMaxSize()) {
                val aviso = if (estado.exemplo) "Dados de exemplo: nomes e valores inventados." else null
                listOfNotNull(aviso, estado.mensagem).forEach {
                    Text(
                        it,
                        Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                when {
                    dados != null -> estadoAbas.SaveableStateProvider("${aba.name}-${estado.exemplo}") {
                        when (aba) {
                            Aba.Visao -> VisaoScreen(dados, conteudo)
                            Aba.Orcamento -> OrcamentoScreen(dados, conteudo)
                            Aba.Metas -> MetasScreen(dados, conteudo)
                            Aba.Lancamentos -> LancamentosScreen(dados, conteudo)
                            Aba.Planos -> PlanosScreen(dados, conteudo)
                            Aba.Futuro -> FuturoScreen(dados, conteudo)
                            Aba.Planejados -> PlanejadosScreen(dados, conteudo)
                        }
                    }
                    estado.config.token.isBlank() -> Conectar(onAbrir = { mostrarConfiguracoes = true }, onExemplo = { vm.abrirExemplo() })
                    estado.carregando -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Baixando os dados do Apollo...", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    else -> Box(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp)) {
                        Text("Sem dados ainda. Puxe para baixo para tentar de novo.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }

    if (mostrarConfiguracoes) {
        DialogoConfiguracoes(
            config = estado.config,
            onFechar = { mostrarConfiguracoes = false },
            onSalvar = { nova ->
                mostrarConfiguracoes = false
                vm.salvarConfig(nova)
            },
        )
    }
}

private fun subtitulo(dados: Dados?): String = when {
    dados == null -> "Apollo · finanças da família"
    dados.ultimo_lancamento.isBlank() -> "Gerado em ${dados.gerado}"
    else -> "Lançamentos até ${dataBR(dados.ultimo_lancamento)} · gerado ${dados.gerado}"
}

@Composable
private fun Conectar(onAbrir: () -> Unit, onExemplo: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.primaryContainer) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Conecte o Apollo", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("Adicione um token de leitura do GitHub com acesso ao repositório do Apollo.")
                TextButton(onClick = onAbrir) { Text("Abrir configurações") }
                Text("Quer só conhecer o app? Veja as telas com dados inventados, sem token.")
                TextButton(onClick = onExemplo) { Text("Ver com dados de exemplo") }
            }
        }
    }
}

@Composable
private fun DialogoConfiguracoes(config: ConfigGithub, onFechar: () -> Unit, onSalvar: (ConfigGithub) -> Unit) {
    var repositorio by remember { mutableStateOf(config.repositorio) }
    var branch by remember { mutableStateOf(config.branch) }
    var token by remember { mutableStateOf(config.token) }
    AlertDialog(
        onDismissRequest = onFechar,
        title = { Text("Fonte dos dados") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "O app só lê o dados.json do vault. Use um token fine-grained com Contents: Read-only.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(repositorio, { repositorio = it }, label = { Text("Dono/repositório") }, singleLine = true)
                OutlinedTextField(branch, { branch = it }, label = { Text("Branch") }, singleLine = true)
                OutlinedTextField(
                    token, { token = it }, label = { Text("Token de leitura") },
                    visualTransformation = PasswordVisualTransformation(), singleLine = true,
                )
            }
        },
        confirmButton = { TextButton(onClick = { onSalvar(ConfigGithub(repositorio.trim(), branch.trim(), token.trim())) }) { Text("Salvar e atualizar") } },
        dismissButton = { TextButton(onClick = onFechar) { Text("Cancelar") } },
    )
}
