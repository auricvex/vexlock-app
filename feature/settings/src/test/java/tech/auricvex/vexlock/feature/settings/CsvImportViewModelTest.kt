package tech.auricvex.vexlock.feature.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CsvImportViewModelTest {
    @Test
    fun initialState_chromeFormatAndFakeCounts() {
        val viewModel = CsvImportViewModel()
        val state = viewModel.uiState.value

        assertEquals("passwords-export.csv", state.fileName)
        assertEquals(CsvFormat.CHROME, state.format)
        assertFalse(state.reviewed)
        assertEquals(42, state.totalRows)
        assertEquals(3, state.badRows)
        assertEquals(39, state.importableRows)
    }

    @Test
    fun onSelectFormat_bitwarden() {
        val viewModel = CsvImportViewModel()

        viewModel.onSelectFormat(CsvFormat.BITWARDEN)

        assertEquals(CsvFormat.BITWARDEN, viewModel.uiState.value.format)
    }

    @Test
    fun onReviewImport_marksReviewed() {
        val viewModel = CsvImportViewModel()

        viewModel.onReviewImport()

        assertTrue(viewModel.uiState.value.reviewed)
    }
}
