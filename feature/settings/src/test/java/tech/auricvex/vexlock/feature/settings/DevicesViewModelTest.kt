package tech.auricvex.vexlock.feature.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DevicesViewModelTest {
    @Test
    fun initialState_twoDemoDevices() {
        val viewModel = DevicesViewModel()
        val state = viewModel.uiState.value

        assertEquals(2, state.devices.size)
        assertEquals("Pixel 9 Pro", state.devices[0].device.name)
        assertTrue(state.devices[0].device.isCurrentDevice)
        assertEquals("Galaxy Tab S9", state.devices[1].device.name)
        assertFalse(state.devices[1].device.isCurrentDevice)
        assertFalse(state.signOutEverywhereDone)
    }

    @Test
    fun onSignOutDevice_marksOnlyThatDeviceSignedOut() {
        val viewModel = DevicesViewModel()
        val devices = viewModel.uiState.value.devices
        val tablet = devices[1].device

        viewModel.onSignOutDevice(tablet)

        val state = viewModel.uiState.value
        assertFalse(state.devices[0].signedOut)
        assertTrue(state.devices[1].signedOut)
        assertEquals("Galaxy Tab S9", state.lastSignedOutName)
    }

    @Test
    fun onSignOutEverywhere_signsOutOtherDevicesOnly() {
        val viewModel = DevicesViewModel()

        viewModel.onSignOutEverywhere()

        val state = viewModel.uiState.value
        assertTrue(state.signOutEverywhereDone)
        assertFalse(state.devices[0].signedOut)
        assertTrue(state.devices[1].signedOut)
    }
}
