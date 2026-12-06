package tech.auricvex.vexlock.feature.vault.edit

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import tech.auricvex.vexlock.core.model.CardItem
import tech.auricvex.vexlock.feature.vault.VaultDestinations
import tech.auricvex.vexlock.feature.vault.VaultFakeData
import tech.auricvex.vexlock.feature.vault.form.CardField
import tech.auricvex.vexlock.feature.vault.form.CardFormEvents
import tech.auricvex.vexlock.feature.vault.form.CardFormState
import tech.auricvex.vexlock.feature.vault.form.copyField
import tech.auricvex.vexlock.feature.vault.form.toCardFormState
import javax.inject.Inject

/**
 * Edit Card state (screen 39): the Add Card form prefilled from the
 * fake vault item with the `id` route argument. `found` is false for
 * an unknown id or an id that is not a card.
 */
data class EditCardUiState(
    val form: CardFormState = CardFormState(),
    val saved: Boolean = false,
    val deleted: Boolean = false,
    val found: Boolean = true,
)

@HiltViewModel
class EditCardViewModel
    @Inject
    constructor(
        savedStateHandle: SavedStateHandle,
    ) : ViewModel(),
        CardFormEvents {
        private val itemId: String? = savedStateHandle[VaultDestinations.ITEM_ID_ARG]
        private val item: CardItem? =
            VaultFakeData.fakeVaultItems.filterIsInstance<CardItem>().find { it.itemId == itemId }

        private val _uiState =
            MutableStateFlow(
                EditCardUiState(
                    form = item?.toCardFormState() ?: CardFormState(),
                    found = item != null,
                ),
            )
        val uiState: StateFlow<EditCardUiState> = _uiState.asStateFlow()

        override fun onFieldChange(
            field: CardField,
            value: String,
        ) {
            _uiState.update { state -> state.copy(form = state.form.copyField(field, value)) }
        }

        override fun onToggleFavourite() {
            _uiState.update { state -> state.copy(form = state.form.copy(favourite = !state.form.favourite)) }
        }

        override fun onToggleCvvVisibility() {
            _uiState.update { state -> state.copy(form = state.form.copy(cvvVisible = !state.form.cvvVisible)) }
        }

        /** Fake save: succeeds once a title is entered, then the screen navigates up. */
        fun onSave() {
            _uiState.update { state ->
                state.copy(saved = state.form.title.isNotBlank())
            }
        }

        /** Fake delete: the screen navigates up once this is set. */
        fun onDelete() {
            _uiState.update { it.copy(deleted = true) }
        }
    }
