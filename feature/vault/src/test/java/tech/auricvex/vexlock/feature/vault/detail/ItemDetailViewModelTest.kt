package tech.auricvex.vexlock.feature.vault.detail

import androidx.lifecycle.SavedStateHandle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import tech.auricvex.vexlock.core.model.LoginItem
import tech.auricvex.vexlock.feature.vault.VaultDestinations

class ItemDetailViewModelTest {
    private fun viewModelFor(itemId: String): ItemDetailViewModel =
        ItemDetailViewModel(
            SavedStateHandle(mapOf(VaultDestinations.ITEM_ID_ARG to itemId)),
        )

    @Test
    fun lookup_findsGithubById() {
        val state = viewModelFor("00000000-0000-0000-0000-000000000001").uiState.value
        val item = state.item as LoginItem
        assertEquals("GitHub", item.title)
        assertEquals("auricvex", item.username)
        assertEquals("github.com", item.passkey?.rpId)
        assertTrue(item.favourite)
        assertTrue(item.twoFactorEnabled)
        assertFalse(state.hasTotp)
    }

    @Test
    fun lookup_protonHasTotpButNoPasskey() {
        val state = viewModelFor("00000000-0000-0000-0000-000000000002").uiState.value
        val item = state.item as LoginItem
        assertEquals("Proton Mail", item.title)
        assertEquals("sam@auricvex.dev", item.username)
        assertTrue(item.favourite)
        assertTrue(item.twoFactorEnabled)
        assertTrue(state.hasTotp)
        assertNull(item.passkey)
        assertEquals("482 910", state.totpCode)
        assertEquals("117 204", state.nextTotpCode)
    }

    @Test
    fun lookup_unknownIdHasNoItem() {
        val state = viewModelFor("00000000-0000-0000-0000-000000000099").uiState.value
        assertNull(state.item)
        assertFalse(state.hasTotp)
    }

    @Test
    fun totpTick_countsDownAndWrapsToThirty() {
        val viewModel = viewModelFor("00000000-0000-0000-0000-000000000002")
        repeat(24) { viewModel.onTotpTick() }
        assertEquals(30, viewModel.uiState.value.totpSecondsRemaining)
    }

    @Test
    fun toggleFavourite_flipsTheItemFavourite() {
        val viewModel = viewModelFor("00000000-0000-0000-0000-000000000001")
        assertTrue(
            viewModel.uiState.value.item
                ?.favourite ?: false,
        )
        viewModel.onToggleFavourite()
        assertFalse(
            viewModel.uiState.value.item
                ?.favourite ?: true,
        )
    }

    @Test
    fun delete_marksTheItemDeleted() {
        val viewModel = viewModelFor("00000000-0000-0000-0000-000000000001")
        assertFalse(viewModel.uiState.value.deleted)
        viewModel.onDelete()
        assertTrue(viewModel.uiState.value.deleted)
    }
}
