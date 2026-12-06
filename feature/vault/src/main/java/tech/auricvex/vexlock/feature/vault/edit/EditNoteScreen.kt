package tech.auricvex.vexlock.feature.vault.edit

import androidx.compose.foundation.layout.fillMaxWidth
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
import tech.auricvex.vexlock.core.ui.components.VexTopBarNavigation
import tech.auricvex.vexlock.feature.vault.components.FavouriteLabel
import tech.auricvex.vexlock.feature.vault.components.FavouriteStarButton
import tech.auricvex.vexlock.feature.vault.components.NoteFormContent
import tech.auricvex.vexlock.feature.vault.components.SaveCheckButton
import tech.auricvex.vexlock.feature.vault.components.SavedMessage

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so these are suppressed, not renamed.

/** Edit Secure Note (screen 40): the Add Secure Note form prefilled from the item. */
@Suppress("ktlint:standard:function-naming")
@Composable
fun EditNoteScreen(
    onNavigateUp: () -> Unit,
    viewModel: EditNoteViewModel = hiltViewModel(),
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
        title = "Edit note",
        onNavigateUp = onNavigateUp,
        navigation = VexTopBarNavigation.CLOSE,
        actions = {
            SaveCheckButton(
                onClick = viewModel::onSave,
                contentDescription = "Save changes",
            )
            FavouriteLabel(favourite = state.form.favourite)
            FavouriteStarButton(
                favourite = state.form.favourite,
                onToggle = viewModel::onToggleFavourite,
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
        NoteFormContent(
            formState = state.form,
            events = viewModel,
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
