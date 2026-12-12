package com.evilis.apollo.data

import java.io.EOFException
import java.io.IOException
import java.net.ConnectException
import java.net.NoRouteToHostException
import java.net.SocketException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLHandshakeException
import org.junit.Assert.assertEquals
import org.junit.Test

class ErrosTest {
    @Test
    fun semInternetViraMensagemEmPortugues() {
        val e = UnknownHostException("Unable to resolve host \"api.github.com\": No address associated with hostname")
        assertEquals("Sem internet.", mensagemDeErro(e))
        assertEquals("Sem internet.", mensagemDeErro(NoRouteToHostException("No route to host")))
    }

    @Test
    fun conexaoRecusada() {
        assertEquals("Não consegui conectar ao GitHub.", mensagemDeErro(ConnectException("Connection refused")))
    }

    @Test
    fun timeoutTemMensagemPropria() {
        assertEquals("O GitHub demorou para responder.", mensagemDeErro(SocketTimeoutException("timeout")))
    }

    @Test
    fun sslCobreSubclasses() {
        assertEquals(
            "Não foi possível abrir uma conexão segura com o GitHub.",
            mensagemDeErro(SSLHandshakeException("handshake")),
        )
    }

    @Test
    fun outrasFalhasDeRedeNaoMostramIngles() {
        val esperado = "A conexão com o GitHub falhou."
        assertEquals(esperado, mensagemDeErro(SocketException("Network is unreachable")))
        assertEquals(esperado, mensagemDeErro(EOFException("unexpected end of stream")))
        assertEquals(esperado, mensagemDeErro(IOException("Software caused connection abort")))
    }

    @Test
    fun erroDoAppMantemOTexto() {
        assertEquals("Token inválido ou expirado.", mensagemDeErro(IllegalStateException("Token inválido ou expirado.")))
    }

    @Test
    fun semMensagemUsaOPadrao() {
        assertEquals("Não foi possível atualizar.", mensagemDeErro(RuntimeException()))
    }
}
