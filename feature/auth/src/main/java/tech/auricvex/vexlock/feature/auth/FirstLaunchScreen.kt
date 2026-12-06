package tech.auricvex.vexlock.feature.auth

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.VerifiedUser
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
import tech.auricvex.vexlock.core.ui.components.VexLockScaffold
import tech.auricvex.vexlock.core.ui.components.VexPrimaryButton
import tech.auricvex.vexlock.core.ui.components.VexSecondaryButton
import javax.inject.Inject

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so these are suppressed, not renamed.

/** Screen 04 — First Launch (spec §6.4, route `first-launch`). */
data class FirstLaunchUiState(
    val showRestoreMethods: Boolean = false,
)

@HiltViewModel
class FirstLaunchViewModel
    @Inject
    constructor() : ViewModel() {
        private val _uiState = MutableStateFlow(FirstLaunchUiState())
        val uiState: StateFlow<FirstLaunchUiState> = _uiState.asStateFlow()

        fun onRestoreClicked() {
            _uiState.update { it.copy(showRestoreMethods = true) }
        }
    }

@Suppress("ktlint:standard:function-naming")
@Composable
fun FirstLaunchScreen(
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FirstLaunchViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    VexLockScaffold(title = "VexLock", modifier = modifier) {
        Text(
            text = "Your passwords, kept private",
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            text =
                "Encrypted on your phone before anything syncs. " +
                    "No tracking, no ads, and you hold the only key.",
            style = MaterialTheme.typography.bodyLarge,
        )
        Spacer(modifier = Modifier.height(8.dp))
        VexPrimaryButton(
            text = "Create a new vault",
            onClick = { onNavigate(AuthDestinations.SETUP_MASTER_PASSWORD) },
            modifier = Modifier.fillMaxWidth(),
        )
        VexSecondaryButton(
            text = "Restore an existing vault",
            onClick = viewModel::onRestoreClicked,
            modifier = Modifier.fillMaxWidth(),
        )
        if (uiState.showRestoreMethods) {
            AuthOptionCard(
                title = "Use 24-word recovery",
                subtitle = "Restore your encrypted vault with the words you saved.",
                icon = Icons.Filled.Key,
                onClick = { onNavigate(AuthDestinations.RESTORE_RECOVERY_CODE) },
            )
            AuthOptionCard(
                title = "Pair with my old phone",
                subtitle = "Scan a code on your old phone to move your vault over.",
                icon = Icons.Filled.QrCodeScanner,
                onClick = { onNavigate(AuthDestinations.PAIRING_QR) },
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Filled.VerifiedUser,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "End-to-end encrypted · Zero-knowledge sync",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
