package tech.auricvex.vexlock.feature.settings

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

/** Fake UI state for Rotate Vault Key (screen 21). */
data class RotateVaultKeyUiState(
    val itemCount: Int = SettingsFakeData.DEMO_ITEM_COUNT,
)

/**
 * ViewModel for screen 21, Rotate Vault Key. Phase 2: hardcoded fake
 * state only. Per spec §5.4 rotation generates a brand-new DEK,
 * re-encrypts everything, increments `dek_generation`, and purges
 * server history; other devices ask for the master password once.
 */
@HiltViewModel
class RotateVaultKeyViewModel
    @Inject
    constructor() : ViewModel() {
        private val _uiState = MutableStateFlow(RotateVaultKeyUiState())
        val uiState: StateFlow<RotateVaultKeyUiState> = _uiState.asStateFlow()
    }
