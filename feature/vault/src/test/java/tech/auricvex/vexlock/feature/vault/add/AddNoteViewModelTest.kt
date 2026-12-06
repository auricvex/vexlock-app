package tech.auricvex.vexlock.feature.vault.add

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import tech.auricvex.vexlock.feature.vault.form.NoteField

class AddNoteViewModelTest {
    private val viewModel = AddNoteViewModel()

    @Test
    fun initialState_hasAnEmptyForm() {
        val form = viewModel.uiState.value.form
        assertEquals("", form.title)
        assertEquals("", form.body)
        assertFalse(form.favourite)
        assertFalse(viewModel.uiState.value.saved)
    }

    @Test
    fun fieldChange_updatesTheForm() {
        viewModel.onFieldChange(NoteField.TITLE, "Home Wi-Fi & Router")
        viewModel.onFieldChange(NoteField.BODY, "Network: HomeWiFi-5G")
        val form = viewModel.uiState.value.form
        assertEquals("Home Wi-Fi & Router", form.title)
        assertEquals("Network: HomeWiFi-5G", form.body)
    }

    @Test
    fun save_requiresATitle() {
        viewModel.onSave()
        assertFalse(viewModel.uiState.value.saved)

        viewModel.onFieldChange(NoteField.TITLE, "Home Wi-Fi & Router")
        viewModel.onSave()
        assertTrue(viewModel.uiState.value.saved)
    }
}
