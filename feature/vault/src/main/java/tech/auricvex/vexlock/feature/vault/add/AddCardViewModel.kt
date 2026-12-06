package tech.auricvex.vexlock.feature.vault.add

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import tech.auricvex.vexlock.feature.vault.form.CardField
import tech.auricvex.vexlock.feature.vault.form.CardFormEvents
import tech.auricvex.vexlock.feature.vault.form.CardFormState
import tech.auricvex.vexlock.feature.vault.form.copyField
import javax.inject.Inject

/**
 * Add Card state (screen 25). The form starts prefilled with the
 * Stitch 25 example card (Sapphire Visa) — the design's filled
 * example content, not vault data: the vault's Sapphire Visa ends in
 * 4821 per Stitch 02, while the design example ends in 8824.
 * Nothing is stored yet.
 */
data class AddCardUiState(
    val form: CardFormState =
        CardFormState(
            title = "Sapphire Visa",
            cardholderName = "Samira Patel",
            cardNumber = "4532  8910  4421  8824",
            expiry = "09 / 29",
            cvv = "842",
        ),
    val saved: Boolean = false,
)

@HiltViewModel
class AddCardViewModel
    @Inject
    constructor() :
    ViewModel(),
        CardFormEvents {
        private val _uiState = MutableStateFlow(AddCardUiState())
        val uiState: StateFlow<AddCardUiState> = _uiState.asStateFlow()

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
    }
