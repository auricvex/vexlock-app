package tech.auricvex.vexlock.feature.settings

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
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

/** Screen 18, Encrypted QR: QR passphrase + confirm, fake QR graphic. */
@Suppress("ktlint:standard:function-naming")
@Composable
fun EncryptedQrScreen(
    onNavigateUp: () -> Unit,
    viewModel: EncryptedQrViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val semanticColors = LocalVexLockSemanticColors.current
    VexLockScaffold(title = "Encrypted QR", onNavigateUp = onNavigateUp) {
        Text(
            text =
                "This QR holds your recovery key, encrypted with a passphrase you choose. " +
                    "Safe to print or store offline.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FakeQrPlaceholder()
        SettingsRow(
            title = "Encrypted with your chosen passphrase",
            onClick = null,
            icon = Icons.Filled.Lock,
        )
        PasswordTextField(
            label = "QR passphrase",
            value = state.passphrase,
            onValueChange = viewModel::onPassphraseChange,
            showPassword = state.showPassphrase,
            onToggleVisibility = viewModel::onTogglePassphraseVisibility,
        )
        PasswordTextField(
            label = "Confirm passphrase",
            value = state.confirmPassphrase,
            onValueChange = viewModel::onConfirmPassphraseChange,
            showPassword = state.showConfirmPassphrase,
            onToggleVisibility = viewModel::onToggleConfirmPassphraseVisibility,
        )
        WarningCard(
            tone = WarningTone.Warning,
            text =
                "You will need this passphrase — not your master password — to read " +
                    "the QR back. Losing it means this QR cannot be used.",
        )
        if (state.qrReady) {
            Text(
                text = "Encrypted QR ready.",
                style = MaterialTheme.typography.bodyMedium,
                color = semanticColors.success,
            )
            VexPrimaryButton(
                text = "Done",
                onClick = onNavigateUp,
                modifier = Modifier.fillMaxWidth(),
            )
        } else {
            VexPrimaryButton(
                text = "Create encrypted QR",
                onClick = viewModel::onCreateQr,
                modifier = Modifier.fillMaxWidth(),
                enabled = state.canSubmit,
            )
        }
    }
}
