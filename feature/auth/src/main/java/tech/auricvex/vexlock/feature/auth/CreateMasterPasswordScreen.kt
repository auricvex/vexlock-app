package tech.auricvex.vexlock.feature.auth

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import tech.auricvex.vexlock.core.ui.components.VexLockScaffold
import tech.auricvex.vexlock.core.ui.components.VexPrimaryButton
import javax.inject.Inject

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so these are suppressed, not renamed.

/**
 * Screen 24 — Create Master Password (spec §6.4, route
 * `setup/master-password`). Step 1 of 2; step 2 is screen 05.
 */
data class CreateMasterPasswordUiState(
    val password: String = "",
    val confirmPassword: String = "",
    val passwordVisible: Boolean = false,
    val confirmVisible: Boolean = false,
    val continued: Boolean = false,
) {
    val isLongEnough: Boolean get() = password.length >= MIN_MASTER_PASSWORD_LENGTH
    val passwordsMatch: Boolean get() = password == confirmPassword
    val canContinue: Boolean
        get() = isLongEnough && confirmPassword.isNotEmpty() && passwordsMatch

    val strengthLabel: String
        get() =
            when {
                password.isEmpty() -> ""
                !isLongEnough -> "Too short"
                password.length >= 20 -> "Strong"
                else -> "Good"
            }
}

@HiltViewModel
class CreateMasterPasswordViewModel
    @Inject
    constructor() : ViewModel() {
        private val _uiState = MutableStateFlow(CreateMasterPasswordUiState())
        val uiState: StateFlow<CreateMasterPasswordUiState> = _uiState.asStateFlow()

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

        fun onContinueClicked() {
            if (_uiState.value.canContinue) {
                _uiState.update { it.copy(continued = true) }
            }
        }
    }

@Suppress("ktlint:standard:function-naming")
@Composable
fun CreateMasterPasswordScreen(
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CreateMasterPasswordViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    LaunchedEffect(uiState.continued) {
        if (uiState.continued) {
            onNavigate(AuthDestinations.SETUP_RECOVERY_CODE)
        }
    }
    VexLockScaffold(
        title = "Create your master password",
        modifier = modifier,
        onNavigateUp = { onNavigate(AuthDestinations.FIRST_LAUNCH) },
    ) {
        Text(text = "Step 1 of 2", style = MaterialTheme.typography.labelLarge)
        Text(
            text = "This unlocks your vault. Only you know it — there is no reset.",
            style = MaterialTheme.typography.bodyLarge,
        )
        MasterPasswordFields(
            uiState = uiState,
            onPasswordChange = viewModel::onPasswordChange,
            onConfirmPasswordChange = viewModel::onConfirmPasswordChange,
            onTogglePasswordVisibility = viewModel::onTogglePasswordVisibility,
            onToggleConfirmVisibility = viewModel::onToggleConfirmVisibility,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Filled.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text =
                    "Minimum 12 characters. A passphrase of 4 or more random " +
                        "words is easiest to remember and hardest to crack.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        VexPrimaryButton(
            text = "Continue",
            onClick = viewModel::onContinueClicked,
            modifier = Modifier.fillMaxWidth(),
            enabled = uiState.canContinue,
        )
    }
}

@Suppress("ktlint:standard:function-naming")
@Composable
private fun MasterPasswordFields(
    uiState: CreateMasterPasswordUiState,
    onPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onToggleConfirmVisibility: () -> Unit,
) {
    VexPasswordField(
        value = uiState.password,
        onValueChange = onPasswordChange,
        label = "Master password",
        visible = uiState.passwordVisible,
        onToggleVisibility = onTogglePasswordVisibility,
    )
    if (uiState.strengthLabel.isNotEmpty()) {
        Text(
            text = uiState.strengthLabel,
            style = MaterialTheme.typography.bodyMedium,
            color =
                if (uiState.isLongEnough) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.error
                },
        )
    }
    VexPasswordField(
        value = uiState.confirmPassword,
        onValueChange = onConfirmPasswordChange,
        label = "Confirm master password",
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
