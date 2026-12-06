package tech.auricvex.vexlock.feature.vault.edit

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import tech.auricvex.vexlock.core.model.SecureNoteItem
import tech.auricvex.vexlock.feature.vault.VaultDestinations
import tech.auricvex.vexlock.feature.vault.VaultFakeData
import tech.auricvex.vexlock.feature.vault.form.NoteField
import tech.auricvex.vexlock.feature.vault.form.NoteFormEvents
import tech.auricvex.vexlock.feature.vault.form.NoteFormState
import tech.auricvex.vexlock.feature.vault.form.copyField
import tech.auricvex.vexlock.feature.vault.form.toNoteFormState
import javax.inject.Inject

/**
 * Edit Secure Note state (screen 40): the Add Secure Note form
 * prefilled from the fake vault item with the `id` route argument.
 * `found` is false for an unknown id or an id that is not a note.
 */
data class EditNoteUiState(
    val form: NoteFormState = NoteFormState(),
    val saved: Boolean = false,
    val deleted: Boolean = false,
    val found: Boolean = true,
)

@HiltViewModel
class EditNoteViewModel
    @Inject
    constructor(
        savedStateHandle: SavedStateHandle,
    ) : ViewModel(),
        NoteFormEvents {
        private val itemId: String? = savedStateHandle[VaultDestinations.ITEM_ID_ARG]
        private val item: SecureNoteItem? =
            VaultFakeData.fakeVaultItems.filterIsInstance<SecureNoteItem>().find { it.itemId == itemId }

        private val _uiState =
            MutableStateFlow(
                EditNoteUiState(
                    form = item?.toNoteFormState() ?: NoteFormState(),
                    found = item != null,
                ),
            )
        val uiState: StateFlow<EditNoteUiState> = _uiState.asStateFlow()

        override fun onFieldChange(
            field: NoteField,
            value: String,
        ) {
            _uiState.update { state -> state.copy(form = state.form.copyField(field, value)) }
        }

        override fun onToggleFavourite() {
            _uiState.update { state -> state.copy(form = state.form.copy(favourite = !state.form.favourite)) }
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
