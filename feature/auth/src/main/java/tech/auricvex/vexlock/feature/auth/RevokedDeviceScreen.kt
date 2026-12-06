package tech.auricvex.vexlock.feature.auth

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NoAccounts
import androidx.compose.material3.Icon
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
import tech.auricvex.vexlock.core.ui.components.VexLockScaffold
import tech.auricvex.vexlock.core.ui.components.VexPrimaryButton
import tech.auricvex.vexlock.core.ui.components.VexSecondaryButton
import javax.inject.Inject

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so these are suppressed, not renamed.

/** Screen 20 — Revoked Device (spec §6.4, route `revoked`). */
data class RevokedDeviceUiState(
    val localDataCleared: Boolean = true,
)

@HiltViewModel
class RevokedDeviceViewModel
    @Inject
    constructor() : ViewModel() {
        private val _uiState = MutableStateFlow(RevokedDeviceUiState())
        val uiState: StateFlow<RevokedDeviceUiState> = _uiState.asStateFlow()
    }

@Suppress("ktlint:standard:function-naming")
@Composable
fun RevokedDeviceScreen(
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RevokedDeviceViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    VexLockScaffold(title = "Signed out", modifier = modifier) {
        Icon(
            imageVector = Icons.Filled.NoAccounts,
            contentDescription = null,
            modifier = Modifier.size(48.dp),
            tint = MaterialTheme.colorScheme.error,
        )
        Text(
            text = "This device was signed out",
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            text =
                "Another device removed access for this phone. " +
                    "Local vault data has been cleared for your safety.",
            style = MaterialTheme.typography.bodyLarge,
        )
        if (uiState.localDataCleared) {
            Text(
                text = "Local vault data cleared",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        VexPrimaryButton(
            text = "Restore my vault",
            onClick = { onNavigate(AuthDestinations.RESTORE_RECOVERY_CODE) },
            modifier = Modifier.fillMaxWidth(),
        )
        VexSecondaryButton(
            text = "Start fresh",
            onClick = { onNavigate(AuthDestinations.SETUP_MASTER_PASSWORD) },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
