package tech.auricvex.vexlock.feature.vault.add

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import tech.auricvex.vexlock.feature.vault.VaultFakeData
import tech.auricvex.vexlock.feature.vault.form.LoginField
import tech.auricvex.vexlock.feature.vault.form.LoginFormEvents
import tech.auricvex.vexlock.feature.vault.form.LoginFormState
import tech.auricvex.vexlock.feature.vault.form.copyField
import javax.inject.Inject

/** Add Login state (screen 07). Fake data only; nothing is stored yet. */
data class AddLoginUiState(
    val form: LoginFormState = LoginFormState(),
    val saved: Boolean = false,
)

@HiltViewModel
class AddLoginViewModel
    @Inject
    constructor() :
    ViewModel(),
        LoginFormEvents {
        private val _uiState = MutableStateFlow(AddLoginUiState())
        val uiState: StateFlow<AddLoginUiState> = _uiState.asStateFlow()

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
    }
