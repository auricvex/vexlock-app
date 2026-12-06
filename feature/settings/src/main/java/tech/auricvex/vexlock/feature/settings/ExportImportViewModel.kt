package tech.auricvex.vexlock.feature.settings

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

/** Fake UI state for Export & Import (screen 28). */
data class ExportImportUiState(
    val exported: Boolean = false,
)

/**
 * ViewModel for screen 28, Export & Import. Phase 2: hardcoded fake
 * state only. Per spec §5.7 only the 24-word recovery code opens an
 * export file; the real export write lands in Phase 4.
 */
@HiltViewModel
class ExportImportViewModel
    @Inject
    constructor() : ViewModel() {
        private val _uiState = MutableStateFlow(ExportImportUiState())
        val uiState: StateFlow<ExportImportUiState> = _uiState.asStateFlow()

        fun onExport() {
            _uiState.update { it.copy(exported = true) }
        }
    }
