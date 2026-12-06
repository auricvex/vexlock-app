package tech.auricvex.vexlock.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class RecoveryWordsTest {
    @Test
    fun twentyFourWords_areAccepted() {
        val words = RecoveryWords(List(24) { "word" })
        assertEquals(24, words.words.size)
        assertEquals("word word", words.words.take(2).joinToString(separator = " "))
    }

    @Test
    fun twentyThreeWords_areRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            RecoveryWords(List(23) { "word" })
        }
    }

    @Test
    fun twentyFiveWords_areRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            RecoveryWords(List(25) { "word" })
        }
    }

    @Test
    fun numbered_numbersWordsFromOne() {
        val words = RecoveryWords((1..24).map { "word$it" })
        val numbered = words.numbered()
        assertEquals(1 to "word1", numbered.first())
        assertEquals(24 to "word24", numbered.last())
    }

    @Test
    fun joined_joinsWithSingleSpaces() {
        val words = RecoveryWords(List(24) { "word" })
        assertEquals(List(24) { "word" }.joinToString(separator = " "), words.joined())
    }

    @Test
    fun wordCount_isTwentyFour() {
        assertEquals(24, RecoveryWords.WORD_COUNT)
    }
}
