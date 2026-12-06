package tech.auricvex.vexlock.feature.generator

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import tech.auricvex.vexlock.core.model.GeneratorSettings
import java.security.SecureRandom
import javax.inject.Inject
import kotlin.random.asKotlinRandom

/** How the generator builds output (screen 30, spec §4.7). */
enum class GeneratorMode {
    PASSWORD,
    PASSPHRASE,
}

/**
 * The Stitch 30 passphrase example, shown as the static "Passphrase
 * preview" and as the generated passphrase the first time the
 * passphrase tab is opened with the default 4 words — the design's
 * seed-0 behaviour, ported literally (its word list is
 * river / stone / cloud / amber / forest / meadow / breeze / summit /
 * canyon / lantern). Regenerating draws a fresh random passphrase.
 */
internal const val DESIGN_PASSPHRASE_PREVIEW: String = "river-stone-cloud-92"

/** Passphrase for [wordCount]: the design preview at 4 words, random otherwise. */
internal fun passphraseFor(
    wordCount: Int,
    random: SecureRandom = SecureRandom(),
): String =
    if (wordCount == GeneratorSettings.DEFAULT_PASSPHRASE_WORDS) {
        DESIGN_PASSPHRASE_PREVIEW
    } else {
        generatePassphrase(wordCount, random)
    }

/**
 * Small built-in word list for fake passphrases. Phase 2 only: the
 * real generator (Phase 4) takes its words from vexlock-core (BIP39
 * list) and its randomness from the core RNG. This list is
 * intentionally short (50 words) and English-only; 4 words from it
 * is only ~22 bits of entropy, so it must not ship past Phase 2.
 * It is demo data, not a security boundary.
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
        "stone",
        "cloud",
    )

/** Fake UI state for the Password Generator (screen 30). */
data class GeneratorUiState(
    val mode: GeneratorMode = GeneratorMode.PASSWORD,
    val settings: GeneratorSettings = GeneratorSettings(),
    val generated: String = "",
    val copied: Boolean = false,
    val used: Boolean = false,
)

/**
 * ViewModel for screen 30, Password Generator. Phase 2: FAKE
 * generation only — the password / passphrase is generated locally
 * with [SecureRandom] from a small built-in word list. No calls into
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
                it.copy(
                    mode = mode,
                    copied = false,
                    generated =
                        if (mode == GeneratorMode.PASSPHRASE) {
                            passphraseFor(it.settings.passphraseWords)
                        } else {
                            generate(it.settings, mode)
                        },
                )
            }
        }

        /** The preview card's "Use": switch to passphrase mode with the design preview. */
        fun onUsePassphrasePreview() {
            onModeChange(GeneratorMode.PASSPHRASE)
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
                    generated =
                        if (it.mode == GeneratorMode.PASSPHRASE) {
                            passphraseFor(clamped)
                        } else {
                            generate(it.settings.copy(passphraseWords = clamped), it.mode)
                        },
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

        /**
         * Fake use: marks the output used; the screen shows the
         * "Password copied" confirmation and dismisses the sheet.
         * Phase 4 hands the generated value back to the calling form.
         */
        fun onUsePassword() {
            _uiState.update { it.copy(used = true, copied = true) }
        }
    }

/** Fake generation for the current mode; see [GeneratorViewModel]. */
internal fun generate(
    settings: GeneratorSettings,
    mode: GeneratorMode,
    random: SecureRandom = SecureRandom(),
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
    random: SecureRandom = SecureRandom(),
): String {
    // Kotlin's CharSequence.random / shuffle take kotlin.random.Random;
    // SecureRandom is a java.util.Random, bridged via asKotlinRandom.
    val rng = random.asKotlinRandom()
    val lower = "abcdefghijklmnopqrstuvwxyz"
    val upper = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
    val digits = "0123456789"
    val symbols = "!@#$%^&*()-_=+[]{};:,.?"
    val required =
        mutableListOf(
            lower.random(rng),
            upper.random(rng),
            digits.random(rng),
        )
    if (settings.symbols) {
        required.add(symbols.random(rng))
    }
    val pool = lower + upper + digits + if (settings.symbols) symbols else ""
    val chars = required.toMutableList()
    repeat(settings.length - required.size) {
        chars.add(pool.random(rng))
    }
    chars.shuffle(rng)
    return chars.joinToString("")
}

/** Fake passphrase: [wordCount] words from [FAKE_PASSPHRASE_WORDS], hyphen-joined. */
internal fun generatePassphrase(
    wordCount: Int,
    random: SecureRandom = SecureRandom(),
): String {
    val rng = random.asKotlinRandom()
    return List(wordCount) { FAKE_PASSPHRASE_WORDS.random(rng) }.joinToString("-")
}
