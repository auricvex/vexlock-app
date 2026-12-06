package tech.auricvex.vexlock.feature.settings

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

/** Which side of a merge item to keep (screen 33). */
enum class MergeSide {
    MINE,
    SERVER,
}

/** One item in the manual merge list (screen 33). */
data class MergeItemUi(
    val itemId: String,
    val title: String,
    val subtitle: String,
    val mineText: String,
    val serverText: String,
    val selected: MergeSide = MergeSide.MINE,
)

/** Fake UI state for Sync Conflict Merge (screen 33). */
data class SyncConflictMergeUiState(
    val items: List<MergeItemUi> =
        listOf(
            MergeItemUi(
                itemId = "merge-github",
                title = "GitHub",
                subtitle = "auricvex",
                mineText = "Edited 2 min ago",
                serverText = "Edited 14 min ago",
            ),
            MergeItemUi(
                itemId = "merge-proton",
                title = "Proton Mail",
                subtitle = "sam@auricvex.dev",
                mineText = "Edited 1 hr ago",
                serverText = "Edited 14 min ago",
            ),
            MergeItemUi(
                itemId = "merge-visa",
                title = "Sapphire Visa",
                subtitle = "•••• 8824",
                mineText = "Updated note",
                serverText = "Previous note",
            ),
        ),
    val merged: Boolean = false,
)

/**
 * ViewModel for screen 33, Sync Conflict Merge. Phase 2: hardcoded
 * fake state only. The demo usernames/card tail follow the Stitch
 * screen copy; note the Proton Mail username and the Visa last-four
 * differ from the demo vault in `FakeVaultData` — see the wave
 * report.
 */
@HiltViewModel
class SyncConflictMergeViewModel
    @Inject
    constructor() : ViewModel() {
        private val _uiState = MutableStateFlow(SyncConflictMergeUiState())
        val uiState: StateFlow<SyncConflictMergeUiState> = _uiState.asStateFlow()

        fun onSelectSide(
            itemId: String,
            side: MergeSide,
        ) {
            _uiState.update { state ->
                state.copy(
                    items =
                        state.items.map {
                            if (it.itemId == itemId) it.copy(selected = side) else it
                        },
                )
            }
        }

        fun onUseSelectedCopy() {
            _uiState.update { it.copy(merged = true) }
        }
    }
