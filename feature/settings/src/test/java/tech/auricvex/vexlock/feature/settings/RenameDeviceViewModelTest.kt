package tech.auricvex.vexlock.feature.settings

import androidx.lifecycle.SavedStateHandle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RenameDeviceViewModelTest {
    @Test
    fun initialState_demoDeviceNameAndCannotSave() {
        val viewModel = RenameDeviceViewModel(SavedStateHandle())
        val state = viewModel.uiState.value

        assertEquals("Galaxy Tab S9", state.device.name)
        assertEquals("Galaxy Tab S9", state.deviceName)
        assertFalse(state.canSave)
        assertFalse(state.renamed)
    }

    @Test
    fun changedName_canSave() {
        val viewModel = RenameDeviceViewModel(SavedStateHandle())

        viewModel.onDeviceNameChange("Ade's tablet")

        assertTrue(viewModel.uiState.value.canSave)
    }

    @Test
    fun deviceIdArgument_selectsThatDevice() {
        val viewModel =
            RenameDeviceViewModel(
                SavedStateHandle(
                    mapOf(
                        SettingsDestinations.DEVICE_ID_ARG to
                            "00000000-0000-0000-0000-000000000101",
                    ),
                ),
            )

        assertEquals("Pixel 9 Pro", viewModel.uiState.value.device.name)
        assertEquals("Pixel 9 Pro", viewModel.uiState.value.deviceName)
    }

    @Test
    fun unknownDeviceId_fallsBackToDemoDevice() {
        val viewModel =
            RenameDeviceViewModel(
                SavedStateHandle(
                    mapOf(SettingsDestinations.DEVICE_ID_ARG to "no-such-device"),
                ),
            )

        assertEquals("Galaxy Tab S9", viewModel.uiState.value.device.name)
    }

    @Test
    fun onSave_marksRenamed() {
        val viewModel = RenameDeviceViewModel(SavedStateHandle())

        viewModel.onDeviceNameChange("Ade's tablet")
        viewModel.onSave()

        assertTrue(viewModel.uiState.value.renamed)
    }
}
