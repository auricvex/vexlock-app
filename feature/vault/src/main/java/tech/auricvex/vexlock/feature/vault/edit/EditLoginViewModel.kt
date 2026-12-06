package tech.auricvex.vexlock.feature.vault.edit

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import tech.auricvex.vexlock.core.model.LoginItem
import tech.auricvex.vexlock.feature.vault.VaultDestinations
import tech.auricvex.vexlock.feature.vault.VaultFakeData
import tech.auricvex.vexlock.feature.vault.form.LoginField
import tech.auricvex.vexlock.feature.vault.form.LoginFormEvents
import tech.auricvex.vexlock.feature.vault.form.LoginFormState
import tech.auricvex.vexlock.feature.vault.form.copyField
import tech.auricvex.vexlock.feature.vault.form.toLoginFormState
import javax.inject.Inject

/**
 * Edit Login state (screen 38): the Add Login form prefilled from the
 * fake vault item with the `id` route argument. `found` is false for
 * an unknown id or an id that is not a login.
 */
data class EditLoginUiState(
    val form: LoginFormState = LoginFormState(),
    val saved: Boolean = false,
    val deleted: Boolean = false,
    val found: Boolean = true,
)

@HiltViewModel
class EditLoginViewModel
    @Inject
    constructor(
        savedStateHandle: SavedStateHandle,
    ) : ViewModel(),
        LoginFormEvents {
        private val itemId: String? = savedStateHandle[VaultDestinations.ITEM_ID_ARG]
        private val item: LoginItem? =
            VaultFakeData.fakeVaultItems.filterIsInstance<LoginItem>().find { it.itemId == itemId }

        private val _uiState =
            MutableStateFlow(
                EditLoginUiState(
                    form = item?.toLoginFormState() ?: LoginFormState(),
                    found = item != null,
                ),
            )
        val uiState: StateFlow<EditLoginUiState> = _uiState.asStateFlow()

        override fun onFieldChange(
            field: LoginField,
            value: String,
        ) {
            _uiState.update { state -> state.copy(form = state.form.copyField(field, value)) }
        }

        override fun onToggleFavourite() {
            _uiState.update { state -> state.copy(form = state.form.copy(favourite = !state.form.favourite)) }
        }

        override fun onTogglePasswordVisibility() {
            _uiState.update { state ->
                state.copy(form = state.form.copy(passwordVisible = !state.form.passwordVisible))
            }
        }

        override fun onToggleTotpManualEntry() {
            _uiState.update { state ->
                state.copy(form = state.form.copy(showTotpManualEntry = !state.form.showTotpManualEntry))
            }
        }

        override fun onScanQrCode() {
            _uiState.update { state ->
                state.copy(
                    form =
                        state.form.copy(
                            totpSetupKey = VaultFakeData.FAKE_SCANNED_TOTP_KEY,
                            showTotpManualEntry = true,
                        ),
                )
            }
        }

        override fun onAddTotp() {
            _uiState.update { state ->
                val added = state.form.totpSetupKey.isNotBlank()
                state.copy(form = state.form.copy(totpAdded = added))
            }
        }

        /** Fake save: succeeds once a name is entered, then the screen navigates up. */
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
