package tech.auricvex.vexlock.feature.settings

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentPasteOff
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Timer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import tech.auricvex.vexlock.core.ui.components.VexLockScaffold

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so these are suppressed, not renamed.

/** Screen 32, Settings · Appearance & Security. */
@Suppress("ktlint:standard:function-naming")
@Composable
fun AppearanceScreen(
    onNavigateUp: () -> Unit,
    viewModel: AppearanceViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    VexLockScaffold(title = "Settings", onNavigateUp = onNavigateUp) {
        SettingsSectionTitle(text = "Appearance")
        SettingsRow(
            title = "Theme",
            subtitle = "Choose how VexLock looks",
            onClick = null,
            icon = Icons.Filled.Palette,
        )
        SelectionCard(
            title = "System",
            subtitle = "Follow your phone setting",
            selected = state.theme == ThemeChoice.SYSTEM,
            onClick = { viewModel.onSelectTheme(ThemeChoice.SYSTEM) },
        )
        SelectionCard(
            title = "Light",
            subtitle = "Bright violet surfaces",
            selected = state.theme == ThemeChoice.LIGHT,
            onClick = { viewModel.onSelectTheme(ThemeChoice.LIGHT) },
        )
        SelectionCard(
            title = "Dark",
            subtitle = "Deep violet surfaces",
            selected = state.theme == ThemeChoice.DARK,
            onClick = { viewModel.onSelectTheme(ThemeChoice.DARK) },
        )
        SettingsSectionTitle(text = "Security")
        SettingsRow(
            title = "Auto-lock",
            subtitle = "Lock after ${state.autoLockSeconds} seconds",
            onClick = null,
            icon = Icons.Filled.Timer,
        )
        SettingsRow(
            title = "Clipboard protection",
            subtitle = "Clear copied passwords after ${state.clipboardClearSeconds} seconds",
            onClick = null,
            icon = Icons.Filled.ContentPasteOff,
        )
    }
}
