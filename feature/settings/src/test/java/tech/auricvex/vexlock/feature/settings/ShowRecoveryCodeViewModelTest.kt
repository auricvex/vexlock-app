package tech.auricvex.vexlock.feature.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShowRecoveryCodeViewModelTest {
    @Test
    fun initialState_demoWordsAndNotCopied() {
        val viewModel = ShowRecoveryCodeViewModel()
        val state = viewModel.uiState.value

        assertEquals(24, state.words.words.size)
        assertEquals("cedar", state.words.words.first())
        assertEquals("across", state.words.words.last())
        assertFalse(state.copied)
    }

    @Test
    fun onCopyCode_marksCopied() {
        val viewModel = ShowRecoveryCodeViewModel()

        viewModel.onCopyCode()

        assertTrue(viewModel.uiState.value.copied)
    }
}
