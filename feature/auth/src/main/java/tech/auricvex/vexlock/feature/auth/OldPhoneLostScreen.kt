package tech.auricvex.vexlock.feature.auth

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.TabletMac
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import tech.auricvex.vexlock.core.ui.components.VexLockScaffold
import javax.inject.Inject

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so these are suppressed, not renamed.

/** Screen 13 — Old Phone Lost? (spec §6.4, route `restore/lost-phone`). */
enum class LostPhoneOption {
    RECOVERY_WORDS,
    SYNCED_DEVICE,
    START_FRESH,
}

data class OldPhoneLostUiState(
    val selectedOption: LostPhoneOption? = null,
)

@HiltViewModel
class OldPhoneLostViewModel
    @Inject
    constructor() : ViewModel() {
        private val _uiState = MutableStateFlow(OldPhoneLostUiState())
        val uiState: StateFlow<OldPhoneLostUiState> = _uiState.asStateFlow()

        fun onOptionSelected(option: LostPhoneOption) {
            _uiState.update { it.copy(selectedOption = option) }
        }
    }

@Suppress("ktlint:standard:function-naming")
@Composable
fun OldPhoneLostScreen(
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: OldPhoneLostViewModel = hiltViewModel(),
) {
    VexLockScaffold(
        title = "Old phone lost?",
        modifier = modifier,
        onNavigateUp = { onNavigate(AuthDestinations.PAIRING_QR) },
    ) {
        Text(
            text = "Recover without old phone",
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            text = "Choose how you want to get back in and protect your vault.",
            style = MaterialTheme.typography.bodyLarge,
        )
        AuthOptionCard(
            title = "Use 24-word recovery",
            subtitle = "Restore your encrypted vault and sign out your old phone right after.",
            icon = Icons.Filled.Key,
            onClick = {
                viewModel.onOptionSelected(LostPhoneOption.RECOVERY_WORDS)
                onNavigate(AuthDestinations.RESTORE_RECOVERY_CODE)
            },
        )
        AuthOptionCard(
            title = "Approve from synced device",
            subtitle = "Use a tablet or second phone that’s still signed in.",
            icon = Icons.Filled.TabletMac,
            onClick = {
                viewModel.onOptionSelected(LostPhoneOption.SYNCED_DEVICE)
                onNavigate(AuthDestinations.PAIRING_QR)
            },
        )
        AuthOptionCard(
            title = "Start fresh with a new vault",
            subtitle = "If you don’t have your recovery code, old encrypted data cannot be opened.",
            icon = Icons.Filled.RestartAlt,
            onClick = {
                viewModel.onOptionSelected(LostPhoneOption.START_FRESH)
                onNavigate(AuthDestinations.SETUP_MASTER_PASSWORD)
            },
        )
    }
}
