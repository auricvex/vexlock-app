package tech.auricvex.vexlock.feature.settings

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

/** Fake UI state for Encrypted QR (screen 18). */
data class EncryptedQrUiState(
    val passphrase: String = "",
    val confirmPassphrase: String = "",
    val showPassphrase: Boolean = false,
    val showConfirmPassphrase: Boolean = false,
    val qrReady: Boolean = false,
) {
    /** Fake client-side gate: a passphrase entered twice, matching. */
    val canSubmit: Boolean = passphrase.isNotBlank() && passphrase == confirmPassphrase
}

/**
 * ViewModel for screen 18, Encrypted QR. Phase 2: hardcoded fake state
 * only. Per spec §5.6 the QR holds the recovery key encrypted under a
 * passphrase that is NOT the master password.
 */
@HiltViewModel
class EncryptedQrViewModel
    @Inject
    constructor() : ViewModel() {
        private val _uiState = MutableStateFlow(EncryptedQrUiState())
        val uiState: StateFlow<EncryptedQrUiState> = _uiState.asStateFlow()

        fun onPassphraseChange(value: String) {
            _uiState.update { it.copy(passphrase = value) }
        }

        fun onConfirmPassphraseChange(value: String) {
            _uiState.update { it.copy(confirmPassphrase = value) }
        }

        fun onTogglePassphraseVisibility() {
            _uiState.update { it.copy(showPassphrase = !it.showPassphrase) }
        }

        fun onToggleConfirmPassphraseVisibility() {
            _uiState.update { it.copy(showConfirmPassphrase = !it.showConfirmPassphrase) }
        }

        fun onCreateQr() {
            if (_uiState.value.canSubmit) {
                _uiState.update { it.copy(qrReady = true) }
            }
        }
    }
