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

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so these are suppressed, not renamed.

/** Screen 22, Vault Key · Code Choice. */
@Suppress("ktlint:standard:function-naming")
@Composable
fun RotateVaultKeyCodeChoiceScreen(
    onNavigate: (String) -> Unit,
    onNavigateUp: () -> Unit,
    viewModel: RotateVaultKeyCodeChoiceViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    VexLockScaffold(title = "Recovery code", onNavigateUp = onNavigateUp) {
        Text(
            text = "Choose what happens to your recovery code",
            style = MaterialTheme.typography.titleLarge,
        )
        Text(
            text = "You can keep your existing 24 words or generate a fresh code along with the new vault key.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        SelectionCard(
            title = "Keep my current recovery code",
            subtitle = "Your existing 24 words and encrypted QR still work.",
            selected = state.choice == RecoveryCodeChoice.KEEP_CURRENT,
            onClick = { viewModel.onSelectChoice(RecoveryCodeChoice.KEEP_CURRENT) },
        )
        SelectionCard(
            title = "Also rotate my recovery code",
            subtitle = "Creates 24 new words and stops your old 24-word code from working.",
            selected = state.choice == RecoveryCodeChoice.ROTATE_TOO,
            onClick = { viewModel.onSelectChoice(RecoveryCodeChoice.ROTATE_TOO) },
        )
        VexPrimaryButton(
            text = "Rotate vault key now",
            onClick = { onNavigate(SettingsDestinations.ROTATE_VAULT_KEY_DONE) },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
