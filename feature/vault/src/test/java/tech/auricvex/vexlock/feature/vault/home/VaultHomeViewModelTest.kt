package tech.auricvex.vexlock.feature.vault.home

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import tech.auricvex.vexlock.core.model.CardItem
import tech.auricvex.vexlock.core.model.LoginItem
import tech.auricvex.vexlock.core.model.SecureNoteItem

class VaultHomeViewModelTest {
    private val viewModel = VaultHomeViewModel()

    @Test
    fun initialState_listsTheSevenFakeItems() {
        val state = viewModel.uiState.value
        assertEquals(7, state.items.size)
        assertEquals(5, state.items.filterIsInstance<LoginItem>().size)
        assertEquals(1, state.items.filterIsInstance<CardItem>().size)
        assertEquals(1, state.items.filterIsInstance<SecureNoteItem>().size)
        assertFalse(state.isEmpty)
        assertEquals(listOf("GitHub", "Proton Mail"), state.favouriteItems.map { it.title })
    }

    @Test
    fun initialState_isOfflineWithBannersAndTotpCountdown() {
        val state = viewModel.uiState.value
        assertTrue(state.isOffline)
        assertTrue(state.showAutofillBanner)
        assertTrue(state.showSetupBanner)
        assertEquals(24, state.totpSecondsRemaining)
        assertNull(state.copiedMessage)
    }

    @Test
    fun search_filtersByTitleUsernameAndUrl() {
        viewModel.onQueryChange("github")
        assertEquals(
            listOf("GitHub"),
            viewModel.uiState.value.filteredItems
                .map { it.title },
        )

        // Stitch 02 gives Proton Mail and Linear the same username.
        viewModel.onQueryChange("sam@auricvex.dev")
        assertEquals(
            listOf("Proton Mail", "Linear"),
            viewModel.uiState.value.filteredItems
                .map { it.title },
        )

        viewModel.onQueryChange("zzz-no-such-item")
        assertTrue(
            viewModel.uiState.value.filteredItems
                .isEmpty(),
        )
    }

    @Test
    fun filter_chipsNarrowTheList() {
        viewModel.onFilterSelected(VaultFilter.LOGINS)
        assertEquals(5, viewModel.uiState.value.filteredItems.size)

        viewModel.onFilterSelected(VaultFilter.CARDS)
        assertEquals(
            listOf("Sapphire Visa"),
            viewModel.uiState.value.filteredItems
                .map { it.title },
        )

        viewModel.onFilterSelected(VaultFilter.NOTES)
        assertEquals(
            listOf("Home Wi-Fi & Router"),
            viewModel.uiState.value.filteredItems
                .map { it.title },
        )

        viewModel.onFilterSelected(VaultFilter.PASSKEYS)
        assertEquals(
            listOf("GitHub", "PayPal"),
            viewModel.uiState.value.filteredItems
                .map { it.title },
        )
    }

    @Test
    fun totpTick_countsDownAndWrapsToThirty() {
        repeat(23) { viewModel.onTotpTick() }
        assertEquals(1, viewModel.uiState.value.totpSecondsRemaining)
        viewModel.onTotpTick()
        assertEquals(30, viewModel.uiState.value.totpSecondsRemaining)
        viewModel.onTotpTick()
        assertEquals(29, viewModel.uiState.value.totpSecondsRemaining)
    }

    @Test
    fun toggleFavourite_updatesTheItem() {
        viewModel.onToggleFavourite("00000000-0000-0000-0000-000000000005")
        assertTrue(
            viewModel.uiState.value.favouriteItems
                .any { it.itemId == "00000000-0000-0000-0000-000000000005" },
        )

        viewModel.onToggleFavourite("00000000-0000-0000-0000-000000000002")
        assertFalse(
            viewModel.uiState.value.favouriteItems
                .any { it.itemId == "00000000-0000-0000-0000-000000000002" },
        )
    }

    @Test
    fun copy_showsAndDismissesTheCopiedMessage() {
        viewModel.onCopyItem()
        assertEquals("Copied to clipboard", viewModel.uiState.value.copiedMessage)
        viewModel.onDismissCopied()
        assertNull(viewModel.uiState.value.copiedMessage)
    }

    @Test
    fun dismissBanner_hidesTheSetupBanner() {
        viewModel.onDismissSetupBanner()
        assertFalse(viewModel.uiState.value.showSetupBanner)
        viewModel.onDismissAutofillBanner()
        assertFalse(viewModel.uiState.value.showAutofillBanner)
    }
}
