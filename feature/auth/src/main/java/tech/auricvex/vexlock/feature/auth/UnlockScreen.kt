package tech.auricvex.vexlock.feature.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import tech.auricvex.vexlock.core.ui.components.VexPrimaryButton
import tech.auricvex.vexlock.core.ui.components.VexSecondaryButton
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

        /** Back to the fingerprint state from the password state. */
        fun onUseBiometric() {
            _uiState.update { it.copy(useBiometric = true) }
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
    // Auto-navigate home on unlock (review fix 1): the unlocked state
    // used to need a second tap on "Continue to my vault".
    LaunchedEffect(uiState.unlocked) {
        if (uiState.unlocked) {
            onNavigate(AuthDestinations.VAULT_HOME)
        }
    }
    // Stitch 01 has no top bar: a centred hero (logo tile, headline,
    // fingerprint) with the footer links pinned at the bottom, always
    // visible. The main column scrolls on short screens.
    AuthBackground(modifier = modifier) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 32.dp),
        ) {
            Column(
                modifier =
                    Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically),
            ) {
                UnlockHero()
                if (uiState.unlocked) {
                    Text(
                        text = "Vault unlocked",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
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
                        onUseBiometric = viewModel::onUseBiometric,
                    )
                }
            }
            UnlockFooterLinks(onNavigate = onNavigate)
        }
    }
}

/** Logo tile + "Welcome back" headline and subtitle (Stitch 01). */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun UnlockHero() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        VexLockLogoTile()
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = "Welcome back",
                style = MaterialTheme.typography.headlineLarge,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "Your vault is locked. Verify your identity to view your passwords.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 280.dp),
            )
        }
    }
}

/** Pinned footer links, always visible (Stitch 01). */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun UnlockFooterLinks(onNavigate: (String) -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.padding(top = 20.dp),
    ) {
        TextButton(
            onClick = { onNavigate(AuthDestinations.RESTORE_RECOVERY_CODE) },
            modifier = Modifier.height(40.dp),
        ) {
            Text(
                text = "Forgot password? Use recovery code",
                style = MaterialTheme.typography.labelMedium,
            )
        }
        TextButton(
            onClick = { onNavigate(AuthDestinations.FIRST_LAUNCH) },
            modifier = Modifier.height(40.dp),
        ) {
            Text(
                text = "New phone? Restore my vault",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Suppress("ktlint:standard:function-naming")
@Composable
private fun BiometricContent(
    onBiometricUnlock: () -> Unit,
    onUseMasterPassword: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        FingerprintButton(onClick = onBiometricUnlock)
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = "Tap to unlock with fingerprint",
                style = MaterialTheme.typography.labelLarge,
            )
            Text(
                text = "Biometric prompt opens automatically",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        OrDivider()
        VexSecondaryButton(
            text = "Use master password instead",
            onClick = onUseMasterPassword,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** 80dp bordered circular fingerprint button (Stitch 01). */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun FingerprintButton(onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.size(80.dp),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
        shadowElevation = 6.dp,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Filled.Fingerprint,
                contentDescription = "Unlock with fingerprint",
                modifier = Modifier.size(36.dp),
                tint = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

/** Ruled "or" divider between the biometric and password paths. */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun OrDivider() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.outlineVariant,
        )
        Text(
            text = "or",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.outlineVariant,
        )
    }
}

@Suppress("ktlint:standard:function-naming")
@Composable
private fun PasswordContent(
    uiState: UnlockUiState,
    onPasswordChange: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onUnlockAttempt: () -> Unit,
    onUseBiometric: () -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        OrDivider()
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
            onClick = onUseBiometric,
            modifier =
                Modifier
                    .height(48.dp)
                    .align(Alignment.CenterHorizontally),
        ) {
            Icon(
                imageVector = Icons.Filled.Fingerprint,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "Use fingerprint instead")
        }
    }
}
