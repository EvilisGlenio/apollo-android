package com.evilis.apollo.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Guarda a última cópia do dados.json no aparelho (fora do backup) para o app
 * abrir sem internet, e só baixa de novo quando o arquivo mudou no GitHub.
 */
class ApolloRepository(private val context: Context) {
    private val pasta = context.noBackupFilesDir
    private val cache = File(pasta, "dados.json")
    private val arquivoEtag = File(pasta, "dados.etag")

    suspend fun carregarCache(): Dados? = withContext(Dispatchers.IO) {
        if (!cache.exists()) return@withContext null
        try {
            Dados.ler(cache.readText(Charsets.UTF_8))
        } catch (_: Exception) {
            null
        }
    }

    /** Dados inventados que vêm no APK, para ver o app sem token. Não passam pelo cache. */
    suspend fun carregarExemplo(): Dados = withContext(Dispatchers.IO) {
        Dados.ler(context.assets.open("dados-demo.json").bufferedReader(Charsets.UTF_8).use { it.readText() })
    }

    /** Retorna os dados novos, ou null quando nada mudou desde a última vez. */
    suspend fun atualizar(config: ConfigGithub, temCache: Boolean): Dados? {
        val etag = if (temCache && arquivoEtag.exists()) arquivoEtag.readText().trim() else null
        return when (val r = baixarArquivo(config, CAMINHO_DADOS, etag)) {
            Download.NaoMudou -> null
            is Download.Novo -> {
                val dados = try {
                    Dados.ler(r.conteudo)
                } catch (e: Exception) {
                    error("O dados.json veio num formato que o app não entende.")
                }
                withContext(Dispatchers.IO) {
                    cache.writeText(r.conteudo, Charsets.UTF_8)
                    if (r.etag != null) arquivoEtag.writeText(r.etag) else arquivoEtag.delete()
                }
                dados
            }
        }
    }

    fun limparCache() {
        cache.delete()
        arquivoEtag.delete()
    }
}
