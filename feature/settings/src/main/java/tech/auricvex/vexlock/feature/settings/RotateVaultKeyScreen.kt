package tech.auricvex.vexlock.feature.settings

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.EnhancedEncryption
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

/** Screen 21, Rotate Vault Key. Copy per spec §5.4 / Stitch screen 21. */
@Suppress("ktlint:standard:function-naming")
@Composable
fun RotateVaultKeyScreen(
    onNavigate: (String) -> Unit,
    onNavigateUp: () -> Unit,
    viewModel: RotateVaultKeyViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    VexLockScaffold(title = "Rotate vault key", onNavigateUp = onNavigateUp) {
        Text(
            text = "Re-encrypt your entire vault",
            style = MaterialTheme.typography.titleLarge,
        )
        Text(
            text = "Generates a brand-new encryption key for all ${state.itemCount} items.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        WarningCard(
            title = "Other devices need to unlock once",
            text =
                "Other devices will ask for your master password once, and fingerprint needs " +
                    "to be set up again on each device.",
            tone = WarningTone.Warning,
        )
        SettingsSectionTitle(text = "What happens to your backups")
        SettingsRow(
            title = "All ${state.itemCount} items are re-encrypted with your new key",
            onClick = null,
            icon = Icons.Filled.EnhancedEncryption,
        )
        SettingsRow(
            title =
                "Old encrypted cloud snapshots are invalidated. " +
                    "An already-downloaded copy with its key can still be opened.",
            onClick = null,
            icon = Icons.Filled.CloudSync,
        )
        VexPrimaryButton(
            text = "Continue",
            onClick = { onNavigate(SettingsDestinations.ROTATE_VAULT_KEY_CODE_CHOICE) },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
