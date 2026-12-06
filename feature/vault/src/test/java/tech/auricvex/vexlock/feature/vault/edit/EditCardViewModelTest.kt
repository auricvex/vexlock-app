package tech.auricvex.vexlock.feature.vault.edit

import androidx.lifecycle.SavedStateHandle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import tech.auricvex.vexlock.feature.vault.VaultDestinations

class EditCardViewModelTest {
    private fun viewModelFor(itemId: String): EditCardViewModel =
        EditCardViewModel(
            SavedStateHandle(mapOf(VaultDestinations.ITEM_ID_ARG to itemId)),
        )

    @Test
    fun prefill_loadsSapphireVisaIntoTheForm() {
        val form = viewModelFor("00000000-0000-0000-0000-000000000006").uiState.value.form
        assertEquals("Sapphire Visa", form.title)
        assertEquals("Ade M Ramdani", form.cardholderName)
        assertEquals("4111 1111 1111 4821", form.cardNumber)
        assertEquals("09/29", form.expiry)
        assertEquals("123", form.cvv)
        assertEquals("Primary travel card · billing ZIP 94107", form.notes)
        assertFalse(form.favourite)
    }

    @Test
    fun prefill_unknownIdIsNotFound() {
        val state = viewModelFor("00000000-0000-0000-0000-000000000099").uiState.value
        assertFalse(state.found)
        assertEquals("", state.form.title)
    }

    @Test
    fun save_marksSaved() {
        val viewModel = viewModelFor("00000000-0000-0000-0000-000000000006")
        viewModel.onSave()
        assertTrue(viewModel.uiState.value.saved)
    }

    @Test
    fun delete_marksDeleted() {
        val viewModel = viewModelFor("00000000-0000-0000-0000-000000000006")
        viewModel.onDelete()
        assertTrue(viewModel.uiState.value.deleted)
    }
}
