package tech.auricvex.vexlock.feature.vault.edit

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import kotlinx.coroutines.delay
import tech.auricvex.vexlock.core.ui.components.VexLockScaffold
import tech.auricvex.vexlock.core.ui.components.VexPrimaryButton
import tech.auricvex.vexlock.feature.vault.VaultDestinations
import tech.auricvex.vexlock.feature.vault.components.FavouriteStarButton
import tech.auricvex.vexlock.feature.vault.components.LoginFormContent
import tech.auricvex.vexlock.feature.vault.components.SavedMessage

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so these are suppressed, not renamed.

/** Edit Login (screen 38): the Add Login form prefilled from the item. */
@Suppress("ktlint:standard:function-naming")
@Composable
fun EditLoginScreen(
    onNavigate: (String) -> Unit,
    onNavigateUp: () -> Unit,
    viewModel: EditLoginViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(state.saved) {
        if (state.saved) {
            delay(1200)
            onNavigateUp()
        }
    }
    LaunchedEffect(state.deleted) {
        if (state.deleted) {
            onNavigateUp()
        }
    }

    VexLockScaffold(
        title = "Edit login",
        onNavigateUp = onNavigateUp,
        actions = {
            EditLoginActions(
                state = state,
                viewModel = viewModel,
            )
        },
    ) {
        if (!state.found) {
            Text(
                text = "This item could not be found.",
                style = MaterialTheme.typography.bodyLarge,
            )
            return@VexLockScaffold
        }
        LoginFormContent(
            formState = state.form,
            events = viewModel,
            onOpenGenerator = { onNavigate(VaultDestinations.GENERATOR) },
        )
        VexPrimaryButton(
            text = "Save changes",
            onClick = viewModel::onSave,
            modifier = Modifier.fillMaxWidth(),
        )
        TextButton(
            onClick = viewModel::onDelete,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = "Delete this item",
                color = MaterialTheme.colorScheme.error,
            )
        }
        if (state.saved) {
            SavedMessage(text = "Changes saved")
        }
    }
}

/** Top-bar actions: save check, "Favourited" label, favourite star. */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun RowScope.EditLoginActions(
    state: EditLoginUiState,
    viewModel: EditLoginViewModel,
) {
    IconButton(onClick = viewModel::onSave) {
        Icon(
            imageVector = Icons.Filled.Check,
            contentDescription = "Save changes",
        )
    }
    if (state.form.favourite) {
        Text(
            text = "Favourited",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
        )
    }
    FavouriteStarButton(
        favourite = state.form.favourite,
        onToggle = viewModel::onToggleFavourite,
    )
}
