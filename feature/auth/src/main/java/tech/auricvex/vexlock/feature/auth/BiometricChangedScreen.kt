package tech.auricvex.vexlock.feature.auth

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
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

/** Screen 41 — Biometric Changed (spec §6.4, route `auth/biometric-changed`). */
data class BiometricChangedUiState(
    val password: String = "",
    val passwordVisible: Boolean = false,
    val unlocked: Boolean = false,
    val fingerprintReEnrolled: Boolean = false,
)

@HiltViewModel
class BiometricChangedViewModel
    @Inject
    constructor() : ViewModel() {
        private val _uiState = MutableStateFlow(BiometricChangedUiState())
        val uiState: StateFlow<BiometricChangedUiState> = _uiState.asStateFlow()

        fun onPasswordChange(value: String) {
            _uiState.update { it.copy(password = value) }
        }

        fun onTogglePasswordVisibility() {
            _uiState.update { it.copy(passwordVisible = !it.passwordVisible) }
        }

        /** Fake unlock: any non-empty master password unlocks in Phase 2. */
        fun onContinueClicked() {
            if (_uiState.value.password.isNotEmpty()) {
                _uiState.update { it.copy(unlocked = true) }
            }
        }

        /** Fake re-enrolment: marks fingerprint as set up again. */
        fun onReEnrolFingerprint() {
            _uiState.update { it.copy(fingerprintReEnrolled = true) }
        }
    }

@Suppress("ktlint:standard:function-naming")
@Composable
fun BiometricChangedScreen(
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BiometricChangedViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    // Stitch 41's "Use master password instead" link focuses the
    // password field; it sits directly below Continue.
    val passwordFocus = remember { FocusRequester() }
    VexLockScaffold(title = "Unlock with password", modifier = modifier) {
        BiometricChangedHeader()
        if (!uiState.unlocked) {
            BiometricChangedPasswordForm(
                uiState = uiState,
                viewModel = viewModel,
                passwordFocus = passwordFocus,
            )
        }
        if (uiState.unlocked && !uiState.fingerprintReEnrolled) {
            Text(
                text = "Vault unlocked",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            VexPrimaryButton(
                text = "Set up fingerprint again",
                onClick = viewModel::onReEnrolFingerprint,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (uiState.fingerprintReEnrolled) {
            Text(
                text = "Fingerprint set up again",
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
    }
}

/** Warning icon + "Your fingerprint changed" headline and subtitle. */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun BiometricChangedHeader() {
    Icon(
        imageVector = Icons.Filled.WarningAmber,
        contentDescription = null,
        modifier = Modifier.size(48.dp),
        tint = MaterialTheme.colorScheme.primary,
    )
    Text(
        text = "Your fingerprint changed",
        style = MaterialTheme.typography.headlineMedium,
    )
    Text(
        text = "Use your master password to unlock, then set up fingerprint again.",
        style = MaterialTheme.typography.bodyLarge,
    )
}

/**
 * Locked-state form: password field, Continue, and the
 * "Use master password instead" link below it (Stitch 41's link
 * focuses the password field).
 */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun BiometricChangedPasswordForm(
    uiState: BiometricChangedUiState,
    viewModel: BiometricChangedViewModel,
    passwordFocus: FocusRequester,
) {
    VexPasswordField(
        value = uiState.password,
        onValueChange = viewModel::onPasswordChange,
        label = "Master password",
        visible = uiState.passwordVisible,
        onToggleVisibility = viewModel::onTogglePasswordVisibility,
        modifier = Modifier.focusRequester(passwordFocus),
    )
    VexPrimaryButton(
        text = "Continue",
        onClick = viewModel::onContinueClicked,
        modifier = Modifier.fillMaxWidth(),
        enabled = uiState.password.isNotEmpty(),
    )
    TextButton(
        onClick = { passwordFocus.requestFocus() },
        modifier =
            Modifier
                .fillMaxWidth()
                .height(40.dp),
    ) {
        Text(
            text = "Use master password instead",
            style = MaterialTheme.typography.labelMedium,
        )
    }
}
