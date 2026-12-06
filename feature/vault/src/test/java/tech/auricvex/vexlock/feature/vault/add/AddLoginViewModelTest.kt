package tech.auricvex.vexlock.feature.vault.add

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import tech.auricvex.vexlock.feature.vault.VaultFakeData
import tech.auricvex.vexlock.feature.vault.form.LoginField

class AddLoginViewModelTest {
    private val viewModel = AddLoginViewModel()

    @Test
    fun initialState_hasAnEmptyForm() {
        val form = viewModel.uiState.value.form
        assertEquals("", form.title)
        assertEquals("", form.username)
        assertEquals("", form.password)
        assertFalse(form.favourite)
        assertFalse(viewModel.uiState.value.saved)
    }

    @Test
    fun fieldChange_updatesTheForm() {
        viewModel.onFieldChange(LoginField.TITLE, "GitHub")
        viewModel.onFieldChange(LoginField.USERNAME, "auricvex")
        viewModel.onFieldChange(LoginField.WEBSITE, "https://github.com")
        val form = viewModel.uiState.value.form
        assertEquals("GitHub", form.title)
        assertEquals("auricvex", form.username)
        assertEquals("https://github.com", form.website)
    }

    @Test
    fun scanQrCode_fillsTheSetupKeyAndShowsManualEntry() {
        viewModel.onScanQrCode()
        val form = viewModel.uiState.value.form
        assertEquals(VaultFakeData.FAKE_SCANNED_TOTP_KEY, form.totpSetupKey)
        assertTrue(form.showTotpManualEntry)
    }

    @Test
    fun addTotp_requiresASetupKey() {
        viewModel.onAddTotp()
        assertFalse(viewModel.uiState.value.form.totpAdded)

        viewModel.onFieldChange(LoginField.TOTP_SETUP_KEY, VaultFakeData.FAKE_SCANNED_TOTP_KEY)
        viewModel.onAddTotp()
        assertTrue(viewModel.uiState.value.form.totpAdded)
    }

    @Test
    fun save_requiresAName() {
        viewModel.onSave()
        assertFalse(viewModel.uiState.value.saved)

        viewModel.onFieldChange(LoginField.TITLE, "GitHub")
        viewModel.onSave()
        assertTrue(viewModel.uiState.value.saved)
    }

    @Test
    fun toggleFavourite_andPasswordVisibility_flip() {
        viewModel.onToggleFavourite()
        assertTrue(viewModel.uiState.value.form.favourite)
        viewModel.onTogglePasswordVisibility()
        assertTrue(viewModel.uiState.value.form.passwordVisible)
    }
}
