package tech.auricvex.vexlock.feature.generator

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.hilt.navigation.compose.hiltViewModel
import tech.auricvex.vexlock.core.model.GeneratorSettings
import tech.auricvex.vexlock.core.ui.components.VexLockScaffold
import tech.auricvex.vexlock.core.ui.components.VexPrimaryButton
import tech.auricvex.vexlock.core.ui.components.VexSecondaryButton
import tech.auricvex.vexlock.core.ui.theme.LocalVexLockSpacing
import kotlin.math.roundToInt

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so these are suppressed, not renamed.

/**
 * Screen 30, Password Generator (spec §4.7 / §6.4): password slider
 * 12–128 (default 20), symbols toggle, at least one character per
 * class, passphrase 3–8 words (default 4). Phase 2: fake generation
 * only, in the ViewModel — no vexlock-core calls. The generated
 * output renders in monospace so it can be read character by
 * character.
 */
@Suppress("ktlint:standard:function-naming")
@Composable
fun GeneratorScreen(
    onNavigateUp: () -> Unit,
    viewModel: GeneratorViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    VexLockScaffold(title = "Password Generator", onNavigateUp = onNavigateUp) {
        GeneratorModeSelector(
            mode = state.mode,
            onModeChange = viewModel::onModeChange,
        )
        GeneratedOutput(text = state.generated)
        if (state.mode == GeneratorMode.PASSWORD) {
            PasswordControls(
                settings = state.settings,
                onLengthChange = viewModel::onLengthChange,
                onSymbolsChange = viewModel::onSymbolsChange,
            )
        } else {
            PassphraseControls(
                words = state.settings.passphraseWords,
                onWordsChange = viewModel::onPassphraseWordsChange,
            )
        }
        GeneratorActions(
            copied = state.copied,
            onRegenerate = viewModel::onRegenerate,
            onCopy = viewModel::onCopy,
        )
    }
}

/** Password / Passphrase toggle. */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun ColumnScope.GeneratorModeSelector(
    mode: GeneratorMode,
    onModeChange: (GeneratorMode) -> Unit,
) {
    val spacing = LocalVexLockSpacing.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        if (mode == GeneratorMode.PASSWORD) {
            VexPrimaryButton(
                text = "Password",
                onClick = { onModeChange(GeneratorMode.PASSWORD) },
                modifier = Modifier.weight(1f),
            )
            VexSecondaryButton(
                text = "Passphrase",
                onClick = { onModeChange(GeneratorMode.PASSPHRASE) },
                modifier = Modifier.weight(1f),
            )
        } else {
            VexSecondaryButton(
                text = "Password",
                onClick = { onModeChange(GeneratorMode.PASSWORD) },
                modifier = Modifier.weight(1f),
            )
            VexPrimaryButton(
                text = "Passphrase",
                onClick = { onModeChange(GeneratorMode.PASSPHRASE) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

/** The generated output, in monospace. */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun GeneratedOutput(text: String) {
    val spacing = LocalVexLockSpacing.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Text(
            text = text,
            style =
                MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = FontFamily.Monospace,
                ),
            modifier = Modifier.padding(spacing.lg),
        )
    }
}

/** Length slider + symbols toggle for password mode. */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun ColumnScope.PasswordControls(
    settings: GeneratorSettings,
    onLengthChange: (Int) -> Unit,
    onSymbolsChange: (Boolean) -> Unit,
) {
    Text(
        text = "Length: ${settings.length} characters",
        style = MaterialTheme.typography.titleMedium,
    )
    Slider(
        value = settings.length.toFloat(),
        onValueChange = { onLengthChange(it.roundToInt()) },
        valueRange =
            GeneratorSettings.MIN_PASSWORD_LENGTH.toFloat()..GeneratorSettings.MAX_PASSWORD_LENGTH.toFloat(),
        steps = GeneratorSettings.MAX_PASSWORD_LENGTH - GeneratorSettings.MIN_PASSWORD_LENGTH - 1,
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "Symbols",
            style = MaterialTheme.typography.bodyLarge,
        )
        Switch(
            checked = settings.symbols,
            onCheckedChange = onSymbolsChange,
        )
    }
    Text(
        text = "At least one character from every enabled class.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

/** Word-count slider for passphrase mode. */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun ColumnScope.PassphraseControls(
    words: Int,
    onWordsChange: (Int) -> Unit,
) {
    Text(
        text = "Words: $words",
        style = MaterialTheme.typography.titleMedium,
    )
    Slider(
        value = words.toFloat(),
        onValueChange = { onWordsChange(it.roundToInt()) },
        valueRange =
            GeneratorSettings.MIN_PASSPHRASE_WORDS.toFloat()..GeneratorSettings.MAX_PASSPHRASE_WORDS.toFloat(),
        steps = GeneratorSettings.MAX_PASSPHRASE_WORDS - GeneratorSettings.MIN_PASSPHRASE_WORDS - 1,
    )
    Text(
        text = "Words are joined with hyphens.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

/** Regenerate + Copy, with a fake "Copied." confirmation. */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun ColumnScope.GeneratorActions(
    copied: Boolean,
    onRegenerate: () -> Unit,
    onCopy: () -> Unit,
) {
    VexPrimaryButton(
        text = "Regenerate",
        onClick = onRegenerate,
        modifier = Modifier.fillMaxWidth(),
    )
    VexSecondaryButton(
        text = "Copy",
        onClick = onCopy,
        modifier = Modifier.fillMaxWidth(),
    )
    if (copied) {
        Text(
            text = "Copied.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
