package tech.auricvex.vexlock.feature.vault.password

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import tech.auricvex.vexlock.feature.vault.VaultFakeData
import javax.inject.Inject

/**
 * Save Password state (screen 36). Credential Provider create-password
 * flow UI only — no provider wiring in Phase 2 (Phase 4). The values
 * are the fake Stitch demo values for the GitHub prompt.
 */
data class SavePasswordUiState(
    val title: String = "GitHub",
    val website: String = "github.com",
    val username: String = "auricvex",
    val generatedPassword: String = VaultFakeData.FAKE_GENERATED_PASSWORD,
    val saved: Boolean = false,
    val cancelled: Boolean = false,
)

@HiltViewModel
class SavePasswordViewModel
    @Inject
    constructor() : ViewModel() {
        private val _uiState = MutableStateFlow(SavePasswordUiState())
        val uiState: StateFlow<SavePasswordUiState> = _uiState.asStateFlow()

        fun onSave() {
            _uiState.update { it.copy(saved = true) }
        }

        fun onCancel() {
            _uiState.update { it.copy(cancelled = true) }
        }
    }
