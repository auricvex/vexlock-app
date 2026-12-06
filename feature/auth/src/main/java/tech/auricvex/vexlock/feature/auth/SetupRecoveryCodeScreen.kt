package tech.auricvex.vexlock.feature.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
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
import tech.auricvex.vexlock.core.ui.components.VexPrimaryButton
import tech.auricvex.vexlock.core.ui.components.WordGrid
import javax.inject.Inject

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so these are suppressed, not renamed.

/** Screen 05 — Setup & Recovery Code (spec §6.4, route `setup/recovery-code`). */
data class SetupRecoveryCodeUiState(
    val words: RecoveryWords = AuthDemoData.demoRecoveryWords,
    val confirmedWrittenDown: Boolean = false,
)

@HiltViewModel
class SetupRecoveryCodeViewModel
    @Inject
    constructor() : ViewModel() {
        private val _uiState = MutableStateFlow(SetupRecoveryCodeUiState())
        val uiState: StateFlow<SetupRecoveryCodeUiState> = _uiState.asStateFlow()

        fun onConfirmedChange(confirmed: Boolean) {
            _uiState.update { it.copy(confirmedWrittenDown = confirmed) }
        }
    }

@Suppress("ktlint:standard:function-naming")
@Composable
fun SetupRecoveryCodeScreen(
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SetupRecoveryCodeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    // Stitch 05: back / "Step 2 of 2" header, a two-segment progress
    // bar (both filled), then the headline, the shared 3-column
    // WordGrid, an info note card and a bordered acknowledgement
    // row. The whole page scrolls, header included.
    AuthBackground(modifier = modifier) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            SetupHeader(
                stepText = "Step 2 of 2",
                currentStep = 2,
                onNavigateUp = { onNavigate(AuthDestinations.SETUP_MASTER_PASSWORD) },
            )
            SetupRecoveryContent(
                uiState = uiState,
                onNavigate = onNavigate,
                onConfirmedChange = viewModel::onConfirmedChange,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

/** Scrollable body: headline, word grid, info note, ack row, button. */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun SetupRecoveryContent(
    uiState: SetupRecoveryCodeUiState,
    onNavigate: (String) -> Unit,
    onConfirmedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Save your recovery code",
                style = MaterialTheme.typography.headlineLarge,
            )
            Text(
                text =
                    "Write these 24 words down in order. If you forget your " +
                        "master password or lose your phone, this is the only way back in.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        WordGrid(words = uiState.words.numbered())
        AuthInfoNote(
            text =
                "No tap-the-words test here — keep it somewhere safe offline, " +
                    "and you can view it again anytime in Settings.",
        )
        AcknowledgementRow(
            confirmed = uiState.confirmedWrittenDown,
            onConfirmedChange = onConfirmedChange,
        )
        VexPrimaryButton(
            text = "Continue to my vault",
            onClick = { onNavigate(AuthDestinations.VAULT_HOME) },
            modifier = Modifier.fillMaxWidth(),
            enabled = uiState.confirmedWrittenDown,
        )
    }
}

/**
 * Bordered acknowledgement row (Stitch 05): a surface-container-low
 * container card holding the checkbox and the "I wrote down these
 * 24 words" label; the whole row toggles.
 */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun AcknowledgementRow(
    confirmed: Boolean,
    onConfirmedChange: (Boolean) -> Unit,
) {
    Surface(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable { onConfirmedChange(!confirmed) },
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Checkbox(
                checked = confirmed,
                onCheckedChange = onConfirmedChange,
            )
            Text(
                text = "I wrote down these 24 words",
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}
