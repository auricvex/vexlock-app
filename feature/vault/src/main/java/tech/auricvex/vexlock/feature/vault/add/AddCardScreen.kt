package tech.auricvex.vexlock.feature.vault.add

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import kotlinx.coroutines.delay
import tech.auricvex.vexlock.core.ui.components.VexLockScaffold
import tech.auricvex.vexlock.core.ui.components.VexPrimaryButton
import tech.auricvex.vexlock.feature.vault.components.CardFormContent
import tech.auricvex.vexlock.feature.vault.components.FavouriteStarButton
import tech.auricvex.vexlock.feature.vault.components.SavedMessage

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so these are suppressed, not renamed.

/** Add Card (screen 25). */
@Suppress("ktlint:standard:function-naming")
@Composable
fun AddCardScreen(
    onNavigateUp: () -> Unit,
    viewModel: AddCardViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(state.saved) {
        if (state.saved) {
            delay(1200)
            onNavigateUp()
        }
    }

    VexLockScaffold(
        title = "New card",
        onNavigateUp = onNavigateUp,
        actions = {
            IconButton(onClick = viewModel::onSave) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = "Save card",
                )
            }
            FavouriteStarButton(
                favourite = state.form.favourite,
                onToggle = viewModel::onToggleFavourite,
            )
        },
    ) {
        CardFormContent(
            formState = state.form,
            events = viewModel,
        )
        VexPrimaryButton(
            text = "Save card",
            onClick = viewModel::onSave,
            modifier = Modifier.fillMaxWidth(),
        )
        if (state.saved) {
            SavedMessage(text = "Card saved to vault")
        }
    }
}
