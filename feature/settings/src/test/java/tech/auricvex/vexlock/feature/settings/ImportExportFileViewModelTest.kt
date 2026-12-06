package tech.auricvex.vexlock.feature.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ImportExportFileViewModelTest {
    @Test
    fun initialState_emptyWordsAndNotReviewed() {
        val viewModel = ImportExportFileViewModel()
        val state = viewModel.uiState.value

        assertEquals("vault-backup.vexlock", state.fileName)
        assertEquals(24, state.words.size)
        assertTrue(state.words.all { it.isEmpty() })
        assertEquals(0, state.filledWordCount)
        assertFalse(state.reviewed)
    }

    @Test
    fun onWordChange_updatesOnlyThatWord() {
        val viewModel = ImportExportFileViewModel()

        viewModel.onWordChange(0, "cedar")

        val state = viewModel.uiState.value
        assertEquals("cedar", state.words[0])
        assertEquals("", state.words[1])
        assertEquals(1, state.filledWordCount)
    }

    @Test
    fun onReviewImport_marksReviewed() {
        val viewModel = ImportExportFileViewModel()

        viewModel.onReviewImport()

        assertTrue(viewModel.uiState.value.reviewed)
    }
}
