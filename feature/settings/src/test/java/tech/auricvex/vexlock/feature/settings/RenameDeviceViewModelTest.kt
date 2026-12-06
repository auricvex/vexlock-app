package tech.auricvex.vexlock.feature.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RenameDeviceViewModelTest {
    @Test
    fun initialState_demoDeviceNameAndCannotSave() {
        val viewModel = RenameDeviceViewModel()
        val state = viewModel.uiState.value

        assertEquals("Galaxy Tab S9", state.device.name)
        assertEquals("Galaxy Tab S9", state.deviceName)
        assertFalse(state.canSave)
        assertFalse(state.renamed)
    }

    @Test
    fun changedName_canSave() {
        val viewModel = RenameDeviceViewModel()

        viewModel.onDeviceNameChange("Ade's tablet")

        assertTrue(viewModel.uiState.value.canSave)
    }

    @Test
    fun onSave_marksRenamed() {
        val viewModel = RenameDeviceViewModel()

        viewModel.onDeviceNameChange("Ade's tablet")
        viewModel.onSave()

        assertTrue(viewModel.uiState.value.renamed)
    }
}
