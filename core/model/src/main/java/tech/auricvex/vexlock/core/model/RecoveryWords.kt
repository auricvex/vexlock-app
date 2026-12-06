package tech.auricvex.vexlock.core.model

/**
 * A 24-word BIP39 recovery code (spec §4.8). The word list is
 * validated to exactly [WORD_COUNT] words; a shorter or longer list
 * is a programming error, never a partial code.
 */
data class RecoveryWords(
    val words: List<String>,
) {
    init {
        require(words.size == WORD_COUNT) {
            "Recovery code must have exactly $WORD_COUNT words, got ${words.size}"
        }
    }

    /** Words numbered 01–24, as shown on the recovery screens. */
    fun numbered(): List<Pair<Int, String>> = words.mapIndexed { index, word -> index + 1 to word }

    /** Space-joined words, for copy/paste and comparison only. */
    fun joined(): String = words.joinToString(separator = " ")

    companion object {
        const val WORD_COUNT: Int = 24
    }
}
