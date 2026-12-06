package tech.auricvex.vexlock.feature.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.TabletMac
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import tech.auricvex.vexlock.core.ui.components.VexDestructiveButton
import tech.auricvex.vexlock.core.ui.components.VexLockScaffold
import tech.auricvex.vexlock.core.ui.components.VexPillButton
import tech.auricvex.vexlock.core.ui.theme.LocalVexLockSemanticColors

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so these are suppressed, not renamed.

/** Screen 19, Devices & Sign Out. */
@Suppress("ktlint:standard:function-naming")
@Composable
fun DevicesScreen(
    onNavigate: (String) -> Unit,
    onNavigateUp: () -> Unit,
    viewModel: DevicesViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val semanticColors = LocalVexLockSemanticColors.current
    VexLockScaffold(title = "Devices & sign out", onNavigateUp = onNavigateUp) {
        Text(
            text = "Signed-in devices (${state.devices.size})",
            style = MaterialTheme.typography.titleLarge,
        )
        state.devices.forEach { row ->
            DeviceRow(
                row = row,
                onRename = { onNavigate(SettingsDestinations.renameDevice(row.device.deviceId)) },
                onSignOut = { viewModel.onSignOutDevice(row.device) },
            )
        }
        VexDestructiveButton(
            text = "Sign out everywhere",
            onClick = viewModel::onSignOutEverywhere,
            modifier = Modifier.fillMaxWidth(),
        )
        if (state.lastSignedOutName != null) {
            Text(
                text = "Device signed out",
                style = MaterialTheme.typography.bodyMedium,
                color = semanticColors.success,
            )
        }
        if (state.signOutEverywhereDone) {
            Text(
                text = "All other devices signed out.",
                style = MaterialTheme.typography.bodyMedium,
                color = semanticColors.success,
            )
        }
    }
}

@Suppress("ktlint:standard:function-naming")
@Composable
private fun DeviceRow(
    row: DeviceRowUi,
    onRename: () -> Unit,
    onSignOut: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector =
                        if (row.device.isCurrentDevice) {
                            Icons.Filled.Smartphone
                        } else {
                            Icons.Filled.TabletMac
                        },
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = row.device.name, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text =
                            if (row.signedOut) {
                                "Signed out"
                            } else {
                                row.statusText
                            },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
            ) {
                Spacer(modifier = Modifier.weight(1f))
                VexPillButton(text = "Rename", onClick = onRename)
                Spacer(modifier = Modifier.width(8.dp))
                if (!row.device.isCurrentDevice && !row.signedOut) {
                    VexPillButton(text = "Sign out", onClick = onSignOut, destructive = true)
                }
            }
        }
    }
}
