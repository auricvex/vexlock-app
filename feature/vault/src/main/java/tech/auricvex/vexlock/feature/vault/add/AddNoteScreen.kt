package tech.auricvex.vexlock.feature.vault.add

import androidx.compose.foundation.layout.fillMaxWidth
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

/** Add Secure Note (screen 26). */
@Suppress("ktlint:standard:function-naming")
@Composable
fun AddNoteScreen(
    onNavigateUp: () -> Unit,
    viewModel: AddNoteViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(state.saved) {
        if (state.saved) {
            delay(1200)
            onNavigateUp()
        }
    }

    VexLockScaffold(
        title = "New secure note",
        onNavigateUp = onNavigateUp,
        navigation = VexTopBarNavigation.CLOSE,
        actions = {
            SaveCheckButton(
                onClick = viewModel::onSave,
                contentDescription = "Save note",
            )
            FavouriteLabel(favourite = state.form.favourite)
            FavouriteStarButton(
                favourite = state.form.favourite,
                onToggle = viewModel::onToggleFavourite,
            )
        },
    ) {
        NoteFormContent(
            formState = state.form,
            events = viewModel,
        )
        VexPrimaryButton(
            text = "Save note",
            onClick = viewModel::onSave,
            modifier = Modifier.fillMaxWidth(),
        )
        if (state.saved) {
            SavedMessage(text = "Note saved to vault")
        }
    }
}
