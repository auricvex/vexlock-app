package tech.auricvex.vexlock.feature.settings

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import tech.auricvex.vexlock.core.model.RecoveryWords
import javax.inject.Inject

/** Fake UI state for Show My Code (screen 17). */
data class ShowRecoveryCodeUiState(
    val words: RecoveryWords = SettingsFakeData.demoRecoveryWords,
    val copied: Boolean = false,
)

/**
 * ViewModel for screen 17, Show My Code. Phase 2: the demo word list
 * from spec §4.8 only. Copying is a fake local flag here; the real
 * clipboard write (cleared after 30 s, spec §6.3) lands in Phase 4.
 */
@HiltViewModel
class ShowRecoveryCodeViewModel
    @Inject
    constructor() : ViewModel() {
        private val _uiState = MutableStateFlow(ShowRecoveryCodeUiState())
        val uiState: StateFlow<ShowRecoveryCodeUiState> = _uiState.asStateFlow()

        fun onCopyCode() {
            _uiState.update { it.copy(copied = true) }
        }
    }
