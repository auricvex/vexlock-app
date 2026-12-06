package tech.auricvex.vexlock.feature.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.TabletMac
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import tech.auricvex.vexlock.core.model.Device
import tech.auricvex.vexlock.core.ui.components.VexLockScaffold
import tech.auricvex.vexlock.core.ui.components.VexPrimaryButton
import tech.auricvex.vexlock.core.ui.components.VexSecondaryButton
import tech.auricvex.vexlock.core.ui.theme.LocalVexLockSemanticColors

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so these are suppressed, not renamed.

/**
 * Screen 37, Rename Device. The device row and the name field share one
 * card, as designed; Save and Cancel are full-width stacked buttons.
 * Save stays disabled (greyed) while the name is unchanged — that is
 * the intentional disabled state, not a stuck button.
 */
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
        RenameDeviceCard(
            device = state.device,
            deviceName = state.deviceName,
            onDeviceNameChange = viewModel::onDeviceNameChange,
        )
        VexPrimaryButton(
            text = "Save",
            onClick = viewModel::onSave,
            modifier = Modifier.fillMaxWidth(),
            enabled = state.canSave,
        )
        VexSecondaryButton(
            text = "Cancel",
            onClick = onNavigateUp,
            modifier = Modifier.fillMaxWidth(),
        )
        if (state.renamed) {
            Text(
                text = "Device renamed",
                style = MaterialTheme.typography.bodyMedium,
                color = semanticColors.success,
            )
        }
    }
}

/** Device row and name field in one card (screen 37). */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun RenameDeviceCard(
    device: Device,
    deviceName: String,
    onDeviceNameChange: (String) -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier =
                        Modifier
                            .size(40.dp)
                            .background(
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = RoundedCornerShape(12.dp),
                            ),
                ) {
                    Icon(
                        imageVector = Icons.Filled.TabletMac,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = device.name, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Last synced 3 days ago",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            RenameDeviceNameField(
                deviceName = deviceName,
                onDeviceNameChange = onDeviceNameChange,
            )
        }
    }
}

/** Uppercase label + name field (screen 37). */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun RenameDeviceNameField(
    deviceName: String,
    onDeviceNameChange: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = "DEVICE NAME",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedTextField(
            value = deviceName,
            onValueChange = onDeviceNameChange,
            singleLine = true,
            colors =
                OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                ),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
