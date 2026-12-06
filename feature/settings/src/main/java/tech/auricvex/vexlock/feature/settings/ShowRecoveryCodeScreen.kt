package tech.auricvex.vexlock.feature.settings

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.QrCode2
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
import tech.auricvex.vexlock.core.ui.components.WordGrid
import tech.auricvex.vexlock.core.ui.theme.LocalVexLockSemanticColors

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so these are suppressed, not renamed.

/** Screen 17, Show My Code: the 24-word recovery code. */
@Suppress("ktlint:standard:function-naming")
@Composable
fun ShowRecoveryCodeScreen(
    onNavigate: (String) -> Unit,
    onNavigateUp: () -> Unit,
    viewModel: ShowRecoveryCodeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val semanticColors = LocalVexLockSemanticColors.current
    VexLockScaffold(title = "My recovery code", onNavigateUp = onNavigateUp) {
        Text(
            text = "Keep these 24 words private. Anyone with this code can restore your vault.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        WordGrid(words = state.words.numbered())
        VexPrimaryButton(
            text = "Show as encrypted QR",
            onClick = { onNavigate(SettingsDestinations.ENCRYPTED_QR) },
            modifier = Modifier.fillMaxWidth(),
            icon = Icons.Filled.QrCode2,
        )
        VexSecondaryButton(
            text = "Copy recovery code",
            onClick = viewModel::onCopyCode,
            modifier = Modifier.fillMaxWidth(),
            icon = Icons.Filled.ContentCopy,
        )
        VexSecondaryButton(
            text = "Rotate recovery code",
            onClick = { onNavigate(SettingsDestinations.ROTATE_RECOVERY_CODE) },
            modifier = Modifier.fillMaxWidth(),
        )
        if (state.copied) {
            Text(
                text = "Recovery code copied",
                style = MaterialTheme.typography.bodyMedium,
                color = semanticColors.success,
            )
        }
    }
}
