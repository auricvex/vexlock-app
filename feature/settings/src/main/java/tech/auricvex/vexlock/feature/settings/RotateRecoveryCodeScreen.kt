package tech.auricvex.vexlock.feature.settings

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Autorenew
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
import tech.auricvex.vexlock.core.ui.components.VexSecondaryButton
import tech.auricvex.vexlock.core.ui.theme.LocalVexLockSemanticColors

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so these are suppressed, not renamed.

/** Screen 16, Rotate Recovery Code. */
@Suppress("ktlint:standard:function-naming")
@Composable
fun RotateRecoveryCodeScreen(
    onNavigate: (String) -> Unit,
    onNavigateUp: () -> Unit,
    viewModel: RotateRecoveryCodeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val semanticColors = LocalVexLockSemanticColors.current
    VexLockScaffold(title = "Rotate recovery code", onNavigateUp = onNavigateUp) {
        Text(
            text = "Replace your 24-word code",
            style = MaterialTheme.typography.titleLarge,
        )
        Text(
            text = "If you think someone saw your old recovery code, generate a fresh one right away.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        WarningCard(
            tone = WarningTone.Warning,
            title = "Your old 24-word code stops working",
            text =
                "Any paper copy or encrypted QR of your previous 24 words will no longer " +
                    "unlock your vault.",
        )
        SettingsSectionTitle(text = "What happens next")
        SettingsRow(
            title = "A new 24-word recovery code is created immediately",
            onClick = null,
            icon = Icons.Filled.Autorenew,
        )
        SettingsRow(
            title = "Your master password and logins stay unchanged",
            onClick = null,
            icon = Icons.Filled.Lock,
        )
        if (state.codeRotated) {
            Text(
                text = "New recovery code created. Save it before you leave this screen.",
                style = MaterialTheme.typography.bodyMedium,
                color = semanticColors.success,
            )
            VexSecondaryButton(
                text = "View my new code",
                onClick = { onNavigate(SettingsDestinations.SHOW_RECOVERY_CODE) },
                modifier = Modifier.fillMaxWidth(),
            )
        } else {
            VexPrimaryButton(
                text = "Generate new recovery code",
                onClick = viewModel::onGenerateNewCode,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
