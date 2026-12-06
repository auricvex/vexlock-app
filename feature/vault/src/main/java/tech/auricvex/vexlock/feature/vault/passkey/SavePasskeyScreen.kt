package tech.auricvex.vexlock.feature.vault.passkey

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Key
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import tech.auricvex.vexlock.core.ui.components.VexLockScaffold
import tech.auricvex.vexlock.core.ui.components.VexTopBarNavigation
import tech.auricvex.vexlock.core.ui.components.VexPrimaryButton
import tech.auricvex.vexlock.core.ui.components.VexSecondaryButton
import tech.auricvex.vexlock.feature.vault.components.SyncNoteRow

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so these are suppressed, not renamed.

/**
 * Save Passkey (screen 27). Credential Provider create-passkey flow
 * UI only — no provider wiring in Phase 2 (Phase 4). Saving or
 * cancelling dismisses the prompt.
 */
@Suppress("ktlint:standard:function-naming")
@Composable
fun SavePasskeyScreen(
    onNavigateUp: () -> Unit,
    viewModel: SavePasskeyViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(state.saved, state.cancelled) {
        if (state.saved || state.cancelled) {
            onNavigateUp()
        }
    }

    VexLockScaffold(
        title = "Passkey prompt",
        onNavigateUp = onNavigateUp,
        navigation = VexTopBarNavigation.CLOSE,
        actions = { Spacer(modifier = Modifier.size(40.dp)) },
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.Key,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = "Save passkey in VexLock",
                style = MaterialTheme.typography.headlineMedium,
            )
            PasskeyInfoCard(state = state)
            SyncNoteRow(
                text = "Your passkey is encrypted in your vault and syncs with your logins.",
            )
            VexPrimaryButton(
                text = "Save passkey",
                onClick = viewModel::onSave,
                modifier = Modifier.fillMaxWidth(),
            )
            VexSecondaryButton(
                text = "Cancel",
                onClick = viewModel::onCancel,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/** The passkey being saved: code icon tile, title, relying party, username. */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun PasskeyInfoCard(state: SavePasskeyUiState) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
            ),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                modifier = Modifier.size(48.dp),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Code,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = state.title,
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = "Passkey for ${state.rpId}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = state.username,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
