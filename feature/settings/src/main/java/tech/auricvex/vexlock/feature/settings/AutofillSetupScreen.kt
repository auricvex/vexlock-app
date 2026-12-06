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
import tech.auricvex.vexlock.core.ui.components.VexPillButton
import tech.auricvex.vexlock.core.ui.components.VexPrimaryButton
import tech.auricvex.vexlock.core.ui.theme.LocalVexLockSemanticColors

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so these are suppressed, not renamed.

/** Screen 09, Autofill Setup: system + Chrome steps. */
@Suppress("ktlint:standard:function-naming")
@Composable
fun AutofillSetupScreen(
    onNavigateUp: () -> Unit,
    viewModel: AutofillSetupViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    VexLockScaffold(title = "Autofill setup", onNavigateUp = onNavigateUp) {
        Text(
            text = "Fill passwords automatically",
            style = MaterialTheme.typography.titleLarge,
        )
        Text(
            text = "Turn on both steps below so VexLock can offer your logins and 2FA codes in apps and Chrome.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        AutofillStepRow(
            stepNumber = 1,
            title = "Set VexLock as autofill",
            subtitle = "System Settings → Passwords",
            done = state.systemStepDone,
            onActionClick = null,
        )
        AutofillStepRow(
            stepNumber = 2,
            title = "Turn it on in Chrome",
            subtitle = "Chrome Settings → Autofill services",
            done = state.chromeStepDone,
            onActionClick = viewModel::onChromeStepOpened,
        )
        InfoCard(
            text = "Your vault stays locked until you tap a login prompt and confirm with your fingerprint.",
        )
        VexPrimaryButton(
            text = "Done",
            onClick = onNavigateUp,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Suppress("ktlint:standard:function-naming")
@Composable
private fun AutofillStepRow(
    stepNumber: Int,
    title: String,
    subtitle: String,
    done: Boolean,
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
            if (done) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = semanticColors.success,
                )
            } else {
                Text(
                    text = stepNumber.toString(),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (done) {
                Text(
                    text = "Done",
                    style = MaterialTheme.typography.labelLarge,
                    color = semanticColors.success,
                )
            } else if (onActionClick != null) {
                VexPillButton(text = "Open", onClick = onActionClick)
            }
        }
    }
}
