package tech.auricvex.vexlock.feature.vault.home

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
import tech.auricvex.vexlock.feature.vault.VaultFakeData
import javax.inject.Inject

/** Filter chips on the vault home screen (screen 02). */
enum class VaultFilter(
    val label: String,
) {
    ALL("All"),
    LOGINS("Logins"),
    CARDS("Cards"),
    NOTES("Notes"),
    PASSKEYS("Passkeys"),
}

/**
 * Vault home state (screen 02; screen 06 is this same state with an
 * empty item list). Fake data only: the demo vault, offline by default
 * so the offline banner shows, and a fake 30-second TOTP step that the
 * screen ticks once a second with a LaunchedEffect — no real TOTP.
 */
data class VaultHomeUiState(
    val items: List<VaultItem> = VaultFakeData.fakeVaultItems,
    val query: String = "",
    val selectedFilter: VaultFilter = VaultFilter.ALL,
    val isOffline: Boolean = true,
    val showAutofillBanner: Boolean = true,
    val showSetupBanner: Boolean = true,
    val totpSecondsRemaining: Int = 24,
    val copiedMessage: String? = null,
) {
    /** True when the vault itself holds no items (screen 06 empty state). */
    val isEmpty: Boolean get() = items.isEmpty()

    /** Items matching the search query and the selected filter chip. */
    val filteredItems: List<VaultItem>
        get() =
            items.filter { item ->
                matchesFilter(item) && matchesQuery(item)
            }

    /** Favourite items, shown in the Favourites section. */
    val favouriteItems: List<VaultItem> get() = items.filter { it.favourite }

    private fun matchesFilter(item: VaultItem): Boolean =
        when (selectedFilter) {
            VaultFilter.ALL -> true
            VaultFilter.LOGINS -> item is LoginItem
            VaultFilter.CARDS -> item is CardItem
            VaultFilter.NOTES -> item is SecureNoteItem
            VaultFilter.PASSKEYS -> (item as? LoginItem)?.passkey != null
        }

    private fun matchesQuery(item: VaultItem): Boolean {
        if (query.isBlank()) return true
        val haystack =
            when (item) {
                is LoginItem -> listOf(item.title, item.username, item.url)
                is CardItem -> listOf(item.title, item.cardholderName, item.cardNumber)
                is SecureNoteItem -> listOf(item.title, item.body)
            }
        return haystack.any { it.contains(query, ignoreCase = true) }
    }
}

@HiltViewModel
class VaultHomeViewModel
    @Inject
    constructor() : ViewModel() {
        private val _uiState = MutableStateFlow(VaultHomeUiState())
        val uiState: StateFlow<VaultHomeUiState> = _uiState.asStateFlow()

        fun onQueryChange(query: String) {
            _uiState.update { it.copy(query = query) }
        }

        fun onFilterSelected(filter: VaultFilter) {
            _uiState.update { it.copy(selectedFilter = filter) }
        }

        /** One fake TOTP second: counts down to 0, then wraps to a new 30-second step. */
        fun onTotpTick() {
            _uiState.update {
                it.copy(totpSecondsRemaining = if (it.totpSecondsRemaining <= 1) 30 else it.totpSecondsRemaining - 1)
            }
        }

        fun onToggleFavourite(itemId: String) {
            _uiState.update { state ->
                state.copy(items = state.items.map { if (it.itemId == itemId) it.withToggledFavourite() else it })
            }
        }

        fun onCopyItem() {
            _uiState.update { it.copy(copiedMessage = "Copied to clipboard") }
        }

        fun onDismissCopied() {
            _uiState.update { it.copy(copiedMessage = null) }
        }

        fun onDismissAutofillBanner() {
            _uiState.update { it.copy(showAutofillBanner = false) }
        }

        fun onDismissSetupBanner() {
            _uiState.update { it.copy(showSetupBanner = false) }
        }
    }

private fun VaultItem.withToggledFavourite(): VaultItem =
    when (this) {
        is LoginItem -> copy(favourite = !favourite)
        is CardItem -> copy(favourite = !favourite)
        is SecureNoteItem -> copy(favourite = !favourite)
    }
