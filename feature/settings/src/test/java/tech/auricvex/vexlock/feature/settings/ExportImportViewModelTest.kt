package tech.auricvex.vexlock.feature.settings

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExportImportViewModelTest {
    @Test
    fun initialState_notExported() {
        val viewModel = ExportImportViewModel()

        assertFalse(viewModel.uiState.value.exported)
    }

    @Test
    fun onExport_marksExported() {
        val viewModel = ExportImportViewModel()

        viewModel.onExport()

        assertTrue(viewModel.uiState.value.exported)
    }
}
