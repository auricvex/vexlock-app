package tech.auricvex.vexlock.feature.settings

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

/** Which CSV flavour is being imported (screen 29). */
enum class CsvFormat {
    CHROME,
    BITWARDEN,
}

/** Fake UI state for CSV Import (screen 29). */
data class CsvImportUiState(
    val fileName: String = "passwords-export.csv",
    val format: CsvFormat = CsvFormat.CHROME,
    val reviewed: Boolean = false,
    val totalRows: Int = 42,
    val badRows: Int = 3,
) {
    /** Fake counts: bad rows are skipped and counted (spec §5.7). */
    val importableRows: Int = totalRows - badRows
}

/**
 * ViewModel for screen 29, CSV Import. Phase 2: hardcoded fake state
 * only. Chrome and Bitwarden CSVs only; no folders; bad rows are
 * skipped and counted. The real file picker and parser land in
 * Phase 4.
 */
@HiltViewModel
class CsvImportViewModel
    @Inject
    constructor() : ViewModel() {
        private val _uiState = MutableStateFlow(CsvImportUiState())
        val uiState: StateFlow<CsvImportUiState> = _uiState.asStateFlow()

        fun onSelectFormat(format: CsvFormat) {
            _uiState.update { it.copy(format = format) }
        }

        fun onReviewImport() {
            _uiState.update { it.copy(reviewed = true) }
        }
    }
