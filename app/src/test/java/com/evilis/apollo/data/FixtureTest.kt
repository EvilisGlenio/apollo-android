package com.evilis.apollo.data

import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

/** O teste de UI usa uma cópia do fixture em androidTest/assets; as duas têm de ser iguais. */
class FixtureTest {
    @Test fun fixture_da_ui_igual_ao_dos_testes_de_unidade() {
        val unidade = File("src/test/resources/dados-exemplo.json").readText()
        val ui = File("src/androidTest/assets/dados-exemplo.json").readText()
        assertEquals(unidade, ui)
    }
}
