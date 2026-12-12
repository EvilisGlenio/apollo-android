package com.evilis.apollo.data

import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLException

/** Texto curto, em português, para mostrar ao usuário quando a atualização falha. */
fun mensagemDeErro(e: Throwable): String = when (e) {
    is UnknownHostException, is ConnectException -> "Sem internet."
    is SocketTimeoutException -> "O GitHub demorou para responder."
    is SSLException -> "Não foi possível abrir uma conexão segura com o GitHub."
    else -> e.message?.takeIf { it.isNotBlank() } ?: "Não foi possível atualizar."
}
