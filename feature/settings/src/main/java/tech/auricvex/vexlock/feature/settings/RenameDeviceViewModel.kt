package tech.auricvex.vexlock.feature.settings

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import tech.auricvex.vexlock.core.model.Device
import javax.inject.Inject

/** Fake UI state for Rename Device (screen 37). */
data class RenameDeviceUiState(
    val device: Device = SettingsFakeData.demoRenameDevice,
    val deviceName: String = SettingsFakeData.demoRenameDevice.name,
    val renamed: Boolean = false,
) {
    val canSave: Boolean = deviceName.isNotBlank() && deviceName != device.name
}

/**
 * ViewModel for screen 37, Rename Device. Phase 2: hardcoded fake
 * state only. The demo renames the Galaxy Tab S9 (the device shown on
 * the Stitch screen); the real rename call (spec §7.3) lands in
 * Phase 4. The route carries no device id in spec §6.4, so the
 * navigation wave must supply which device is being renamed.
 */
@HiltViewModel
class RenameDeviceViewModel
    @Inject
    constructor() : ViewModel() {
        private val _uiState = MutableStateFlow(RenameDeviceUiState())
        val uiState: StateFlow<RenameDeviceUiState> = _uiState.asStateFlow()

        fun onDeviceNameChange(value: String) {
            _uiState.update { it.copy(deviceName = value) }
        }

        fun onSave() {
            if (_uiState.value.canSave) {
                _uiState.update { it.copy(renamed = true) }
            }
        }
    }
