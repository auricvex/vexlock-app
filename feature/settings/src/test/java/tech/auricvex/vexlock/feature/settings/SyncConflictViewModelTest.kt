package tech.auricvex.vexlock.feature.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SyncConflictViewModelTest {
    @Test
    fun initialState_keepMineAndUnresolved() {
        val viewModel = SyncConflictViewModel()
        val state = viewModel.uiState.value

        assertEquals(ConflictChoice.MINE, state.choice)
        assertFalse(state.resolved)
    }

    @Test
    fun onSelectChoice_server() {
        val viewModel = SyncConflictViewModel()

        viewModel.onSelectChoice(ConflictChoice.SERVER)

        assertEquals(ConflictChoice.SERVER, viewModel.uiState.value.choice)
    }

    @Test
    fun onUseSelectedCopy_marksResolved() {
        val viewModel = SyncConflictViewModel()

        viewModel.onUseSelectedCopy()

        assertTrue(viewModel.uiState.value.resolved)
    }
}
