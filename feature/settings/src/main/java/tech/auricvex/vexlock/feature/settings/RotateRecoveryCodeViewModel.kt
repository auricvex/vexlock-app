package tech.auricvex.vexlock.feature.settings

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

/** Fake UI state for Rotate Recovery Code (screen 16). */
data class RotateRecoveryCodeUiState(
    val codeRotated: Boolean = false,
)

/**
 * ViewModel for screen 16, Rotate Recovery Code. Phase 2: hardcoded
 * fake state only. Per spec §5.5 the old words stop working for future
 * restores; the master password and logins are unchanged.
 */
@HiltViewModel
class RotateRecoveryCodeViewModel
    @Inject
    constructor() : ViewModel() {
        private val _uiState = MutableStateFlow(RotateRecoveryCodeUiState())
        val uiState: StateFlow<RotateRecoveryCodeUiState> = _uiState.asStateFlow()

        fun onGenerateNewCode() {
            _uiState.update { it.copy(codeRotated = true) }
        }
    }
