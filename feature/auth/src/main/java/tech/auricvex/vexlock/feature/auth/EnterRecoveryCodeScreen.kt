package tech.auricvex.vexlock.feature.auth

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import tech.auricvex.vexlock.core.model.RecoveryWords
import tech.auricvex.vexlock.core.ui.components.VexLockScaffold
import tech.auricvex.vexlock.core.ui.components.VexPrimaryButton
import tech.auricvex.vexlock.core.ui.components.VexSecondaryButton
import javax.inject.Inject

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so these are suppressed, not renamed.

/** Screen 10 — Enter Recovery Code (spec §6.4, route `restore/recovery-code`). */
data class EnterRecoveryCodeUiState(
    val words: List<String> =
        List(RecoveryWords.WORD_COUNT) { "" },
    val showIncompleteError: Boolean = false,
) {
    val allWordsFilled: Boolean get() = words.all { it.isNotBlank() }
}

@HiltViewModel
class EnterRecoveryCodeViewModel
    @Inject
    constructor() : ViewModel() {
        private val _uiState = MutableStateFlow(EnterRecoveryCodeUiState())
        val uiState: StateFlow<EnterRecoveryCodeUiState> = _uiState.asStateFlow()

        fun onWordChange(
            index: Int,
            value: String,
        ) {
            val cleaned = value.trim().lowercase()
            _uiState.update { state ->
                state.copy(
                    words =
                        state.words.mapIndexed { i, word ->
                            if (i == index) cleaned else word
                        },
                    showIncompleteError = false,
                )
            }
        }

        /** Returns true when all 24 words are filled; else shows the error. */
        fun onRestoreClicked(): Boolean {
            val filled = _uiState.value.allWordsFilled
            _uiState.update { it.copy(showIncompleteError = !filled) }
            return filled
        }
    }

@Suppress("ktlint:standard:function-naming")
@Composable
fun EnterRecoveryCodeScreen(
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EnterRecoveryCodeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    VexLockScaffold(
        title = "Restore vault",
        modifier = modifier,
        onNavigateUp = { onNavigate(AuthDestinations.FIRST_LAUNCH) },
    ) {
        Text(
            text = "Enter your 24 recovery words",
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            text = "Type the 24 words you saved when you set up your vault, in order.",
            style = MaterialTheme.typography.bodyLarge,
        )
        RecoveryWordInputs(
            words = uiState.words,
            onWordChange = viewModel::onWordChange,
        )
        if (uiState.showIncompleteError) {
            Text(
                text = "Enter all 24 words to continue.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        VexPrimaryButton(
            text = "Unlock and restore vault",
            onClick = {
                if (viewModel.onRestoreClicked()) {
                    onNavigate(AuthDestinations.RESTORE_SET_PASSWORD)
                }
            },
            modifier = Modifier.fillMaxWidth(),
        )
        VexSecondaryButton(
            text = "Pair with my old phone via QR",
            onClick = { onNavigate(AuthDestinations.PAIRING_QR) },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
