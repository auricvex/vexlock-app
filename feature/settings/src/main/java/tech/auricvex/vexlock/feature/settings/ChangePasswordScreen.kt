package tech.auricvex.vexlock.feature.settings

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import tech.auricvex.vexlock.core.ui.components.VexLockScaffold
import tech.auricvex.vexlock.core.ui.components.VexPrimaryButton
import tech.auricvex.vexlock.core.ui.theme.LocalVexLockSemanticColors

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so these are suppressed, not renamed.

/** Screen 15, Change Password. "Your recovery code stays the same." */
@Suppress("ktlint:standard:function-naming")
@Composable
fun ChangePasswordScreen(
    onNavigateUp: () -> Unit,
    viewModel: ChangePasswordViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val semanticColors = LocalVexLockSemanticColors.current
    VexLockScaffold(title = "Change password", onNavigateUp = onNavigateUp) {
        InfoCard(
            text =
                "Changing your master password updates how you unlock VexLock. " +
                    "Your recovery code stays the same.",
        )
        PasswordTextField(
            label = "Current master password",
            value = state.currentPassword,
            onValueChange = viewModel::onCurrentPasswordChange,
            showPassword = state.showCurrentPassword,
            onToggleVisibility = viewModel::onToggleCurrentPasswordVisibility,
        )
        PasswordTextField(
            label = "New master password",
            value = state.newPassword,
            onValueChange = viewModel::onNewPasswordChange,
            showPassword = state.showNewPassword,
            onToggleVisibility = viewModel::onToggleNewPasswordVisibility,
        )
        PasswordTextField(
            label = "Confirm new password",
            value = state.confirmPassword,
            onValueChange = viewModel::onConfirmPasswordChange,
            showPassword = state.showConfirmPassword,
            onToggleVisibility = viewModel::onToggleConfirmPasswordVisibility,
        )
        VexPrimaryButton(
            text = "Update master password",
            onClick = viewModel::onUpdatePassword,
            modifier = Modifier.fillMaxWidth(),
            enabled = state.canSubmit,
        )
        if (state.passwordUpdated) {
            Text(
                text = "Master password updated.",
                style = MaterialTheme.typography.bodyMedium,
                color = semanticColors.success,
            )
        }
    }
}
