package tech.auricvex.vexlock.feature.vault.add

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import tech.auricvex.vexlock.feature.vault.form.NoteField
import tech.auricvex.vexlock.feature.vault.form.NoteFormEvents
import tech.auricvex.vexlock.feature.vault.form.NoteFormState
import tech.auricvex.vexlock.feature.vault.form.copyField
import javax.inject.Inject

/** Add Secure Note state (screen 26). Fake data only; nothing is stored yet. */
data class AddNoteUiState(
    val form: NoteFormState = NoteFormState(),
    val saved: Boolean = false,
)

@HiltViewModel
class AddNoteViewModel
    @Inject
    constructor() :
    ViewModel(),
        NoteFormEvents {
        private val _uiState = MutableStateFlow(AddNoteUiState())
        val uiState: StateFlow<AddNoteUiState> = _uiState.asStateFlow()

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
    }
