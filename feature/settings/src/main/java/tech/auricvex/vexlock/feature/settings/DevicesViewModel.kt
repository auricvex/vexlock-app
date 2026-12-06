package tech.auricvex.vexlock.feature.settings

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import tech.auricvex.vexlock.core.model.Device
import javax.inject.Inject

/** One row on the Devices & Sign Out screen (screen 19). */
data class DeviceRowUi(
    val device: Device,
    val statusText: String,
    val signedOut: Boolean = false,
)

/** Fake UI state for Devices & Sign Out (screen 19). */
data class DevicesUiState(
    val devices: List<DeviceRowUi> =
        SettingsFakeData.demoDevices.map { device ->
            DeviceRowUi(
                device = device,
                statusText =
                    if (device.isCurrentDevice) {
                        "This phone · Active now"
                    } else {
                        "Last synced 3 days ago"
                    },
            )
        },
    val signOutEverywhereDone: Boolean = false,
    val lastSignedOutName: String? = null,
)

/**
 * ViewModel for screen 19, Devices & Sign Out. Phase 2: hardcoded fake
 * state only. Signing out is a local flag; the real revoke (spec §7.3)
 * and local-wipe land in Phase 4.
 */
@HiltViewModel
class DevicesViewModel
    @Inject
    constructor() : ViewModel() {
        private val _uiState = MutableStateFlow(DevicesUiState())
        val uiState: StateFlow<DevicesUiState> = _uiState.asStateFlow()

        fun onSignOutDevice(device: Device) {
            _uiState.update { state ->
                state.copy(
                    devices =
                        state.devices.map {
                            if (it.device.deviceId == device.deviceId) it.copy(signedOut = true) else it
                        },
                    lastSignedOutName = device.name,
                )
            }
        }

        fun onSignOutEverywhere() {
            _uiState.update { state ->
                state.copy(
                    devices =
                        state.devices.map {
                            if (it.device.isCurrentDevice) it else it.copy(signedOut = true)
                        },
                    signOutEverywhereDone = true,
                    lastSignedOutName = null,
                )
            }
        }
    }
