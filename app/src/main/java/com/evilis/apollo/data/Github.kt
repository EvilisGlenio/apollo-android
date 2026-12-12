package com.evilis.apollo.data

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

// Mesmo esquema do TodoList: repositório e branch em SharedPreferences,
// token criptografado com o Android Keystore em noBackupFilesDir.

data class ConfigGithub(val repositorio: String, val branch: String, val token: String)

private const val PREFS = "github_apollo"
private const val ALIAS = "apollo_github_token"
private const val ARQUIVO_TOKEN = "github_token"
const val REPOSITORIO_PADRAO = "EvilisGlenio/apollo-finance-assistant"
const val CAMINHO_DADOS = "dados.json"

fun carregarConfigGithub(context: Context): ConfigGithub {
    val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    return ConfigGithub(
        prefs.getString("repositorio", REPOSITORIO_PADRAO).orEmpty(),
        prefs.getString("branch", "main").orEmpty(),
        carregarToken(context),
    )
}

fun salvarConfigGithub(context: Context, config: ConfigGithub) {
    context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
        .putString("repositorio", config.repositorio.trim())
        .putString("branch", config.branch.trim())
        .apply()
    val arquivo = File(context.noBackupFilesDir, ARQUIVO_TOKEN)
    if (config.token.isBlank()) {
        arquivo.delete()
        return
    }
    val cipher = Cipher.getInstance("AES/GCM/NoPadding")
    cipher.init(Cipher.ENCRYPT_MODE, chaveToken())
    val cifrado = cipher.doFinal(config.token.trim().toByteArray(Charsets.UTF_8))
    arquivo.writeBytes(cipher.iv + cifrado)
}

private fun carregarToken(context: Context): String {
    val arquivo = File(context.noBackupFilesDir, ARQUIVO_TOKEN)
    if (!arquivo.exists()) return ""
    return try {
        val bytes = arquivo.readBytes()
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, chaveToken(), GCMParameterSpec(128, bytes.copyOfRange(0, 12)))
        String(cipher.doFinal(bytes.copyOfRange(12, bytes.size)), Charsets.UTF_8)
    } catch (_: Exception) {
        ""
    }
}

private fun chaveToken(): SecretKey {
    val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
    (store.getKey(ALIAS, null) as? SecretKey)?.let { return it }
    return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore").apply {
        init(
            KeyGenParameterSpec.Builder(
                ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
            ).setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .build()
        )
    }.generateKey()
}

sealed interface Download {
    data class Novo(val conteudo: String, val etag: String?) : Download
    data object NaoMudou : Download
}

class ArquivoNaoEncontradoException : Exception(
    "Não achei o dados.json no repositório. No PC, rode o dashboard.py (versão nova) e o salvar.py."
)

/**
 * Baixa um arquivo do repositório pela API de conteúdo do GitHub, só leitura.
 * Com o ETag da última resposta, o GitHub devolve 304 quando nada mudou.
 */
suspend fun baixarArquivo(config: ConfigGithub, caminho: String, etag: String?): Download = withContext(Dispatchers.IO) {
    val partes = config.repositorio.trim().split('/')
    require(partes.size == 2 && partes.all { it.matches(Regex("[A-Za-z0-9_.-]+")) }) {
        "Informe o repositório como dono/repositório."
    }
    require(config.token.isNotBlank()) { "Informe o token de leitura do GitHub." }
    val caminhoUrl = caminho.split('/').joinToString("/") { codificar(it) }
    val referencia = config.branch.trim().takeIf { it.isNotEmpty() }?.let { "?ref=${codificar(it)}" }.orEmpty()
    val url = URL("https://api.github.com/repos/${partes[0]}/${partes[1]}/contents/$caminhoUrl$referencia")
    val conexao = (url.openConnection() as HttpURLConnection).apply {
        requestMethod = "GET"
        setRequestProperty("Accept", "application/vnd.github.raw+json")
        setRequestProperty("Authorization", "Bearer ${config.token.trim()}")
        setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
        if (!etag.isNullOrBlank()) setRequestProperty("If-None-Match", etag)
        connectTimeout = 15000
        readTimeout = 30000
    }
    try {
        when (conexao.responseCode) {
            200 -> Download.Novo(
                conexao.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() },
                conexao.getHeaderField("ETag"),
            )
            304 -> Download.NaoMudou
            401 -> error("Token inválido ou expirado.")
            403 -> error("Acesso negado. Confira as permissões do token.")
            404 -> throw ArquivoNaoEncontradoException()
            else -> error("GitHub respondeu com HTTP ${conexao.responseCode}.")
        }
    } finally {
        conexao.disconnect()
    }
}

private fun codificar(valor: String): String = URLEncoder.encode(valor, "UTF-8").replace("+", "%20")
