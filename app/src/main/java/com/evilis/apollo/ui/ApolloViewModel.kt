package com.evilis.apollo.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.evilis.apollo.data.ApolloRepository
import com.evilis.apollo.data.ConfigGithub
import com.evilis.apollo.data.Dados
import com.evilis.apollo.data.carregarConfigGithub
import com.evilis.apollo.data.mensagemDeErro
import com.evilis.apollo.data.salvarConfigGithub
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EstadoApollo(
    val config: ConfigGithub,
    val dados: Dados? = null,
    val carregando: Boolean = false,
    val mensagem: String? = null,
    /** Mostrando os dados inventados do APK, não os do vault. */
    val exemplo: Boolean = false,
)

class ApolloViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = ApolloRepository(app)
    private val _estado = MutableStateFlow(EstadoApollo(config = carregarConfigGithub(app)))
    val estado: StateFlow<EstadoApollo> = _estado.asStateFlow()

    init {
        viewModelScope.launch {
            val cache = repo.carregarCache()
            _estado.update { it.copy(dados = cache) }
            if (_estado.value.config.token.isNotBlank()) atualizar()
        }
    }

    fun abrirExemplo() {
        if (_estado.value.carregando) return
        viewModelScope.launch {
            _estado.update { it.copy(carregando = true, mensagem = null) }
            try {
                val dados = repo.carregarExemplo()
                delay(300) // o "puxar para atualizar" só recolhe se a tela chegar a ver carregando = true
                _estado.update { it.copy(dados = dados, exemplo = true) }
            } finally {
                _estado.update { it.copy(carregando = false) }
            }
        }
    }

    fun atualizar() {
        if (_estado.value.carregando) return
        if (_estado.value.exemplo) return abrirExemplo()
        viewModelScope.launch {
            _estado.update { it.copy(carregando = true, mensagem = null) }
            try {
                val atual = _estado.value
                val novos = repo.atualizar(atual.config, temCache = atual.dados != null)
                _estado.update {
                    it.copy(
                        dados = novos ?: it.dados,
                        mensagem = if (novos == null) "Nada mudou desde a última atualização." else null,
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val offline = if (_estado.value.dados != null) " Mostrando a última cópia salva." else ""
                _estado.update { it.copy(mensagem = mensagemDeErro(e) + offline) }
            } finally {
                _estado.update { it.copy(carregando = false) }
            }
        }
    }

    fun salvarConfig(nova: ConfigGithub) {
        try {
            val anterior = _estado.value.config
            salvarConfigGithub(getApplication(), nova)
            if (_estado.value.exemplo) _estado.update { it.copy(dados = null, exemplo = false) }
            if (anterior.repositorio != nova.repositorio || anterior.branch != nova.branch) {
                repo.limparCache()
                _estado.update { it.copy(dados = null) }
            }
            _estado.update { it.copy(config = nova) }
            atualizar()
        } catch (e: Exception) {
            _estado.update { it.copy(mensagem = e.message ?: "Não foi possível salvar a configuração.") }
        }
    }

    fun limparMensagem() = _estado.update { it.copy(mensagem = null) }
}
