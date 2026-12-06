package tech.auricvex.vexlock.feature.generator

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import kotlinx.coroutines.delay
import tech.auricvex.vexlock.core.model.GeneratorSettings
import tech.auricvex.vexlock.core.ui.components.PasswordStrength
import tech.auricvex.vexlock.core.ui.components.PasswordStrengthIndicator
import tech.auricvex.vexlock.core.ui.components.VexIconButton
import tech.auricvex.vexlock.core.ui.components.VexPrimaryButton
import tech.auricvex.vexlock.core.ui.theme.VexLockMonoTypography
import tech.auricvex.vexlock.core.ui.theme.VexLockShapes
import kotlin.math.roundToInt

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so these are suppressed, not renamed.

/**
 * Screen 30, Password Generator (spec §4.7 / §6.4), as a bottom
 * sheet (Stitch 30): "Generate password" with a close button, the
 * generated output with the strength bar, Password / Passphrase
 * tabs, a Length 12–128 slider (default 20) or a Words 3–8 slider
 * (default 4), and a "Use this password" CTA. Phase 2: fake
 * generation only, in the ViewModel — no vexlock-core calls. The
 * generated output renders in monospace so it can be read character
 * by character.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Suppress("ktlint:standard:function-naming")
@Composable
fun GeneratorScreen(
    onNavigateUp: () -> Unit,
    viewModel: GeneratorViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    LaunchedEffect(state.used) {
        if (state.used) {
            delay(900)
            onNavigateUp()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onNavigateUp,
        sheetState = sheetState,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp)
                    .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            GeneratorSheetHeader(onClose = onNavigateUp)
            GeneratedOutput(
                text = state.generated,
                onCopy = viewModel::onCopy,
                onRegenerate = viewModel::onRegenerate,
            )
            GeneratorModeTabs(
                mode = state.mode,
                onModeChange = viewModel::onModeChange,
            )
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
            VexPrimaryButton(
                text =
                    if (state.mode == GeneratorMode.PASSWORD) {
                        "Use this password"
                    } else {
                        "Use this passphrase"
                    },
                onClick = viewModel::onUsePassword,
                modifier = Modifier.fillMaxWidth(),
            )
            PassphrasePreviewCard(onUse = viewModel::onUsePassphrasePreview)
            if (state.copied || state.used) {
                Text(
                    text = "Password copied",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** Sheet header: close button, centred title, balancing spacer. */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun GeneratorSheetHeader(onClose: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        VexIconButton(
            imageVector = Icons.Filled.Close,
            contentDescription = "Close",
            onClick = onClose,
            tint = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = "Generate password",
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.size(40.dp))
    }
}

/** The generated output in monospace, with copy / regenerate and the strength bar. */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun GeneratedOutput(
    text: String,
    onCopy: () -> Unit,
    onRegenerate: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = VexLockShapes.card,
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
        border =
            BorderStroke(
                1.dp,
                MaterialTheme.colorScheme.outlineVariant,
            ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = text,
                    style = VexLockMonoTypography.medium,
                    modifier = Modifier.weight(1f),
                )
                VexIconButton(
                    imageVector = Icons.Filled.ContentCopy,
                    contentDescription = "Copy generated password",
                    onClick = onCopy,
                    tint = MaterialTheme.colorScheme.primary,
                )
                VexIconButton(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = "Regenerate password",
                    onClick = onRegenerate,
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
            PasswordStrengthIndicator(strength = PasswordStrength.STRONG)
        }
    }
}

/** Password / Passphrase segmented tabs. */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun GeneratorModeTabs(
    mode: GeneratorMode,
    onModeChange: (GeneratorMode) -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        GeneratorModeTab(
            text = "Password",
            selected = mode == GeneratorMode.PASSWORD,
            onClick = { onModeChange(GeneratorMode.PASSWORD) },
            modifier = Modifier.weight(1f),
        )
        GeneratorModeTab(
            text = "Passphrase",
            selected = mode == GeneratorMode.PASSPHRASE,
            onClick = { onModeChange(GeneratorMode.PASSPHRASE) },
            modifier = Modifier.weight(1f),
        )
    }
}

/** One tab of the segmented mode switch. */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun GeneratorModeTab(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier
                .height(40.dp)
                .clip(CircleShape)
                .background(
                    if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        Color.Transparent
                    },
                )
                .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color =
                if (selected) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
        )
    }
}

/** One grouped options container (Stitch 30). */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun GeneratorOptionsCard(
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = VexLockShapes.card,
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
        border =
            BorderStroke(
                1.dp,
                MaterialTheme.colorScheme.outlineVariant,
            ),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            content = content,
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
    GeneratorOptionsCard {
        Column(
            modifier = Modifier.padding(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Length",
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = settings.length.toString(),
                    style = VexLockMonoTypography.medium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            // Continuous slider (steps = 0): discrete steps render a
            // tick at every stop, which reads as a dotted track.
            Slider(
                value = settings.length.toFloat(),
                onValueChange = { onLengthChange(it.roundToInt()) },
                valueRange =
                    GeneratorSettings.MIN_PASSWORD_LENGTH.toFloat()..GeneratorSettings.MAX_PASSWORD_LENGTH.toFloat(),
                steps = 0,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = GeneratorSettings.MIN_PASSWORD_LENGTH.toString(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = GeneratorSettings.MAX_PASSWORD_LENGTH.toString(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Include symbols",
                    style = MaterialTheme.typography.bodyLarge,
                )
                Text(
                    text = "At least one character per class",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(
                checked = settings.symbols,
                onCheckedChange = onSymbolsChange,
            )
        }
    }
}

/** Word-count slider for passphrase mode. */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun ColumnScope.PassphraseControls(
    words: Int,
    onWordsChange: (Int) -> Unit,
) {
    GeneratorOptionsCard {
        Column(
            modifier = Modifier.padding(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Words",
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = words.toString(),
                    style = VexLockMonoTypography.medium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            // Continuous slider (steps = 0): see PasswordControls.
            Slider(
                value = words.toFloat(),
                onValueChange = { onWordsChange(it.roundToInt()) },
                valueRange =
                    GeneratorSettings.MIN_PASSPHRASE_WORDS.toFloat()..GeneratorSettings.MAX_PASSPHRASE_WORDS.toFloat(),
                steps = 0,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "${GeneratorSettings.MIN_PASSPHRASE_WORDS} words",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "${GeneratorSettings.MAX_PASSPHRASE_WORDS} words",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** Static passphrase example with a "Use" pill (Stitch 30). */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun PassphrasePreviewCard(onUse: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = VexLockShapes.card,
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
        border =
            BorderStroke(
                1.dp,
                MaterialTheme.colorScheme.outlineVariant,
            ),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Passphrase preview",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = DESIGN_PASSPHRASE_PREVIEW,
                    style = VexLockMonoTypography.medium,
                )
            }
            Surface(
                onClick = onUse,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
            ) {
                Text(
                    text = "Use",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
            }
        }
    }
}
