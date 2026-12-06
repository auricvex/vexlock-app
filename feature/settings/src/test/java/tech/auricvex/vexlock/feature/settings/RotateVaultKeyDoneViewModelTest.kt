package tech.auricvex.vexlock.feature.settings

import org.junit.Assert.assertEquals
import org.junit.Test

class RotateVaultKeyDoneViewModelTest {
    @Test
    fun initialState_demoItemCount() {
        val viewModel = RotateVaultKeyDoneViewModel()

        assertEquals(7, viewModel.uiState.value.itemCount)
    }
}
