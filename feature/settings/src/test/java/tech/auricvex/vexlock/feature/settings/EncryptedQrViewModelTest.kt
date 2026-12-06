package tech.auricvex.vexlock.feature.settings

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EncryptedQrViewModelTest {
    @Test
    fun initialState_passphraseBlankAndQrNotReady() {
        val viewModel = EncryptedQrViewModel()
        val state = viewModel.uiState.value

        assertFalse(state.canSubmit)
        assertFalse(state.qrReady)
    }

    @Test
    fun matchingPassphrase_canSubmit() {
        val viewModel = EncryptedQrViewModel()

        viewModel.onPassphraseChange("qr-passphrase")
        viewModel.onConfirmPassphraseChange("qr-passphrase")

        assertTrue(viewModel.uiState.value.canSubmit)
    }

    @Test
    fun onCreateQr_marksQrReady() {
        val viewModel = EncryptedQrViewModel()

        viewModel.onPassphraseChange("qr-passphrase")
        viewModel.onConfirmPassphraseChange("qr-passphrase")
        viewModel.onCreateQr()

        assertTrue(viewModel.uiState.value.qrReady)
    }
}
