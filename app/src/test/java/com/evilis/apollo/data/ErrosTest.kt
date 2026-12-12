package com.evilis.apollo.data

import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import org.junit.Assert.assertEquals
import org.junit.Test

class ErrosTest {
    @Test
    fun semInternetViraMensagemEmPortugues() {
        val e = UnknownHostException("Unable to resolve host \"api.github.com\": No address associated with hostname")
        assertEquals("Sem internet.", mensagemDeErro(e))
        assertEquals("Sem internet.", mensagemDeErro(ConnectException("Connection refused")))
    }

    @Test
    fun timeoutTemMensagemPropria() {
        assertEquals("O GitHub demorou para responder.", mensagemDeErro(SocketTimeoutException("timeout")))
    }

    @Test
    fun erroDoGithubMantemOTextoDoApp() {
        assertEquals("Token inválido ou expirado.", mensagemDeErro(IllegalStateException("Token inválido ou expirado.")))
    }

    @Test
    fun semMensagemUsaOPadrao() {
        assertEquals("Não foi possível atualizar.", mensagemDeErro(RuntimeException()))
    }
}
