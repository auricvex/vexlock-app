package tech.auricvex.vexlock.feature.vault.add

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import tech.auricvex.vexlock.feature.vault.form.NoteField

class AddNoteViewModelTest {
    private val viewModel = AddNoteViewModel()

    @Test
    fun initialState_isPrefilledWithTheStitchExample() {
        val form = viewModel.uiState.value.form
        assertEquals("Home Wi-Fi & Router", form.title)
        assertEquals(
            "Network: VexHome-5G\nPassphrase: river-stone-cloud-92\nRouter admin: 192.168.1.1",
            form.body,
        )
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
    fun save_succeedsWithThePrefilledTitle() {
        viewModel.onSave()
        assertTrue(viewModel.uiState.value.saved)
    }

    @Test
    fun save_requiresATitle() {
        viewModel.onFieldChange(NoteField.TITLE, "")
        viewModel.onSave()
        assertFalse(viewModel.uiState.value.saved)
    }
}
