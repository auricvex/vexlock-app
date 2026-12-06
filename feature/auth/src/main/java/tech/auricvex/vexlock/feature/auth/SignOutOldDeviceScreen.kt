package tech.auricvex.vexlock.feature.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
import tech.auricvex.vexlock.core.ui.theme.VexLockShapes
import tech.auricvex.vexlock.core.ui.theme.VexViolet
import javax.inject.Inject

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so these are suppressed, not renamed.

/**
 * Screen 42 — Sign Out Old Device (spec §6.4, route
 * `restore/sign-out-old-device`). Reached only from screen 12, in the
 * same restore flow.
 */
data class SignOutOldDeviceUiState(
    val oldDeviceName: String = AuthDemoData.oldDevice.name,
    val oldDeviceLastActive: String = AuthDemoData.OLD_DEVICE_LAST_ACTIVE,
    val signedOut: Boolean = false,
    val keptSignedIn: Boolean = false,
)

@HiltViewModel
class SignOutOldDeviceViewModel
    @Inject
    constructor() : ViewModel() {
        private val _uiState = MutableStateFlow(SignOutOldDeviceUiState())
        val uiState: StateFlow<SignOutOldDeviceUiState> = _uiState.asStateFlow()

        fun onSignOutOldDevice() {
            _uiState.update { it.copy(signedOut = true) }
        }

        fun onKeepSignedIn() {
            _uiState.update { it.copy(keptSignedIn = true) }
        }
    }

@Suppress("ktlint:standard:function-naming")
@Composable
fun SignOutOldDeviceScreen(
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SignOutOldDeviceViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    LaunchedEffect(uiState.keptSignedIn) {
        if (uiState.keptSignedIn) {
            onNavigate(AuthDestinations.VAULT_HOME)
        }
    }
    VexLockScaffold(
        title = "Old phone",
        modifier = modifier,
        onNavigateUp = { onNavigate(AuthDestinations.RESTORE_SET_PASSWORD) },
    ) {
        Text(
            text = "Sign out your old phone?",
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            text =
                "Your vault was restored on this phone. Sign out your old " +
                    "phone so it can no longer open your vault.",
            style = MaterialTheme.typography.bodyLarge,
        )
        OldDeviceCard(
            name = uiState.oldDeviceName,
            lastActive = uiState.oldDeviceLastActive,
        )
        SignOutActions(
            uiState = uiState,
            viewModel = viewModel,
            onNavigate = onNavigate,
        )
    }
}

@Suppress("ktlint:standard:function-naming")
@Composable
private fun OldDeviceCard(
    name: String,
    lastActive: String,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier =
                    Modifier
                        .size(48.dp)
                        .background(
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = RoundedCornerShape(12.dp),
                        ),
            ) {
                Icon(
                    imageVector = Icons.Filled.Smartphone,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(text = name, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = lastActive,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Suppress("ktlint:standard:function-naming")
@Composable
private fun SignOutActions(
    uiState: SignOutOldDeviceUiState,
    viewModel: SignOutOldDeviceViewModel,
    onNavigate: (String) -> Unit,
) {
    if (uiState.signedOut) {
        Text(
            text = "Old phone signed out",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(modifier = Modifier.height(8.dp))
        VexPrimaryButton(
            text = "Continue to my vault",
            onClick = { onNavigate(AuthDestinations.VAULT_HOME) },
            modifier = Modifier.fillMaxWidth(),
        )
    } else {
        // The design hardcodes saturated brand violet #6D28D9 for the
        // primary here (not the theme dark primary), and "Keep it signed
        // in" is a plain text button, not a full-width outlined one.
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            BrandVioletButton(
                text = "Sign out old device",
                onClick = viewModel::onSignOutOldDevice,
                modifier = Modifier.fillMaxWidth(),
            )
            TextButton(
                onClick = viewModel::onKeepSignedIn,
                modifier = Modifier.height(44.dp),
            ) {
                Text(
                    text = "Keep it signed in",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

/**
 * Primary CTA in saturated brand violet #6D28D9 with white text.
 * Only screen 42 hardcodes this colour (not the theme dark primary),
 * so it lives here instead of growing a sixth parameter on the shared
 * [VexPrimaryButton] (detekt LongParameterList caps it at five).
 * Same metrics as the shared primary: 48dp, 12dp corners, labelLarge.
 */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun BrandVioletButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = VexLockShapes.button,
        colors =
            ButtonDefaults.buttonColors(
                containerColor = VexViolet,
                contentColor = Color.White,
            ),
        contentPadding = PaddingValues(horizontal = 16.dp),
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}
