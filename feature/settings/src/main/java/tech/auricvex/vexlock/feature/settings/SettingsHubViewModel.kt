package tech.auricvex.vexlock.feature.settings

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

/** Fake UI state for the Settings & Sync hub (screen 08). */
data class SettingsHubUiState(
    val syncEnabled: Boolean = true,
    val biometricEnabled: Boolean = true,
    val lastSyncedText: String = "Synced 2 min ago · 2 devices",
    val showAbout: Boolean = false,
)

/**
 * ViewModel for screen 08, Settings & Sync. Phase 2: hardcoded fake
 * state only. The sync toggle is the kill-switch (spec §7.4); in this
 * phase it only flips local state.
 */
@HiltViewModel
class SettingsHubViewModel
    @Inject
    constructor() : ViewModel() {
        private val _uiState = MutableStateFlow(SettingsHubUiState())
        val uiState: StateFlow<SettingsHubUiState> = _uiState.asStateFlow()

        fun onSyncToggle(enabled: Boolean) {
            _uiState.update { it.copy(syncEnabled = enabled) }
        }

        fun onSyncNow() {
            _uiState.update { it.copy(lastSyncedText = "Synced just now · 2 devices") }
        }

        fun onBiometricToggle(enabled: Boolean) {
            _uiState.update { it.copy(biometricEnabled = enabled) }
        }

        fun onShowAbout() {
            _uiState.update { it.copy(showAbout = true) }
        }

        fun onDismissAbout() {
            _uiState.update { it.copy(showAbout = false) }
        }
    }
