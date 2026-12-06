package tech.auricvex.vexlock.feature.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import tech.auricvex.vexlock.core.ui.components.VexLockScaffold
import tech.auricvex.vexlock.core.ui.components.VexPrimaryButton
import tech.auricvex.vexlock.core.ui.components.VexSecondaryButton
import tech.auricvex.vexlock.core.ui.theme.LocalVexLockSemanticColors

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so these are suppressed, not renamed.

/** Screen 33, Sync Conflict Merge: per-item mine/server pick. */
@Suppress("ktlint:standard:function-naming")
@Composable
fun SyncConflictMergeScreen(
    onNavigateUp: () -> Unit,
    viewModel: SyncConflictMergeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val semanticColors = LocalVexLockSemanticColors.current
    VexLockScaffold(title = "Manual merge", onNavigateUp = onNavigateUp) {
        Text(
            text = "Choose which copy to keep for each item — nothing is overwritten silently.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        state.items.forEach { item ->
            MergeItemCard(
                item = item,
                onSelectSide = { side -> viewModel.onSelectSide(item.itemId, side) },
            )
        }
        VexPrimaryButton(
            text = "Use selected copy",
            onClick = viewModel::onUseSelectedCopy,
            modifier = Modifier.fillMaxWidth(),
        )
        VexSecondaryButton(
            text = "Cancel",
            onClick = onNavigateUp,
            modifier = Modifier.fillMaxWidth(),
        )
        if (state.merged) {
            Text(
                text = "Merged copy saved. Sync resumed.",
                style = MaterialTheme.typography.bodyMedium,
                color = semanticColors.success,
            )
        }
    }
}

@Suppress("ktlint:standard:function-naming")
@Composable
private fun MergeItemCard(
    item: MergeItemUi,
    onSelectSide: (MergeSide) -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(text = item.title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = item.subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            MergeSideRow(
                label = "Mine",
                detail = item.mineText,
                selected = item.selected == MergeSide.MINE,
                onClick = { onSelectSide(MergeSide.MINE) },
            )
            MergeSideRow(
                label = "Server",
                detail = item.serverText,
                selected = item.selected == MergeSide.SERVER,
                onClick = { onSelectSide(MergeSide.SERVER) },
            )
        }
    }
}

@Suppress("ktlint:standard:function-naming")
@Composable
private fun MergeSideRow(
    label: String,
    detail: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = detail,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
