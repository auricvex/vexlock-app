package tech.auricvex.vexlock.feature.auth

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import tech.auricvex.vexlock.core.ui.components.VexLockScaffold
import tech.auricvex.vexlock.core.ui.components.VexPrimaryButton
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
    VexLockScaffold(
        title = "Save your recovery code",
        modifier = modifier,
        onNavigateUp = { onNavigate(AuthDestinations.SETUP_MASTER_PASSWORD) },
    ) {
        Text(text = "Step 2 of 2", style = MaterialTheme.typography.labelLarge)
        Text(
            text =
                "Write these 24 words down in order. If you forget your " +
                    "master password or lose your phone, this is the only way back in.",
            style = MaterialTheme.typography.bodyLarge,
        )
        RecoveryWordGrid(words = uiState.words.numbered())
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Filled.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text =
                    "No tap-the-words test here — keep it somewhere safe offline, " +
                        "and you can view it again anytime in Settings.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = uiState.confirmedWrittenDown,
                onCheckedChange = viewModel::onConfirmedChange,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "I wrote down these 24 words",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        VexPrimaryButton(
            text = "Continue to my vault",
            onClick = { onNavigate(AuthDestinations.VAULT_HOME) },
            modifier = Modifier.fillMaxWidth(),
            enabled = uiState.confirmedWrittenDown,
        )
    }
}
