package tech.auricvex.vexlock.feature.vault.passkey

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SavePasskeyViewModelTest {
    private val viewModel = SavePasskeyViewModel()

    @Test
    fun initialState_showsTheGithubPrompt() {
        val state = viewModel.uiState.value
        assertEquals("GitHub", state.title)
        assertEquals("github.com", state.rpId)
        assertEquals("auricvex", state.username)
        assertFalse(state.saved)
        assertFalse(state.cancelled)
    }

    @Test
    fun save_marksSaved() {
        viewModel.onSave()
        assertTrue(viewModel.uiState.value.saved)
    }

    @Test
    fun cancel_marksCancelled() {
        viewModel.onCancel()
        assertTrue(viewModel.uiState.value.cancelled)
    }
}
