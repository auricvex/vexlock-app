package tech.auricvex.vexlock.feature.generator

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import tech.auricvex.vexlock.core.model.GeneratorSettings
import java.security.SecureRandom

class GeneratorViewModelTest {
    @Test
    fun initialState_defaultPasswordLength20WithSymbols() {
        val viewModel = GeneratorViewModel()
        val state = viewModel.uiState.value

        assertEquals(GeneratorMode.PASSWORD, state.mode)
        assertEquals(GeneratorSettings.DEFAULT_PASSWORD_LENGTH, state.settings.length)
        assertTrue(state.settings.symbols)
        assertEquals(GeneratorSettings.DEFAULT_PASSPHRASE_WORDS, state.settings.passphraseWords)
        assertEquals(GeneratorSettings.DEFAULT_PASSWORD_LENGTH, state.generated.length)
        assertPasswordHasAllClasses(state.generated, symbols = true)
        assertFalse(state.copied)
    }

    @Test
    fun generatePassword_seeded_hasOneCharPerClass() {
        val password = generatePassword(GeneratorSettings(), SecureRandom(byteArrayOf(0)))

        assertEquals(GeneratorSettings.DEFAULT_PASSWORD_LENGTH, password.length)
        assertPasswordHasAllClasses(password, symbols = true)
    }

    @Test
    fun onSymbolsChange_off_generatedHasNoSymbols() {
        val viewModel = GeneratorViewModel()

        viewModel.onSymbolsChange(false)
        val state = viewModel.uiState.value

        assertFalse(state.settings.symbols)
        assertPasswordHasAllClasses(state.generated, symbols = false)
        assertFalse(state.generated.any { it in "!@#$%^&*()-_=+[]{};:,.?" })
    }

    @Test
    fun onLengthChange_updatesLengthAndRegenerates() {
        val viewModel = GeneratorViewModel()

        viewModel.onLengthChange(128)
        val state = viewModel.uiState.value

        assertEquals(128, state.settings.length)
        assertEquals(128, state.generated.length)
        assertPasswordHasAllClasses(state.generated, symbols = true)
    }

    @Test
    fun onLengthChange_clampsToSpecRange() {
        val viewModel = GeneratorViewModel()

        viewModel.onLengthChange(1)
        assertEquals(GeneratorSettings.MIN_PASSWORD_LENGTH, viewModel.uiState.value.settings.length)

        viewModel.onLengthChange(999)
        assertEquals(GeneratorSettings.MAX_PASSWORD_LENGTH, viewModel.uiState.value.settings.length)
    }

    @Test
    fun onModeChange_passphrase_showsDesignPreview() {
        val viewModel = GeneratorViewModel()

        viewModel.onModeChange(GeneratorMode.PASSPHRASE)
        val state = viewModel.uiState.value

        assertEquals(GeneratorMode.PASSPHRASE, state.mode)
        assertEquals(DESIGN_PASSPHRASE_PREVIEW, state.generated)
    }

    @Test
    fun onUsePassphrasePreview_switchesToPassphraseWithPreview() {
        val viewModel = GeneratorViewModel()

        viewModel.onUsePassphrasePreview()
        val state = viewModel.uiState.value

        assertEquals(GeneratorMode.PASSPHRASE, state.mode)
        assertEquals(DESIGN_PASSPHRASE_PREVIEW, state.generated)
    }

    @Test
    fun onRegenerate_passphrase_drawsRandomInsteadOfPreview() {
        val viewModel = GeneratorViewModel()

        viewModel.onModeChange(GeneratorMode.PASSPHRASE)
        assertEquals(DESIGN_PASSPHRASE_PREVIEW, viewModel.uiState.value.generated)

        viewModel.onRegenerate()
        val state = viewModel.uiState.value
        val words = state.generated.split("-")
        assertEquals(GeneratorSettings.DEFAULT_PASSPHRASE_WORDS, words.size)
        assertTrue(words.all { it in FAKE_PASSPHRASE_WORDS })
    }

    @Test
    fun onUsePassword_marksUsedAndCopied() {
        val viewModel = GeneratorViewModel()

        assertFalse(viewModel.uiState.value.used)
        viewModel.onUsePassword()

        assertTrue(viewModel.uiState.value.used)
        assertTrue(viewModel.uiState.value.copied)
    }

    @Test
    fun onPassphraseWordsChange_updatesWordCount() {
        val viewModel = GeneratorViewModel()

        viewModel.onModeChange(GeneratorMode.PASSPHRASE)
        viewModel.onPassphraseWordsChange(8)

        val words =
            viewModel.uiState.value.generated
                .split("-")
        assertEquals(8, words.size)
        assertTrue(words.all { it in FAKE_PASSPHRASE_WORDS })
    }

    @Test
    fun onPassphraseWordsChange_clampsToSpecRange() {
        val viewModel = GeneratorViewModel()

        viewModel.onModeChange(GeneratorMode.PASSPHRASE)
        viewModel.onPassphraseWordsChange(1)
        assertEquals(
            GeneratorSettings.MIN_PASSPHRASE_WORDS,
            viewModel.uiState.value.settings.passphraseWords,
        )

        viewModel.onPassphraseWordsChange(99)
        assertEquals(
            GeneratorSettings.MAX_PASSPHRASE_WORDS,
            viewModel.uiState.value.settings.passphraseWords,
        )
    }

    @Test
    fun onRegenerate_producesNewOutput() {
        val viewModel = GeneratorViewModel()
        val first = viewModel.uiState.value.generated

        var changed = false
        repeat(10) {
            viewModel.onRegenerate()
            if (viewModel.uiState.value.generated != first) {
                changed = true
                return@repeat
            }
        }

        assertTrue(changed)
    }

    @Test
    fun onCopy_marksCopied() {
        val viewModel = GeneratorViewModel()

        assertFalse(viewModel.uiState.value.copied)
        viewModel.onCopy()

        assertTrue(viewModel.uiState.value.copied)
    }

    @Test
    fun onRegenerate_clearsCopied() {
        val viewModel = GeneratorViewModel()

        viewModel.onCopy()
        viewModel.onRegenerate()

        assertFalse(viewModel.uiState.value.copied)
    }

    @Test
    fun generatePassphrase_seeded_wordsFromList() {
        val passphrase = generatePassphrase(4, SecureRandom(byteArrayOf(1)))
        val words = passphrase.split("-")

        assertEquals(4, words.size)
        assertTrue(words.all { it in FAKE_PASSPHRASE_WORDS })
    }

    private fun assertPasswordHasAllClasses(
        password: String,
        symbols: Boolean,
    ) {
        assertTrue(password.any { it.isLowerCase() })
        assertTrue(password.any { it.isUpperCase() })
        assertTrue(password.any { it.isDigit() })
        if (symbols) {
            assertTrue(password.any { it in "!@#$%^&*()-_=+[]{};:,.?" })
        }
    }
}
