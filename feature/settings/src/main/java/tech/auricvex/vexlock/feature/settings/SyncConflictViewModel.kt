package tech.auricvex.vexlock.feature.settings

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

/** Which copy of the vault to keep after a sync conflict. */
enum class ConflictChoice {
    MINE,
    SERVER,
}

/** Fake UI state for Sync Conflict (screen 31). */
data class SyncConflictUiState(
    val choice: ConflictChoice = ConflictChoice.MINE,
    val resolved: Boolean = false,
)

/**
 * ViewModel for screen 31, Sync Conflict. Phase 2: hardcoded fake
 * state only. Per spec §7.4 a conflict never silently overwrites;
 * the user picks mine, server, or merges manually (screen 33).
 */
@HiltViewModel
class SyncConflictViewModel
    @Inject
    constructor() : ViewModel() {
        private val _uiState = MutableStateFlow(SyncConflictUiState())
        val uiState: StateFlow<SyncConflictUiState> = _uiState.asStateFlow()

        fun onSelectChoice(choice: ConflictChoice) {
            _uiState.update { it.copy(choice = choice) }
        }

        fun onUseSelectedCopy() {
            _uiState.update { it.copy(resolved = true) }
        }
    }
