package com.evilis.apollo.data

import java.io.IOException
import java.net.ConnectException
import java.net.NoRouteToHostException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLException

/**
 * Texto curto, em português, para mostrar ao usuário quando a atualização falha.
 * Erros de rede viram frases fixas; o resto (mensagens do próprio app, via error/require) passa direto.
 */
fun mensagemDeErro(e: Throwable): String = when (e) {
    is UnknownHostException, is NoRouteToHostException -> "Sem internet."
    is ConnectException -> "Não consegui conectar ao GitHub."
    is SocketTimeoutException -> "O GitHub demorou para responder."
    is SSLException -> "Não foi possível abrir uma conexão segura com o GitHub."
    is IOException -> "A conexão com o GitHub falhou."
    else -> e.message?.takeIf { it.isNotBlank() } ?: "Não foi possível atualizar."
}
