package tech.auricvex.vexlock.feature.settings

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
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

/** Screen 29, CSV Import: Chrome / Bitwarden, bad rows skipped + counted. */
@Suppress("ktlint:standard:function-naming")
@Composable
fun CsvImportScreen(
    onNavigateUp: () -> Unit,
    viewModel: CsvImportViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val semanticColors = LocalVexLockSemanticColors.current
    VexLockScaffold(title = "Import from CSV", onNavigateUp = onNavigateUp) {
        SettingsRow(
            title = "CSV file",
            subtitle = state.fileName,
            onClick = null,
            icon = Icons.Filled.AttachFile,
        )
        Text(
            text = "Tap to choose a different file",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        SettingsSectionTitle(text = "Format")
        SelectionCard(
            title = "Chrome CSV",
            subtitle = "Standard export from Google Chrome or Chromium",
            selected = state.format == CsvFormat.CHROME,
            onClick = { viewModel.onSelectFormat(CsvFormat.CHROME) },
        )
        SelectionCard(
            title = "Bitwarden CSV",
            subtitle = "Includes notes, and 2FA setup keys",
            selected = state.format == CsvFormat.BITWARDEN,
            onClick = { viewModel.onSelectFormat(CsvFormat.BITWARDEN) },
        )
        InfoCard(
            text = "Bad rows are skipped and counted. Nothing is imported until you confirm.",
        )
        VexPrimaryButton(
            text = "Review import",
            onClick = viewModel::onReviewImport,
            modifier = Modifier.fillMaxWidth(),
        )
        if (state.reviewed) {
            Text(
                text =
                    "${state.importableRows} logins ready to import · " +
                        "${state.badRows} bad rows skipped",
                style = MaterialTheme.typography.bodyMedium,
                color = semanticColors.success,
            )
        }
    }
}
