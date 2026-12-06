package tech.auricvex.vexlock.feature.vault.edit

import androidx.lifecycle.SavedStateHandle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import tech.auricvex.vexlock.feature.vault.VaultDestinations
import tech.auricvex.vexlock.feature.vault.form.LoginField

class EditLoginViewModelTest {
    private fun viewModelFor(itemId: String): EditLoginViewModel =
        EditLoginViewModel(
            SavedStateHandle(mapOf(VaultDestinations.ITEM_ID_ARG to itemId)),
        )

    @Test
    fun prefill_loadsGithubIntoTheForm() {
        val form = viewModelFor("00000000-0000-0000-0000-000000000001").uiState.value.form
        assertEquals("GitHub", form.title)
        assertEquals("auricvex", form.username)
        assertEquals("fake-password-github", form.password)
        assertEquals("https://github.com", form.website)
        assertEquals("Work & open-source repos · passkey + 2FA enabled", form.notes)
        assertTrue(form.favourite)
    }

    @Test
    fun prefill_protonLoadsItsTotpKey() {
        val form = viewModelFor("00000000-0000-0000-0000-000000000002").uiState.value.form
        assertEquals("Proton Mail", form.title)
        assertEquals("FAKE-TOTP-SECRET-PROTON", form.totpSetupKey)
        assertTrue(form.totpAdded)
    }

    @Test
    fun prefill_unknownIdIsNotFound() {
        val state = viewModelFor("00000000-0000-0000-0000-000000000099").uiState.value
        assertFalse(state.found)
        assertEquals("", state.form.title)
    }

    @Test
    fun prefill_cardIdIsNotFoundForLoginEdit() {
        val state = viewModelFor("00000000-0000-0000-0000-000000000006").uiState.value
        assertFalse(state.found)
    }

    @Test
    fun save_marksSaved() {
        val viewModel = viewModelFor("00000000-0000-0000-0000-000000000001")
        viewModel.onSave()
        assertTrue(viewModel.uiState.value.saved)
    }

    @Test
    fun edit_updatesThePrefilledForm() {
        val viewModel = viewModelFor("00000000-0000-0000-0000-000000000001")
        viewModel.onFieldChange(LoginField.USERNAME, "auricvex-updated")
        assertEquals("auricvex-updated", viewModel.uiState.value.form.username)
    }

    @Test
    fun delete_marksDeleted() {
        val viewModel = viewModelFor("00000000-0000-0000-0000-000000000001")
        viewModel.onDelete()
        assertTrue(viewModel.uiState.value.deleted)
    }
}
