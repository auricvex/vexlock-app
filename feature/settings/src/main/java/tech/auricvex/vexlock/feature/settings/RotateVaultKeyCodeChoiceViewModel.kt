package tech.auricvex.vexlock.feature.settings

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

/** What happens to the recovery code during a vault-key rotation. */
enum class RecoveryCodeChoice {
    KEEP_CURRENT,
    ROTATE_TOO,
}

/** Fake UI state for Vault Key · Code Choice (screen 22). */
data class RotateVaultKeyCodeChoiceUiState(
    val choice: RecoveryCodeChoice = RecoveryCodeChoice.KEEP_CURRENT,
)

/**
 * ViewModel for screen 22, Vault Key · Code Choice. Phase 2: hardcoded
 * fake state only. Per spec §5.4, minting a new code means the user
 * must write the new 24 words down first; the old code stops working
 * for future restores immediately on mint.
 */
@HiltViewModel
class RotateVaultKeyCodeChoiceViewModel
    @Inject
    constructor() : ViewModel() {
        private val _uiState = MutableStateFlow(RotateVaultKeyCodeChoiceUiState())
        val uiState: StateFlow<RotateVaultKeyCodeChoiceUiState> = _uiState.asStateFlow()

        fun onSelectChoice(choice: RecoveryCodeChoice) {
            _uiState.update { it.copy(choice = choice) }
        }
    }
