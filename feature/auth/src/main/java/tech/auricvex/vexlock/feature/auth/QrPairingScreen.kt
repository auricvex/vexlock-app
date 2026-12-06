package tech.auricvex.vexlock.feature.auth

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import tech.auricvex.vexlock.core.ui.components.VexLockScaffold
import tech.auricvex.vexlock.core.ui.theme.VexLockMonoTypography
import javax.inject.Inject

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so these are suppressed, not renamed.

/** Screen 11 — QR Pairing (spec §6.4, route `pairing/qr`). */
data class QrPairingUiState(
    val pairingCode: String = AuthDemoData.DEMO_PAIRING_CODE,
    val waitingForApproval: Boolean = true,
)

@HiltViewModel
class QrPairingViewModel
    @Inject
    constructor() : ViewModel() {
        private val _uiState = MutableStateFlow(QrPairingUiState())
        val uiState: StateFlow<QrPairingUiState> = _uiState.asStateFlow()
    }

@Suppress("ktlint:standard:function-naming")
@Composable
fun QrPairingScreen(
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: QrPairingViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    VexLockScaffold(
        title = "Pair with old phone",
        modifier = modifier,
        onNavigateUp = { onNavigate(AuthDestinations.FIRST_LAUNCH) },
    ) {
        Text(
            text = "Scan on your old phone",
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            text =
                "Open VexLock on your old phone, go to Settings → " +
                    "Pair another device, and scan this code.",
            style = MaterialTheme.typography.bodyLarge,
        )
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            FakeQrCode(code = uiState.pairingCode)
        }
        Text(
            text = uiState.pairingCode,
            style = VexLockMonoTypography.code,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.fillMaxWidth(),
        )
        if (uiState.waitingForApproval) {
            Text(
                text = "Waiting for your old phone to approve…",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        TextButton(
            onClick = { onNavigate(AuthDestinations.RESTORE_LOST_PHONE) },
            modifier = Modifier.height(48.dp),
        ) {
            Text(text = "Don’t have your old phone?")
        }
    }
}
