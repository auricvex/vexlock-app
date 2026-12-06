package tech.auricvex.vexlock.feature.settings

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RotateRecoveryCodeViewModelTest {
    @Test
    fun initialState_codeNotRotated() {
        val viewModel = RotateRecoveryCodeViewModel()

        assertFalse(viewModel.uiState.value.codeRotated)
    }

    @Test
    fun onGenerateNewCode_marksRotated() {
        val viewModel = RotateRecoveryCodeViewModel()

        viewModel.onGenerateNewCode()

        assertTrue(viewModel.uiState.value.codeRotated)
    }
}
