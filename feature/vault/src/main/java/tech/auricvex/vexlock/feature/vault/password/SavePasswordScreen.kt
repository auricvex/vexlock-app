package tech.auricvex.vexlock.feature.vault.password

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Key
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import tech.auricvex.vexlock.core.ui.theme.VexLockMonoTypography
import tech.auricvex.vexlock.feature.vault.components.SyncNoteRow

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so these are suppressed, not renamed.

/**
 * Save Password (screen 36). Credential Provider create-password flow
 * UI only — no provider wiring in Phase 2 (Phase 4). Saving or
 * cancelling dismisses the prompt.
 */
@Suppress("ktlint:standard:function-naming")
@Composable
fun SavePasswordScreen(
    onNavigateUp: () -> Unit,
    viewModel: SavePasswordViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(state.saved, state.cancelled) {
        if (state.saved || state.cancelled) {
            onNavigateUp()
        }
    }

    VexLockScaffold(
        title = "Autofill prompt",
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
                text = "Save password in VexLock",
                style = MaterialTheme.typography.headlineMedium,
            )
            PasswordInfoCard(state = state)
            SyncNoteRow(
                text = "Your password is encrypted in your vault and syncs with your logins.",
            )
            VexPrimaryButton(
                text = "Save password",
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

/** The password being saved: title, site, username, generated password. */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun PasswordInfoCard(state: SavePasswordUiState) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
            ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = state.title,
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = state.website,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "Username",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = state.username,
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                text = "Generated password",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = state.generatedPassword,
                style = VexLockMonoTypography.medium,
            )
        }
    }
}
