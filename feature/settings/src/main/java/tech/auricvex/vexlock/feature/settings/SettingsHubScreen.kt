package tech.auricvex.vexlock.feature.settings

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.ImportExport
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Password
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import tech.auricvex.vexlock.core.ui.components.BottomPillDestination
import tech.auricvex.vexlock.core.ui.components.BottomPillNav
import tech.auricvex.vexlock.core.ui.components.VexLockScaffold
import tech.auricvex.vexlock.core.ui.components.VexPillButton
import tech.auricvex.vexlock.core.ui.theme.LocalVexLockSpacing

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so these are suppressed, not renamed.

/**
 * Screen 08, Settings & Sync — the settings hub. Every row navigates
 * through [onNavigate] with a spec §6.4 route string, except About,
 * which has no route in the spec and opens an in-place dialog instead.
 * The floating Vault / Settings pill nav (Stitch 08) sits below it,
 * like on Vault Home; [onNavigateToVault] is the Vault tab.
 */
@Suppress("ktlint:standard:function-naming")
@Composable
fun SettingsHubScreen(
    onNavigate: (String) -> Unit,
    onNavigateToVault: () -> Unit,
    viewModel: SettingsHubViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val spacing = LocalVexLockSpacing.current
    Box(modifier = Modifier.fillMaxSize()) {
        VexLockScaffold(title = "Settings") {
            SettingsHubSyncSection(state = state, viewModel = viewModel, onNavigate = onNavigate)
            SettingsHubPreferencesSection(onNavigate = onNavigate)
            SettingsHubSecuritySection(state = state, viewModel = viewModel, onNavigate = onNavigate)
            SettingsHubDangerSection(onNavigate = onNavigate)
            // Clearance for the floating pill nav below.
            Spacer(modifier = Modifier.height(72.dp))
        }
        BottomPillNav(
            selected = BottomPillDestination.SETTINGS,
            onVaultClick = onNavigateToVault,
            onSettingsClick = {},
            modifier =
                Modifier
                    .align(Alignment.BottomCenter)
                    .padding(start = spacing.lg, end = spacing.lg, bottom = spacing.lg),
        )
    }
    if (state.showAbout) {
        AlertDialog(
            onDismissRequest = viewModel::onDismissAbout,
            title = { Text(text = "About VexLock", style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    text =
                        "VexLock 1.0 — a family-only, zero-knowledge vault. " +
                            "Your vault is encrypted on this device; the sync server " +
                            "never sees your items.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                TextButton(onClick = viewModel::onDismissAbout) { Text(text = "Close") }
            },
        )
    }
}

@Suppress("ktlint:standard:function-naming")
@Composable
private fun ColumnScope.SettingsHubSyncSection(
    state: SettingsHubUiState,
    viewModel: SettingsHubViewModel,
    onNavigate: (String) -> Unit,
) {
    SettingsSwitchRow(
        title = "Sync",
        subtitle = if (state.syncEnabled) "Sync on · Syncs encrypted items" else "Sync off",
        checked = state.syncEnabled,
        onCheckedChange = viewModel::onSyncToggle,
        icon = Icons.Filled.Sync,
    )
    SettingsRow(
        title = "Encrypted sync",
        subtitle = state.lastSyncedText,
        onClick = null,
        icon = Icons.Filled.CloudDone,
    )
    VexPillButton(text = "Sync now", onClick = viewModel::onSyncNow)
    SettingsRow(
        title = "Pair another device",
        subtitle = "Link a phone or tablet with QR",
        onClick = { onNavigate(SettingsDestinations.PAIRING_QR) },
        icon = Icons.Filled.QrCode2,
    )
}

@Suppress("ktlint:standard:function-naming")
@Composable
private fun ColumnScope.SettingsHubPreferencesSection(onNavigate: (String) -> Unit) {
    SettingsSectionTitle(text = "Vault & preferences")
    SettingsRow(
        title = "Export & Import",
        subtitle = "Back up or bring in items",
        onClick = { onNavigate(SettingsDestinations.EXPORT_IMPORT) },
        icon = Icons.Filled.ImportExport,
    )
    SettingsRow(
        title = "Appearance & Security",
        subtitle = "Theme, auto-lock, clipboard",
        onClick = { onNavigate(SettingsDestinations.APPEARANCE) },
        icon = Icons.Filled.Palette,
    )
    SettingsRow(
        title = "Autofill setup",
        subtitle = "Fill passwords in apps and Chrome",
        onClick = { onNavigate(SettingsDestinations.AUTOFILL) },
        icon = Icons.Filled.Password,
    )
    SettingsRow(
        title = "Secure my vault",
        subtitle = "4-step security checklist",
        onClick = { onNavigate(SettingsDestinations.SECURITY_CHECKLIST) },
        icon = Icons.Filled.VerifiedUser,
    )
}

@Suppress("ktlint:standard:function-naming")
@Composable
private fun ColumnScope.SettingsHubSecuritySection(
    state: SettingsHubUiState,
    viewModel: SettingsHubViewModel,
    onNavigate: (String) -> Unit,
) {
    SettingsRow(
        title = "Change master password",
        subtitle = "Update your unlock passphrase",
        onClick = { onNavigate(SettingsDestinations.CHANGE_PASSWORD) },
        icon = Icons.Filled.Password,
    )
    SettingsRow(
        title = "Show recovery code",
        subtitle = "View your 24-word code or QR",
        onClick = { onNavigate(SettingsDestinations.SHOW_RECOVERY_CODE) },
        icon = Icons.Filled.Visibility,
    )
    SettingsRow(
        title = "Rotate recovery code",
        subtitle = "Replace your 24-word code",
        onClick = { onNavigate(SettingsDestinations.ROTATE_RECOVERY_CODE) },
        icon = Icons.Filled.Autorenew,
    )
    SettingsSwitchRow(
        title = "Biometric unlock",
        subtitle = "Unlock with fingerprint or face",
        checked = state.biometricEnabled,
        onCheckedChange = viewModel::onBiometricToggle,
        icon = Icons.Filled.Fingerprint,
    )
    SettingsRow(
        title = "Lock vault now",
        subtitle = "Return to unlock screen immediately",
        onClick = { onNavigate(SettingsDestinations.UNLOCK) },
        icon = Icons.Filled.Lock,
    )
    SettingsRow(
        title = "About",
        subtitle = "VexLock 1.0 · Privacy & licenses",
        onClick = viewModel::onShowAbout,
        icon = Icons.Filled.Info,
    )
}

@Suppress("ktlint:standard:function-naming")
@Composable
private fun ColumnScope.SettingsHubDangerSection(onNavigate: (String) -> Unit) {
    SettingsSectionTitle(text = "Danger zone")
    SettingsRow(
        title = "Devices & sign out",
        subtitle = "Manage or revoke linked phones",
        onClick = { onNavigate(SettingsDestinations.DEVICES) },
        icon = Icons.Filled.Devices,
    )
    SettingsRow(
        title = "Rotate vault key",
        subtitle = "Re-encrypt your vault with a new key",
        onClick = { onNavigate(SettingsDestinations.ROTATE_VAULT_KEY) },
        icon = Icons.Filled.Key,
    )
}
