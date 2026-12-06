package tech.auricvex.vexlock.feature.settings

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

/** Theme choice on the Appearance & Security screen (screen 32). */
enum class ThemeChoice {
    SYSTEM,
    LIGHT,
    DARK,
}

/** Fake UI state for Settings · Appearance & Security (screen 32). */
data class AppearanceUiState(
    val theme: ThemeChoice = ThemeChoice.SYSTEM,
    val autoLockSeconds: Int = 60,
    val clipboardClearSeconds: Int = 30,
)

/**
 * ViewModel for screen 32, Settings · Appearance & Security. Phase 2:
 * hardcoded fake state only. Auto-lock 60 s and clipboard clear 30 s
 * are spec §6.3 defaults; the real settings land in Phase 4.
 */
@HiltViewModel
class AppearanceViewModel
    @Inject
    constructor() : ViewModel() {
        private val _uiState = MutableStateFlow(AppearanceUiState())
        val uiState: StateFlow<AppearanceUiState> = _uiState.asStateFlow()

        fun onSelectTheme(theme: ThemeChoice) {
            _uiState.update { it.copy(theme = theme) }
        }
    }
