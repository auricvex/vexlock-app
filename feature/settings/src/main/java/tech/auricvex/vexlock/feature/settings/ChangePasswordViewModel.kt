package tech.auricvex.vexlock.feature.settings

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

/** Fake UI state for Change Password (screen 15). */
data class ChangePasswordUiState(
    val currentPassword: String = "",
    val newPassword: String = "",
    val confirmPassword: String = "",
    val showCurrentPassword: Boolean = false,
    val showNewPassword: Boolean = false,
    val showConfirmPassword: Boolean = false,
    val passwordUpdated: Boolean = false,
) {
    /** Fake client-side gate: all fields filled and the new passwords match. */
    val canSubmit: Boolean =
        currentPassword.isNotBlank() &&
            newPassword.isNotBlank() &&
            newPassword == confirmPassword
}

/**
 * ViewModel for screen 15, Change Password. Phase 2: hardcoded fake
 * state only. Per spec §5.3 the recovery code stays the same when the
 * password changes; nothing is re-encrypted here.
 */
@HiltViewModel
class ChangePasswordViewModel
    @Inject
    constructor() : ViewModel() {
        private val _uiState = MutableStateFlow(ChangePasswordUiState())
        val uiState: StateFlow<ChangePasswordUiState> = _uiState.asStateFlow()

        fun onCurrentPasswordChange(value: String) {
            _uiState.update { it.copy(currentPassword = value) }
        }

        fun onNewPasswordChange(value: String) {
            _uiState.update { it.copy(newPassword = value) }
        }

        fun onConfirmPasswordChange(value: String) {
            _uiState.update { it.copy(confirmPassword = value) }
        }

        fun onToggleCurrentPasswordVisibility() {
            _uiState.update { it.copy(showCurrentPassword = !it.showCurrentPassword) }
        }

        fun onToggleNewPasswordVisibility() {
            _uiState.update { it.copy(showNewPassword = !it.showNewPassword) }
        }

        fun onToggleConfirmPasswordVisibility() {
            _uiState.update { it.copy(showConfirmPassword = !it.showConfirmPassword) }
        }

        fun onUpdatePassword() {
            if (_uiState.value.canSubmit) {
                _uiState.update { it.copy(passwordUpdated = true) }
            }
        }
    }
