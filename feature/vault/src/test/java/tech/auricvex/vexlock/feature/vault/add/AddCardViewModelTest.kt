package tech.auricvex.vexlock.feature.vault.add

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import tech.auricvex.vexlock.feature.vault.form.CardField

class AddCardViewModelTest {
    private val viewModel = AddCardViewModel()

    @Test
    fun initialState_isPrefilledWithTheStitchExample() {
        val form = viewModel.uiState.value.form
        assertEquals("Sapphire Visa", form.title)
        assertEquals("Samira Patel", form.cardholderName)
        assertEquals("4532  8910  4421  8824", form.cardNumber)
        assertEquals("09 / 29", form.expiry)
        assertEquals("842", form.cvv)
        assertFalse(form.favourite)
        assertFalse(viewModel.uiState.value.saved)
    }

    @Test
    fun fieldChange_updatesTheForm() {
        viewModel.onFieldChange(CardField.TITLE, "Sapphire Visa")
        viewModel.onFieldChange(CardField.CARDHOLDER_NAME, "Ade M Ramdani")
        viewModel.onFieldChange(CardField.CARD_NUMBER, "4111 1111 1111 1111")
        viewModel.onFieldChange(CardField.EXPIRY, "12/29")
        viewModel.onFieldChange(CardField.CVV, "123")
        val form = viewModel.uiState.value.form
        assertEquals("Sapphire Visa", form.title)
        assertEquals("Ade M Ramdani", form.cardholderName)
        assertEquals("4111 1111 1111 1111", form.cardNumber)
        assertEquals("12/29", form.expiry)
        assertEquals("123", form.cvv)
    }

    @Test
    fun save_succeedsWithThePrefilledTitle() {
        viewModel.onSave()
        assertTrue(viewModel.uiState.value.saved)
    }

    @Test
    fun save_requiresATitle() {
        viewModel.onFieldChange(CardField.TITLE, "")
        viewModel.onSave()
        assertFalse(viewModel.uiState.value.saved)
    }

    @Test
    fun toggleCvvVisibility_flips() {
        viewModel.onToggleCvvVisibility()
        assertTrue(viewModel.uiState.value.form.cvvVisible)
    }
}
