package tech.auricvex.vexlock.feature.vault.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import tech.auricvex.vexlock.core.model.CardItem
import tech.auricvex.vexlock.core.model.LoginItem
import tech.auricvex.vexlock.core.model.SecureNoteItem
import tech.auricvex.vexlock.core.model.VaultItem
import tech.auricvex.vexlock.feature.vault.VaultDestinations
import tech.auricvex.vexlock.feature.vault.VaultFakeData
import javax.inject.Inject

/**
 * Item detail state (screen 03). The item is looked up from the fake
 * vault by the `id` route argument; `item` is null for an unknown id.
 * The TOTP code is fake display data (Stitch 03) shown only for a
 * login that has a TOTP secret; the screen ticks the countdown.
 */
data class ItemDetailUiState(
    val item: VaultItem? = null,
    val totpCode: String = VaultFakeData.FAKE_TOTP_CODE,
    val nextTotpCode: String = VaultFakeData.FAKE_NEXT_TOTP_CODE,
    val totpSecondsRemaining: Int = 24,
    val passwordVisible: Boolean = false,
    val copiedMessage: String? = null,
    val deleted: Boolean = false,
    val addedChangedText: String = VaultFakeData.FAKE_ADDED_CHANGED_TEXT,
) {
    /** True when the item is a login with a TOTP secret. */
    val hasTotp: Boolean get() = (item as? LoginItem)?.totpSecret != null
}

@HiltViewModel
class ItemDetailViewModel
    @Inject
    constructor(
        savedStateHandle: SavedStateHandle,
    ) : ViewModel() {
        private val itemId: String? = savedStateHandle[VaultDestinations.ITEM_ID_ARG]

        private val _uiState =
            MutableStateFlow(
                ItemDetailUiState(
                    item = VaultFakeData.fakeVaultItems.find { it.itemId == itemId },
                ),
            )
        val uiState: StateFlow<ItemDetailUiState> = _uiState.asStateFlow()

        /** One fake TOTP second: counts down to 0, then wraps to a new 30-second step. */
        fun onTotpTick() {
            _uiState.update {
                it.copy(totpSecondsRemaining = if (it.totpSecondsRemaining <= 1) 30 else it.totpSecondsRemaining - 1)
            }
        }

        fun onTogglePasswordVisibility() {
            _uiState.update { it.copy(passwordVisible = !it.passwordVisible) }
        }

        fun onToggleFavourite() {
            _uiState.update { state ->
                state.copy(item = state.item?.withToggledFavourite())
            }
        }

        fun onCopy() {
            _uiState.update { it.copy(copiedMessage = "Copied to clipboard") }
        }

        /**
         * Fake website launch (Stitch 03 shows an open-in-new action
         * on the Website row): Phase 4 opens the item URL in Custom
         * Tabs. Phase 2 has no browser wiring, so this is a no-op
         * by design — never a copy.
         */
        fun onOpenWebsite() {
            Unit
        }

        fun onDismissCopied() {
            _uiState.update { it.copy(copiedMessage = null) }
        }

        fun onDelete() {
            _uiState.update { it.copy(deleted = true) }
        }
    }

private fun VaultItem.withToggledFavourite(): VaultItem =
    when (this) {
        is LoginItem -> copy(favourite = !favourite)
        is CardItem -> copy(favourite = !favourite)
        is SecureNoteItem -> copy(favourite = !favourite)
    }
