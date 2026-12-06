package tech.auricvex.vexlock.feature.generator

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import tech.auricvex.vexlock.core.model.GeneratorSettings
import javax.inject.Inject
import kotlin.random.Random

/** How the generator builds output (screen 30, spec §4.7). */
enum class GeneratorMode {
    PASSWORD,
    PASSPHRASE,
}

/**
 * Small built-in word list for fake passphrases. Phase 2 only: the
 * real generator (Phase 4) takes its words from vexlock-core. This
 * list is intentionally short and English-only; it is demo data, not
 * a security boundary.
 */
internal val FAKE_PASSPHRASE_WORDS: List<String> =
    listOf(
        "apple",
        "river",
        "candle",
        "meadow",
        "falcon",
        "harbor",
        "lantern",
        "maple",
        "orchard",
        "pebble",
        "quilt",
        "rocket",
        "saddle",
        "temple",
        "umbrella",
        "velvet",
        "willow",
        "yellow",
        "zephyr",
        "anchor",
        "breeze",
        "copper",
        "desert",
        "ember",
        "forest",
        "glacier",
        "horizon",
        "island",
        "jungle",
        "keeper",
        "lagoon",
        "marble",
        "nugget",
        "ocean",
        "prairie",
        "quartz",
        "raven",
        "summit",
        "tunnel",
        "valley",
        "walnut",
        "yarrow",
        "zenith",
        "boulder",
        "cinder",
        "dune",
        "elm",
        "fern",
    )

/** Fake UI state for the Password Generator (screen 30). */
data class GeneratorUiState(
    val mode: GeneratorMode = GeneratorMode.PASSWORD,
    val settings: GeneratorSettings = GeneratorSettings(),
    val generated: String = "",
    val copied: Boolean = false,
)

/**
 * ViewModel for screen 30, Password Generator. Phase 2: FAKE
 * generation only — the password / passphrase is generated locally
 * with [Random] from a small built-in word list. No calls into
 * vexlock-core; real generation lands in Phase 4.
 *
 * Passwords are 12–128 chars (default 20) with a symbols toggle and
 * at least one character from every enabled class; passphrases are
 * 3–8 words (default 4), hyphen-joined (spec §4.7).
 */
@HiltViewModel
class GeneratorViewModel
    @Inject
    constructor() : ViewModel() {
        private val _uiState =
            MutableStateFlow(
                GeneratorUiState(
                    generated = generate(GeneratorSettings(), GeneratorMode.PASSWORD),
                ),
            )
        val uiState: StateFlow<GeneratorUiState> = _uiState.asStateFlow()

        fun onModeChange(mode: GeneratorMode) {
            _uiState.update {
                it.copy(mode = mode, copied = false, generated = generate(it.settings, mode))
            }
        }

        fun onLengthChange(length: Int) {
            val clamped =
                length.coerceIn(
                    GeneratorSettings.MIN_PASSWORD_LENGTH,
                    GeneratorSettings.MAX_PASSWORD_LENGTH,
                )
            _uiState.update {
                it.copy(
                    settings = it.settings.copy(length = clamped),
                    copied = false,
                    generated = generate(it.settings.copy(length = clamped), it.mode),
                )
            }
        }

        fun onSymbolsChange(symbols: Boolean) {
            _uiState.update {
                it.copy(
                    settings = it.settings.copy(symbols = symbols),
                    copied = false,
                    generated = generate(it.settings.copy(symbols = symbols), it.mode),
                )
            }
        }

        fun onPassphraseWordsChange(words: Int) {
            val clamped =
                words.coerceIn(
                    GeneratorSettings.MIN_PASSPHRASE_WORDS,
                    GeneratorSettings.MAX_PASSPHRASE_WORDS,
                )
            _uiState.update {
                it.copy(
                    settings = it.settings.copy(passphraseWords = clamped),
                    copied = false,
                    generated = generate(it.settings.copy(passphraseWords = clamped), it.mode),
                )
            }
        }

        fun onRegenerate() {
            _uiState.update {
                it.copy(generated = generate(it.settings, it.mode), copied = false)
            }
        }

        /**
         * Fake copy: marks the output copied. Phase 4 wires the real
         * clipboard (cleared after 30 s, spec §6.3).
         */
        fun onCopy() {
            _uiState.update { it.copy(copied = true) }
        }
    }

/** Fake generation for the current mode; see [GeneratorViewModel]. */
internal fun generate(
    settings: GeneratorSettings,
    mode: GeneratorMode,
    random: Random = Random.Default,
): String =
    when (mode) {
        GeneratorMode.PASSWORD -> generatePassword(settings, random)
        GeneratorMode.PASSPHRASE -> generatePassphrase(settings.passphraseWords, random)
    }

/**
 * Fake password: at least one character from every enabled class
 * (lowercase, uppercase, digits, symbols when on), the rest drawn
 * from the combined pool, then shuffled.
 */
internal fun generatePassword(
    settings: GeneratorSettings,
    random: Random = Random.Default,
): String {
    val lower = "abcdefghijklmnopqrstuvwxyz"
    val upper = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
    val digits = "0123456789"
    val symbols = "!@#$%^&*()-_=+[]{};:,.?"
    val required =
        mutableListOf(
            lower.random(random),
            upper.random(random),
            digits.random(random),
        )
    if (settings.symbols) {
        required.add(symbols.random(random))
    }
    val pool = lower + upper + digits + if (settings.symbols) symbols else ""
    val chars = required.toMutableList()
    repeat(settings.length - required.size) {
        chars.add(pool.random(random))
    }
    chars.shuffle(random)
    return chars.joinToString("")
}

/** Fake passphrase: [wordCount] words from [FAKE_PASSPHRASE_WORDS], hyphen-joined. */
internal fun generatePassphrase(
    wordCount: Int,
    random: Random = Random.Default,
): String = List(wordCount) { FAKE_PASSPHRASE_WORDS.random(random) }.joinToString("-")
