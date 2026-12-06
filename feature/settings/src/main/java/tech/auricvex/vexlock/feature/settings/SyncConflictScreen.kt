package tech.auricvex.vexlock.feature.settings

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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

/** Screen 31, Sync Conflict: keep mine / keep server / merge manually. */
@Suppress("ktlint:standard:function-naming")
@Composable
fun SyncConflictScreen(
    onNavigate: (String) -> Unit,
    onNavigateUp: () -> Unit,
    viewModel: SyncConflictViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val semanticColors = LocalVexLockSemanticColors.current
    VexLockScaffold(title = "Sync paused", onNavigateUp = onNavigateUp) {
        Text(
            text = "Vault conflict",
            style = MaterialTheme.typography.titleLarge,
        )
        Text(
            text = "This vault changed on another device. Choose which copy to keep — nothing is overwritten silently.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        SelectionCard(
            title = "Keep mine",
            subtitle = "This phone · 7 items · Edited 2 min ago on Pixel 9 Pro",
            selected = state.choice == ConflictChoice.MINE,
            onClick = { viewModel.onSelectChoice(ConflictChoice.MINE) },
        )
        SelectionCard(
            title = "Keep server copy",
            subtitle = "Synced · 8 items · Edited 14 min ago on Galaxy Tab S9",
            selected = state.choice == ConflictChoice.SERVER,
            onClick = { viewModel.onSelectChoice(ConflictChoice.SERVER) },
        )
        VexPrimaryButton(
            text = "Use selected copy",
            onClick = viewModel::onUseSelectedCopy,
            modifier = Modifier.fillMaxWidth(),
        )
        TextButton(
            onClick = { onNavigate(SettingsDestinations.SYNC_CONFLICT_MERGE) },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = "Merge manually",
                color = MaterialTheme.colorScheme.primary,
            )
        }
        if (state.resolved) {
            Text(
                text = "Sync resumed.",
                style = MaterialTheme.typography.bodyMedium,
                color = semanticColors.success,
            )
        }
    }
}
