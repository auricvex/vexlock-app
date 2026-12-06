package tech.auricvex.vexlock.feature.settings

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import tech.auricvex.vexlock.core.ui.components.VexLockScaffold
import tech.auricvex.vexlock.core.ui.components.VexPrimaryButton
import tech.auricvex.vexlock.core.ui.theme.LocalVexLockSemanticColors

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so these are suppressed, not renamed.

/** Screen 23, Vault Key · Done. */
@Suppress("ktlint:standard:function-naming")
@Composable
fun RotateVaultKeyDoneScreen(
    onNavigate: (String) -> Unit,
    viewModel: RotateVaultKeyDoneViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val semanticColors = LocalVexLockSemanticColors.current
    VexLockScaffold(title = "Vault key rotated") {
        Icon(
            imageVector = Icons.Filled.CheckCircle,
            contentDescription = null,
            tint = semanticColors.success,
            modifier = Modifier.size(64.dp),
        )
        Text(
            text = "Vault key rotated",
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            text = "All ${state.itemCount} items have been re-encrypted with your new key and synced safely.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        VexPrimaryButton(
            text = "Back to settings",
            onClick = { onNavigate(SettingsDestinations.SETTINGS) },
        )
    }
}
