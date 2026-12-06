package tech.auricvex.vexlock.feature.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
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
    // Stitch 04 has no top bar: everything is centred vertically with
    // the trust line pinned as a footer. The main column scrolls on
    // short screens.
    AuthBackground(modifier = modifier) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 32.dp),
        ) {
            Column(
                modifier =
                    Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically),
            ) {
                FirstLaunchHero()
                FirstLaunchActions(
                    uiState = uiState,
                    onNavigate = onNavigate,
                    onRestoreClicked = viewModel::onRestoreClicked,
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 20.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.VerifiedUser,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "End-to-end encrypted · Zero-knowledge sync",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** Logo tile + "Your passwords, kept private" headline (Stitch 04). */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun FirstLaunchHero() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        VexLockLogoTile()
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "Your passwords, kept private",
                style = MaterialTheme.typography.headlineLarge,
                textAlign = TextAlign.Center,
            )
            Text(
                text =
                    "Encrypted on your phone before anything syncs. " +
                        "No tracking, no ads, and you hold the only key.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 280.dp),
            )
        }
    }
}

/** Create / Restore buttons, plus the restore-method cards on demand. */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun FirstLaunchActions(
    uiState: FirstLaunchUiState,
    onNavigate: (String) -> Unit,
    onRestoreClicked: () -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        VexPrimaryButton(
            text = "Create a new vault",
            onClick = { onNavigate(AuthDestinations.SETUP_MASTER_PASSWORD) },
            modifier = Modifier.fillMaxWidth(),
        )
        VexSecondaryButton(
            text = "Restore an existing vault",
            onClick = onRestoreClicked,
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
    }
}
