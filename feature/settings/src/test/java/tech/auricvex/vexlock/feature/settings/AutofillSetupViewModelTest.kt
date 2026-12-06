package tech.auricvex.vexlock.feature.settings

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AutofillSetupViewModelTest {
    @Test
    fun initialState_systemStepDoneChromeStepPending() {
        val viewModel = AutofillSetupViewModel()
        val state = viewModel.uiState.value

        assertTrue(state.systemStepDone)
        assertFalse(state.chromeStepDone)
    }

    @Test
    fun onChromeStepOpened_marksChromeStepDone() {
        val viewModel = AutofillSetupViewModel()

        viewModel.onChromeStepOpened()

        assertTrue(viewModel.uiState.value.chromeStepDone)
    }
}
