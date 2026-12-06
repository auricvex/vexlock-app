package tech.auricvex.vexlock.feature.settings

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import tech.auricvex.vexlock.core.ui.components.VexLockScaffold
import tech.auricvex.vexlock.core.ui.theme.LocalVexLockSemanticColors

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so these are suppressed, not renamed.

/** Screen 28, Export & Import. */
@Suppress("ktlint:standard:function-naming")
@Composable
fun ExportImportScreen(
    onNavigate: (String) -> Unit,
    onNavigateUp: () -> Unit,
    viewModel: ExportImportViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val semanticColors = LocalVexLockSemanticColors.current
    VexLockScaffold(title = "Export & import", onNavigateUp = onNavigateUp) {
        SettingsSectionTitle(text = "Export my vault")
        Text(
            text = "Save a full backup of your logins, cards, passkeys, and secure notes.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        SettingsRow(
            title = "Export encrypted file",
            subtitle = "Save an encrypted backup of your vault",
            onClick = viewModel::onExport,
            icon = Icons.Filled.FileUpload,
        )
        SettingsRow(
            title = "Only your 24-word recovery code opens this file",
            onClick = null,
            icon = Icons.Filled.Key,
        )
        if (state.exported) {
            Text(
                text = "Encrypted export ready.",
                style = MaterialTheme.typography.bodyMedium,
                color = semanticColors.success,
            )
        }
        SettingsSectionTitle(text = "Import")
        Text(
            text = "Bring in items from a VexLock backup or another password manager.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        SettingsRow(
            title = "Import from an export file",
            subtitle = "Restore from a .vexlock backup",
            onClick = { onNavigate(SettingsDestinations.IMPORT_EXPORT_FILE) },
            icon = Icons.Filled.FileDownload,
        )
        SettingsRow(
            title = "Import from CSV",
            subtitle = "Chrome or Bitwarden export",
            onClick = { onNavigate(SettingsDestinations.CSV_IMPORT) },
            icon = Icons.Filled.TableChart,
        )
    }
}
