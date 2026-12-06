package tech.auricvex.vexlock.feature.settings

import org.junit.Assert.assertEquals
import org.junit.Test

class RotateVaultKeyCodeChoiceViewModelTest {
    @Test
    fun initialState_keepCurrentCode() {
        val viewModel = RotateVaultKeyCodeChoiceViewModel()

        assertEquals(RecoveryCodeChoice.KEEP_CURRENT, viewModel.uiState.value.choice)
    }

    @Test
    fun onSelectChoice_rotateToo() {
        val viewModel = RotateVaultKeyCodeChoiceViewModel()

        viewModel.onSelectChoice(RecoveryCodeChoice.ROTATE_TOO)

        assertEquals(RecoveryCodeChoice.ROTATE_TOO, viewModel.uiState.value.choice)
    }
}
