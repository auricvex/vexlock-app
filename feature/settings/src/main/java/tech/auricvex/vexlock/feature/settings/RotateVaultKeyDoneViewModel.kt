package tech.auricvex.vexlock.feature.settings

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

/** Fake UI state for Vault Key · Done (screen 23). */
data class RotateVaultKeyDoneUiState(
    val itemCount: Int = SettingsFakeData.DEMO_ITEM_COUNT,
)

/**
 * ViewModel for screen 23, Vault Key · Done. Phase 2: hardcoded fake
 * state only.
 */
@HiltViewModel
class RotateVaultKeyDoneViewModel
    @Inject
    constructor() : ViewModel() {
        private val _uiState = MutableStateFlow(RotateVaultKeyDoneUiState())
        val uiState: StateFlow<RotateVaultKeyDoneUiState> = _uiState.asStateFlow()
    }
