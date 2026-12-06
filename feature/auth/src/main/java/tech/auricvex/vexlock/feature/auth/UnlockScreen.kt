package tech.auricvex.vexlock.feature.auth

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import tech.auricvex.vexlock.core.ui.components.VexLockScaffold
import tech.auricvex.vexlock.core.ui.components.VexPrimaryButton
import javax.inject.Inject

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so these are suppressed, not renamed.

/** Screen 01 — Unlock (spec §6.4, route `unlock`). */
data class UnlockUiState(
    val password: String = "",
    val passwordVisible: Boolean = false,
    val wrongPassword: Boolean = false,
    val unlocked: Boolean = false,
    val useBiometric: Boolean = true,
)

@HiltViewModel
class UnlockViewModel
    @Inject
    constructor() : ViewModel() {
        private val _uiState = MutableStateFlow(UnlockUiState())
        val uiState: StateFlow<UnlockUiState> = _uiState.asStateFlow()

        fun onPasswordChange(value: String) {
            _uiState.update { it.copy(password = value, wrongPassword = false) }
        }

        fun onTogglePasswordVisibility() {
            _uiState.update { it.copy(passwordVisible = !it.passwordVisible) }
        }

        /** Fake unlock: only the demo password opens the vault. */
        fun onUnlockAttempt() {
            _uiState.update {
                if (it.password == AuthDemoData.DEMO_UNLOCK_PASSWORD) {
                    it.copy(wrongPassword = false, unlocked = true)
                } else {
                    it.copy(wrongPassword = true)
                }
            }
        }

        /** Fake biometric unlock: always succeeds in Phase 2. */
        fun onBiometricUnlock() {
            _uiState.update { it.copy(unlocked = true) }
        }

        fun onUseMasterPassword() {
            _uiState.update { it.copy(useBiometric = false) }
        }
    }

@Suppress("ktlint:standard:function-naming")
@Composable
fun UnlockScreen(
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: UnlockViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    VexLockScaffold(title = "Unlock", modifier = modifier) {
        Text(text = "Welcome back", style = MaterialTheme.typography.headlineMedium)
        Text(
            text = "Your vault is locked. Verify your identity to view your passwords.",
            style = MaterialTheme.typography.bodyLarge,
        )
        if (uiState.unlocked) {
            UnlockedContent(onNavigate = onNavigate)
        } else if (uiState.useBiometric) {
            BiometricContent(
                onBiometricUnlock = viewModel::onBiometricUnlock,
                onUseMasterPassword = viewModel::onUseMasterPassword,
            )
        } else {
            PasswordContent(
                uiState = uiState,
                onPasswordChange = viewModel::onPasswordChange,
                onTogglePasswordVisibility = viewModel::onTogglePasswordVisibility,
                onUnlockAttempt = viewModel::onUnlockAttempt,
                onNavigate = onNavigate,
            )
        }
    }
}

@Suppress("ktlint:standard:function-naming")
@Composable
private fun UnlockedContent(onNavigate: (String) -> Unit) {
    Text(
        text = "Vault unlocked",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
    )
    Spacer(modifier = Modifier.height(8.dp))
    VexPrimaryButton(
        text = "Continue to my vault",
        onClick = { onNavigate(AuthDestinations.VAULT_HOME) },
        modifier = Modifier.fillMaxWidth(),
    )
}

@Suppress("ktlint:standard:function-naming")
@Composable
private fun BiometricContent(
    onBiometricUnlock: () -> Unit,
    onUseMasterPassword: () -> Unit,
) {
    IconButton(
        onClick = onBiometricUnlock,
        modifier = Modifier.size(72.dp),
    ) {
        Icon(
            imageVector = Icons.Filled.Fingerprint,
            contentDescription = "Unlock with fingerprint",
            modifier = Modifier.size(48.dp),
            tint = MaterialTheme.colorScheme.primary,
        )
    }
    Text(text = "Tap to unlock with fingerprint", style = MaterialTheme.typography.bodyMedium)
    Text(
        text = "Biometric prompt opens automatically",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    TextButton(onClick = onUseMasterPassword, modifier = Modifier.height(48.dp)) {
        Text(text = "Use master password instead")
    }
}

@Suppress("ktlint:standard:function-naming")
@Composable
private fun PasswordContent(
    uiState: UnlockUiState,
    onPasswordChange: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onUnlockAttempt: () -> Unit,
    onNavigate: (String) -> Unit,
) {
    VexPasswordField(
        value = uiState.password,
        onValueChange = onPasswordChange,
        label = "Master password",
        visible = uiState.passwordVisible,
        onToggleVisibility = onTogglePasswordVisibility,
    )
    if (uiState.wrongPassword) {
        Text(
            text = "Wrong password, try again",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
        )
    }
    VexPrimaryButton(
        text = "Unlock",
        onClick = onUnlockAttempt,
        modifier = Modifier.fillMaxWidth(),
        enabled = uiState.password.isNotEmpty(),
    )
    TextButton(
        onClick = { onNavigate(AuthDestinations.RESTORE_RECOVERY_CODE) },
        modifier = Modifier.height(48.dp),
    ) {
        Text(text = "Forgot password? Use recovery code")
    }
    TextButton(
        onClick = { onNavigate(AuthDestinations.FIRST_LAUNCH) },
        modifier = Modifier.height(48.dp),
    ) {
        Text(text = "New phone? Restore my vault")
    }
}
