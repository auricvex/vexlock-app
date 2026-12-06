package tech.auricvex.vexlock.feature.generator

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import tech.auricvex.vexlock.core.model.GeneratorSettings
import tech.auricvex.vexlock.core.ui.theme.VexLockMonoTypography
import tech.auricvex.vexlock.core.ui.theme.VexLockShapes
import kotlin.math.roundToInt

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so these are suppressed, not renamed.

/** One grouped options container (Stitch 30). */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun GeneratorOptionsCard(content: @Composable ColumnScope.() -> Unit) {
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
fun ColumnScope.PasswordControls(
    settings: GeneratorSettings,
    onLengthChange: (Int) -> Unit,
    onSymbolsChange: (Boolean) -> Unit,
) {
    GeneratorOptionsCard {
        PasswordLengthSection(
            settings = settings,
            onLengthChange = onLengthChange,
        )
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

/** Length label + value, slider, and 12 / 128 endpoint labels. */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun PasswordLengthSection(
    settings: GeneratorSettings,
    onLengthChange: (Int) -> Unit,
) {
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
}

/** Word-count slider for passphrase mode. */
@Suppress("ktlint:standard:function-naming")
@Composable
fun ColumnScope.PassphraseControls(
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
