package tech.auricvex.vexlock.feature.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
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
import tech.auricvex.vexlock.core.ui.components.VexLockScaffold
import tech.auricvex.vexlock.core.ui.components.VexSecondaryButton
import tech.auricvex.vexlock.core.ui.theme.LocalVexLockSemanticColors

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so these are suppressed, not renamed.

/** Screen 14, Secure My Vault: 4 steps, 2 of 4 complete in the demo. */
@Suppress("ktlint:standard:function-naming")
@Composable
fun SecurityChecklistScreen(
    onNavigate: (String) -> Unit,
    onNavigateUp: () -> Unit,
    viewModel: SecurityChecklistViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    VexLockScaffold(title = "Secure my vault", onNavigateUp = onNavigateUp) {
        Text(
            text = "4 steps to full protection",
            style = MaterialTheme.typography.titleLarge,
        )
        Text(
            text = "${state.completedCount} of 4 complete. Finish the rest at your own pace.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        state.steps.forEach { step ->
            SecurityStepRow(
                step = step,
                onActionClick =
                    when (step.actionLabel) {
                        "Review" -> {
                            { onNavigate(SettingsDestinations.SHOW_RECOVERY_CODE) }
                        }
                        "Pair" -> {
                            { onNavigate(SettingsDestinations.PAIRING_QR) }
                        }
                        else -> null
                    },
            )
        }
    }
}

@Suppress("ktlint:standard:function-naming")
@Composable
private fun SecurityStepRow(
    step: SecurityStep,
    onActionClick: (() -> Unit)?,
) {
    val semanticColors = LocalVexLockSemanticColors.current
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            if (step.done) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = semanticColors.success,
                )
            } else {
                Text(
                    text = step.number.toString(),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = step.title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = step.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (step.done) {
                Text(
                    text = "Done",
                    style = MaterialTheme.typography.labelLarge,
                    color = semanticColors.success,
                )
            } else if (step.actionLabel != null && onActionClick != null) {
                VexSecondaryButton(text = step.actionLabel, onClick = onActionClick)
            }
        }
    }
}
