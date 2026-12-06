package tech.auricvex.vexlock.core.model

/**
 * Generator settings (spec §4.7): passwords are 12–128 chars,
 * default 20, symbols on; passphrases are 3–8 words, default 4.
 */
data class GeneratorSettings(
    val length: Int = DEFAULT_PASSWORD_LENGTH,
    val symbols: Boolean = true,
    val passphraseWords: Int = DEFAULT_PASSPHRASE_WORDS,
) {
    init {
        require(length in MIN_PASSWORD_LENGTH..MAX_PASSWORD_LENGTH) {
            "Password length must be $MIN_PASSWORD_LENGTH..$MAX_PASSWORD_LENGTH, got $length"
        }
        require(passphraseWords in MIN_PASSPHRASE_WORDS..MAX_PASSPHRASE_WORDS) {
            "Passphrase words must be $MIN_PASSPHRASE_WORDS..$MAX_PASSPHRASE_WORDS, got $passphraseWords"
        }
    }

    companion object {
        const val MIN_PASSWORD_LENGTH: Int = 12
        const val MAX_PASSWORD_LENGTH: Int = 128
        const val DEFAULT_PASSWORD_LENGTH: Int = 20
        const val MIN_PASSPHRASE_WORDS: Int = 3
        const val MAX_PASSPHRASE_WORDS: Int = 8
        const val DEFAULT_PASSPHRASE_WORDS: Int = 4
    }
}
