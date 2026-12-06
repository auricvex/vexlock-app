package tech.auricvex.vexlock.feature.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SecurityChecklistViewModelTest {
    @Test
    fun initialState_twoOfFourComplete() {
        val viewModel = SecurityChecklistViewModel()
        val state = viewModel.uiState.value

        assertEquals(4, state.steps.size)
        assertEquals(2, state.completedCount)
        assertTrue(state.steps[0].done)
        assertTrue(state.steps[1].done)
        assertFalse(state.steps[2].done)
        assertFalse(state.steps[3].done)
    }

    @Test
    fun initialState_pendingStepsHaveActions() {
        val viewModel = SecurityChecklistViewModel()
        val state = viewModel.uiState.value

        assertEquals("Review", state.steps[2].actionLabel)
        assertEquals("Pair", state.steps[3].actionLabel)
    }
}
