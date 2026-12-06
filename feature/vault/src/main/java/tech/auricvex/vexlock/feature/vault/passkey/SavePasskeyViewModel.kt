package tech.auricvex.vexlock.feature.vault.passkey

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

/**
 * Save Passkey state (screen 27). Credential Provider create-passkey
 * flow UI only — no provider wiring in Phase 2 (Phase 4). The values
 * are the fake Stitch demo values for the GitHub prompt.
 */
data class SavePasskeyUiState(
    val title: String = "GitHub",
    val rpId: String = "github.com",
    val username: String = "auricvex",
    val saved: Boolean = false,
    val cancelled: Boolean = false,
)

@HiltViewModel
class SavePasskeyViewModel
    @Inject
    constructor() : ViewModel() {
        private val _uiState = MutableStateFlow(SavePasskeyUiState())
        val uiState: StateFlow<SavePasskeyUiState> = _uiState.asStateFlow()

        fun onSave() {
            _uiState.update { it.copy(saved = true) }
        }

        fun onCancel() {
            _uiState.update { it.copy(cancelled = true) }
        }
    }
