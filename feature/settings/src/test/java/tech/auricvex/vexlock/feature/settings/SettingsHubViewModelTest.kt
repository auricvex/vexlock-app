package tech.auricvex.vexlock.feature.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsHubViewModelTest {
    @Test
    fun initialState_syncAndBiometricsOn() {
        val viewModel = SettingsHubViewModel()
        val state = viewModel.uiState.value

        assertTrue(state.syncEnabled)
        assertTrue(state.biometricEnabled)
        assertEquals("Synced 2 min ago · 2 devices", state.lastSyncedText)
        assertFalse(state.showAbout)
    }

    @Test
    fun onSyncNow_updatesLastSyncedText() {
        val viewModel = SettingsHubViewModel()

        viewModel.onSyncNow()

        assertEquals("Synced just now · 2 devices", viewModel.uiState.value.lastSyncedText)
    }

    @Test
    fun onSyncToggle_off_disablesSync() {
        val viewModel = SettingsHubViewModel()

        viewModel.onSyncToggle(false)

        assertFalse(viewModel.uiState.value.syncEnabled)
    }
}
