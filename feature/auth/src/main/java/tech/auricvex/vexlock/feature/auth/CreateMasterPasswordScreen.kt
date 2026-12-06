package tech.auricvex.vexlock.feature.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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

    /**
     * Strength for the shared [PasswordStrengthIndicator]: null while
     * nothing is typed, so the bar only appears once typing starts
     * (Stitch 24 shows it under a filled password field).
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
    // Stitch 24: back / "Step 1 of 2" header, a two-segment progress
    // bar (first filled), the in-body headline, the password card
    // (fields, strength bar, info note inside), and a pinned
    // full-width Continue, disabled while the fields are empty.
    AuthBackground(modifier = modifier) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            SetupHeader(
                stepText = "Step 1 of 2",
                currentStep = 1,
                onNavigateUp = { onNavigate(AuthDestinations.FIRST_LAUNCH) },
            )
            Column(
                modifier =
                    Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                CreateMasterPasswordHeadline()
                MasterPasswordCard(
                    uiState = uiState,
                    onPasswordChange = viewModel::onPasswordChange,
                    onConfirmPasswordChange = viewModel::onConfirmPasswordChange,
                    onTogglePasswordVisibility = viewModel::onTogglePasswordVisibility,
                    onToggleConfirmVisibility = viewModel::onToggleConfirmVisibility,
                )
            }
            VexPrimaryButton(
                text = "Continue",
                onClick = viewModel::onContinueClicked,
                modifier = Modifier.fillMaxWidth(),
                enabled = uiState.canContinue,
            )
        }
    }
}

/**
 * In-body headline (Stitch 24): "Create your master password" lives
 * in the body, not in the app bar.
 */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun CreateMasterPasswordHeadline() {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = "Create your master password",
            style = MaterialTheme.typography.headlineLarge,
        )
        Text(
            text = "This unlocks your vault. Only you know it — there is no reset.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/**
 * Password card (Stitch 24): the two fields with the strength bar
 * under the first, and the minimum-length info note inside the card.
 */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun MasterPasswordCard(
    uiState: CreateMasterPasswordUiState,
    onPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onToggleConfirmVisibility: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MasterPasswordFields(
                uiState = uiState,
                onPasswordChange = onPasswordChange,
                onConfirmPasswordChange = onConfirmPasswordChange,
                onTogglePasswordVisibility = onTogglePasswordVisibility,
                onToggleConfirmVisibility = onToggleConfirmVisibility,
            )
            AuthInfoNote(
                text =
                    "Minimum 12 characters. A passphrase of 4 or more random " +
                        "words is easiest to remember and hardest to crack.",
            )
        }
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
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            VexPasswordField(
                value = uiState.password,
                onValueChange = onPasswordChange,
                label = "Master password",
                visible = uiState.passwordVisible,
                onToggleVisibility = onTogglePasswordVisibility,
            )
            uiState.strength?.let { strength ->
                PasswordStrengthIndicator(strength = strength)
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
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
    }
}
