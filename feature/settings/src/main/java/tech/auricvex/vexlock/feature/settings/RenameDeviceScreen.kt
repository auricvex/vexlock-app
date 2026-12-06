package tech.auricvex.vexlock.feature.settings

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.TabletMac
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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

/** Screen 37, Rename Device. */
@Suppress("ktlint:standard:function-naming")
@Composable
fun RenameDeviceScreen(
    onNavigateUp: () -> Unit,
    viewModel: RenameDeviceViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val semanticColors = LocalVexLockSemanticColors.current
    VexLockScaffold(title = "Rename device", onNavigateUp = onNavigateUp) {
        Text(
            text = "Rename this device. The new name is shown on your other devices.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        SettingsRow(
            title = state.device.name,
            subtitle = "Last synced 3 days ago",
            onClick = null,
            icon = Icons.Filled.TabletMac,
        )
        OutlinedTextField(
            value = state.deviceName,
            onValueChange = viewModel::onDeviceNameChange,
            label = { Text("Device name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        VexPrimaryButton(
            text = "Save",
            onClick = viewModel::onSave,
            enabled = state.canSave,
        )
        VexSecondaryButton(text = "Cancel", onClick = onNavigateUp)
        if (state.renamed) {
            Text(
                text = "Device renamed",
                style = MaterialTheme.typography.bodyMedium,
                color = semanticColors.success,
            )
        }
    }
}
