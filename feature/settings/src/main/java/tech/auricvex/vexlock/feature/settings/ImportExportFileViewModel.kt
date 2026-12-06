package tech.auricvex.vexlock.feature.settings

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import tech.auricvex.vexlock.core.model.RecoveryWords
import javax.inject.Inject

/** Fake UI state for Import Export File (screen 35). */
data class ImportExportFileUiState(
    val fileName: String = "vault-backup.vexlock",
    val words: List<String> = List(RecoveryWords.WORD_COUNT) { "" },
    val reviewed: Boolean = false,
    val itemCount: Int = SettingsFakeData.DEMO_ITEM_COUNT,
) {
    val filledWordCount: Int = words.count { it.isNotBlank() }
}

/**
 * ViewModel for screen 35, Import Export File. Phase 2: hardcoded fake
 * state only. The `.vexlock` picker is stubbed (no file picker in
 * Phase 2); the real picker, decrypt and review land in Phase 4.
 */
@HiltViewModel
class ImportExportFileViewModel
    @Inject
    constructor() : ViewModel() {
        private val _uiState = MutableStateFlow(ImportExportFileUiState())
        val uiState: StateFlow<ImportExportFileUiState> = _uiState.asStateFlow()

        fun onWordChange(
            index: Int,
            value: String,
        ) {
            _uiState.update { state ->
                state.copy(words = state.words.mapIndexed { i, word -> if (i == index) value else word })
            }
        }

        fun onReviewImport() {
            _uiState.update { it.copy(reviewed = true) }
        }
    }
