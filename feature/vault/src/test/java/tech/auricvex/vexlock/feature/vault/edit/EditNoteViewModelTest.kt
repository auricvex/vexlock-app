package tech.auricvex.vexlock.feature.vault.edit

import androidx.lifecycle.SavedStateHandle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import tech.auricvex.vexlock.feature.vault.VaultDestinations

class EditNoteViewModelTest {
    private fun viewModelFor(itemId: String): EditNoteViewModel =
        EditNoteViewModel(
            SavedStateHandle(mapOf(VaultDestinations.ITEM_ID_ARG to itemId)),
        )

    @Test
    fun prefill_loadsHomeWifiNoteIntoTheForm() {
        val form = viewModelFor("00000000-0000-0000-0000-000000000007").uiState.value.form
        assertEquals("Home Wi-Fi & Router", form.title)
        assertEquals(
            "Network: VexHome-5G\nPassphrase: river-stone-cloud-92\nRouter admin: 192.168.1.1",
            form.body,
        )
    }

    @Test
    fun prefill_unknownIdIsNotFound() {
        val state = viewModelFor("00000000-0000-0000-0000-000000000099").uiState.value
        assertFalse(state.found)
        assertEquals("", state.form.title)
    }

    @Test
    fun save_marksSaved() {
        val viewModel = viewModelFor("00000000-0000-0000-0000-000000000007")
        viewModel.onSave()
        assertTrue(viewModel.uiState.value.saved)
    }

    @Test
    fun delete_marksDeleted() {
        val viewModel = viewModelFor("00000000-0000-0000-0000-000000000007")
        viewModel.onDelete()
        assertTrue(viewModel.uiState.value.deleted)
    }
}
