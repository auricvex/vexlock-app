package tech.auricvex.vexlock.feature.settings

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

/** Fake UI state for Autofill setup (screen 09). */
data class AutofillSetupUiState(
    val systemStepDone: Boolean = true,
    val chromeStepDone: Boolean = false,
)

/**
 * ViewModel for screen 09, Autofill Setup. Phase 2: hardcoded fake
 * state only. The system step is done in the demo; the Chrome step is
 * opened from here and marked done.
 */
@HiltViewModel
class AutofillSetupViewModel
    @Inject
    constructor() : ViewModel() {
        private val _uiState = MutableStateFlow(AutofillSetupUiState())
        val uiState: StateFlow<AutofillSetupUiState> = _uiState.asStateFlow()

        fun onChromeStepOpened() {
            _uiState.update { it.copy(chromeStepDone = true) }
        }
    }
