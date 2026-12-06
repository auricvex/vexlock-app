package tech.auricvex.vexlock.feature.settings

import org.junit.Assert.assertEquals
import org.junit.Test

class RotateVaultKeyViewModelTest {
    @Test
    fun initialState_demoItemCount() {
        val viewModel = RotateVaultKeyViewModel()

        assertEquals(7, viewModel.uiState.value.itemCount)
    }
}
