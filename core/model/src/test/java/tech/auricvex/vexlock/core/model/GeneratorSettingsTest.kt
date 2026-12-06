package tech.auricvex.vexlock.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class GeneratorSettingsTest {
    @Test
    fun defaults_matchSpec() {
        val settings = GeneratorSettings()
        assertEquals(20, settings.length)
        assertTrue(settings.symbols)
        assertEquals(4, settings.passphraseWords)
    }

    @Test
    fun passwordLength_boundsAreEnforced() {
        assertEquals(12, GeneratorSettings(length = 12).length)
        assertEquals(128, GeneratorSettings(length = 128).length)
        assertThrows(IllegalArgumentException::class.java) {
            GeneratorSettings(length = 11)
        }
        assertThrows(IllegalArgumentException::class.java) {
            GeneratorSettings(length = 129)
        }
    }

    @Test
    fun passphraseWord_boundsAreEnforced() {
        assertEquals(3, GeneratorSettings(passphraseWords = 3).passphraseWords)
        assertEquals(8, GeneratorSettings(passphraseWords = 8).passphraseWords)
        assertThrows(IllegalArgumentException::class.java) {
            GeneratorSettings(passphraseWords = 2)
        }
        assertThrows(IllegalArgumentException::class.java) {
            GeneratorSettings(passphraseWords = 9)
        }
    }
}
