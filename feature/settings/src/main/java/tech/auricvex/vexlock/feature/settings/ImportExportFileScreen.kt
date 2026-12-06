package tech.auricvex.vexlock.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Key
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import tech.auricvex.vexlock.core.ui.theme.VexLockMonoTypography

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so these are suppressed, not renamed.

/** Screen 35, Import Export File: `.vexlock` picker (stubbed) + 24 words. */
@Suppress("ktlint:standard:function-naming")
@Composable
fun ImportExportFileScreen(
    onNavigateUp: () -> Unit,
    viewModel: ImportExportFileViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val semanticColors = LocalVexLockSemanticColors.current
    VexLockScaffold(title = "Import export file", onNavigateUp = onNavigateUp) {
        SettingsRow(
            title = "Backup file",
            subtitle = state.fileName,
            onClick = null,
            icon = Icons.Filled.Description,
        )
        Text(
            text = "Tap to choose a .vexlock file",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        SettingsSectionTitle(text = "24-word recovery code")
        ImportExportWordGrid(
            words = state.words,
            onWordChange = viewModel::onWordChange,
        )
        SettingsRow(
            title = "Only your 24-word recovery code opens this file.",
            onClick = null,
            icon = Icons.Filled.Key,
        )
        VexPrimaryButton(
            text = "Review import",
            onClick = viewModel::onReviewImport,
            modifier = Modifier.fillMaxWidth(),
        )
        if (state.reviewed) {
            Text(
                text = "${state.itemCount} items ready to import.",
                style = MaterialTheme.typography.bodyMedium,
                color = semanticColors.success,
            )
        }
    }
}

/** The 24-word recovery-code grid (2 columns x 12 rows) for screen 35. */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun ImportExportWordGrid(
    words: List<String>,
    onWordChange: (Int, String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        words.chunked(2).forEachIndexed { rowIndex, row ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                row.forEachIndexed { columnIndex, word ->
                    val index = rowIndex * 2 + columnIndex
                    OutlinedTextField(
                        value = word,
                        onValueChange = { onWordChange(index, it) },
                        label = {
                            Text(
                                text = (index + 1).toString().padStart(2, '0'),
                                style = VexLockMonoTypography.medium,
                            )
                        },
                        singleLine = true,
                        textStyle = VexLockMonoTypography.medium,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}
