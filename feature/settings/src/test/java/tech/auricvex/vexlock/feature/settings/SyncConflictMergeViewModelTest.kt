package tech.auricvex.vexlock.feature.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SyncConflictMergeViewModelTest {
    @Test
    fun initialState_threeItemsAllMine() {
        val viewModel = SyncConflictMergeViewModel()
        val state = viewModel.uiState.value

        assertEquals(3, state.items.size)
        assertEquals("GitHub", state.items[0].title)
        assertEquals("Proton Mail", state.items[1].title)
        assertEquals("Sapphire Visa", state.items[2].title)
        assertTrue(state.items.all { it.selected == MergeSide.MINE })
        assertFalse(state.merged)
    }

    @Test
    fun onSelectSide_serverForOneItemOnly() {
        val viewModel = SyncConflictMergeViewModel()

        viewModel.onSelectSide("merge-github", MergeSide.SERVER)

        val state = viewModel.uiState.value
        assertEquals(MergeSide.SERVER, state.items[0].selected)
        assertEquals(MergeSide.MINE, state.items[1].selected)
        assertEquals(MergeSide.MINE, state.items[2].selected)
    }

    @Test
    fun onUseSelectedCopy_marksMerged() {
        val viewModel = SyncConflictMergeViewModel()

        viewModel.onUseSelectedCopy()

        assertTrue(viewModel.uiState.value.merged)
    }
}
