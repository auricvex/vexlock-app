package tech.auricvex.vexlock.feature.vault.password

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import tech.auricvex.vexlock.feature.vault.VaultFakeData

class SavePasswordViewModelTest {
    private val viewModel = SavePasswordViewModel()

    @Test
    fun initialState_showsTheGithubPrompt() {
        val state = viewModel.uiState.value
        assertEquals("GitHub", state.title)
        assertEquals("github.com", state.website)
        assertEquals("auricvex", state.username)
        assertEquals(VaultFakeData.FAKE_GENERATED_PASSWORD, state.generatedPassword)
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
