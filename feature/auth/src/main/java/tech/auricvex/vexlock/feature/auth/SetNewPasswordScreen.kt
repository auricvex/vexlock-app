package tech.auricvex.vexlock.feature.auth

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import tech.auricvex.vexlock.core.ui.components.PasswordStrength
import tech.auricvex.vexlock.core.ui.components.PasswordStrengthIndicator
import tech.auricvex.vexlock.core.ui.components.VexLockScaffold
import tech.auricvex.vexlock.core.ui.components.VexPrimaryButton
import javax.inject.Inject

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so these are suppressed, not renamed.

/**
 * Screen 12 — Set New Password (spec §6.4, route `restore/set-password`).
 * Mandatory after a recovery restore only; saving goes to screen 42.
 */
data class SetNewPasswordUiState(
    val password: String = "",
    val confirmPassword: String = "",
    val passwordVisible: Boolean = false,
    val confirmVisible: Boolean = false,
    val saved: Boolean = false,
) {
    val isLongEnough: Boolean get() = password.length >= MIN_MASTER_PASSWORD_LENGTH
    val passwordsMatch: Boolean get() = password == confirmPassword
    val canSave: Boolean
        get() = isLongEnough && confirmPassword.isNotEmpty() && passwordsMatch

    val strengthLabel: String
        get() =
            when {
                password.isEmpty() -> ""
                !isLongEnough -> "Too short"
                password.length >= 20 -> "Strong"
                else -> "Good"
            }

    /**
     * Strength for the shared [PasswordStrengthIndicator]: null while
     * nothing is typed, so the bar only appears once typing starts
     * (Stitch 12 shows "Strong" under a filled password field).
     */
    val strength: PasswordStrength?
        get() =
            when {
                password.isEmpty() -> null
                !isLongEnough -> PasswordStrength.WEAK
                password.length >= 20 -> PasswordStrength.STRONG
                else -> PasswordStrength.MEDIUM
            }
}

/** Minimum master password length (spec §6.4, screen 24). */
const val MIN_MASTER_PASSWORD_LENGTH: Int = 12

@HiltViewModel
class SetNewPasswordViewModel
    @Inject
    constructor() : ViewModel() {
        private val _uiState = MutableStateFlow(SetNewPasswordUiState())
        val uiState: StateFlow<SetNewPasswordUiState> = _uiState.asStateFlow()

        fun onPasswordChange(value: String) {
            _uiState.update { it.copy(password = value) }
        }

        fun onConfirmPasswordChange(value: String) {
            _uiState.update { it.copy(confirmPassword = value) }
        }

        fun onTogglePasswordVisibility() {
            _uiState.update { it.copy(passwordVisible = !it.passwordVisible) }
        }

        fun onToggleConfirmVisibility() {
            _uiState.update { it.copy(confirmVisible = !it.confirmVisible) }
        }

        fun onSaveClicked() {
            if (_uiState.value.canSave) {
                _uiState.update { it.copy(saved = true) }
            }
        }
    }

@Suppress("ktlint:standard:function-naming")
@Composable
fun SetNewPasswordScreen(
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SetNewPasswordViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    LaunchedEffect(uiState.saved) {
        if (uiState.saved) {
            onNavigate(AuthDestinations.RESTORE_SIGN_OUT_OLD_DEVICE)
        }
    }
    VexLockScaffold(
        title = "New password",
        modifier = modifier,
        onNavigateUp = { onNavigate(AuthDestinations.RESTORE_RECOVERY_CODE) },
    ) {
        Text(
            text = "Set a new master password",
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            text =
                "Your vault is restored. Choose a strong password " +
                    "you’ll remember for this phone.",
            style = MaterialTheme.typography.bodyLarge,
        )
        NewPasswordFields(
            uiState = uiState,
            onPasswordChange = viewModel::onPasswordChange,
            onConfirmPasswordChange = viewModel::onConfirmPasswordChange,
            onTogglePasswordVisibility = viewModel::onTogglePasswordVisibility,
            onToggleConfirmVisibility = viewModel::onToggleConfirmVisibility,
        )
        Spacer(modifier = Modifier.height(8.dp))
        VexPrimaryButton(
            text = "Save password and open vault",
            onClick = viewModel::onSaveClicked,
            modifier = Modifier.fillMaxWidth(),
            enabled = uiState.canSave,
        )
    }
}

@Suppress("ktlint:standard:function-naming")
@Composable
private fun NewPasswordFields(
    uiState: SetNewPasswordUiState,
    onPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onToggleConfirmVisibility: () -> Unit,
) {
    VexPasswordField(
        value = uiState.password,
        onValueChange = onPasswordChange,
        label = "New master password",
        visible = uiState.passwordVisible,
        onToggleVisibility = onTogglePasswordVisibility,
    )
    uiState.strength?.let { strength ->
        PasswordStrengthIndicator(strength = strength)
    }
    VexPasswordField(
        value = uiState.confirmPassword,
        onValueChange = onConfirmPasswordChange,
        label = "Confirm password",
        visible = uiState.confirmVisible,
        onToggleVisibility = onToggleConfirmVisibility,
    )
    if (uiState.confirmPassword.isNotEmpty() && !uiState.passwordsMatch) {
        Text(
            text = "Passwords don’t match",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
        )
    }
}
