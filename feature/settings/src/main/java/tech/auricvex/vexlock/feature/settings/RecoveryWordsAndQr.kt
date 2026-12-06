package tech.auricvex.vexlock.feature.settings

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import tech.auricvex.vexlock.core.model.RecoveryWords
import tech.auricvex.vexlock.core.ui.theme.VexLockMonoTypography

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so these are suppressed, not renamed.

/** The 24 recovery words as a two-column grid, numbered 01–24 in mono. */
@Suppress("ktlint:standard:function-naming")
@Composable
internal fun RecoveryWordsGrid(words: RecoveryWords) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        words.numbered().chunked(2).forEach { row ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                row.forEach { (number, word) ->
                    RecoveryWordCell(number = number, word = word, modifier = Modifier.weight(1f))
                }
                // A final odd row keeps its two-column width.
                if (row.size == 1) {
                    Box(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Suppress("ktlint:standard:function-naming")
@Composable
private fun RecoveryWordCell(
    number: Int,
    word: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier,
    ) {
        Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)) {
            Text(
                text = number.toString().padStart(2, '0'),
                style = VexLockMonoTypography.medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "  $word",
                style = VexLockMonoTypography.medium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

/**
 * Fake QR graphic: a placeholder box with a deterministic finder-pattern
 * motif, NOT a real QR code. Phase 4 replaces this with a real
 * encrypted-QR render.
 */
@Suppress("ktlint:standard:function-naming")
@Composable
internal fun FakeQrPlaceholder(modifier: Modifier = Modifier) {
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                    shape = RoundedCornerShape(16.dp),
                ).padding(24.dp),
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val modules = 21
            val module = size.minDimension / modules
            val dark = Color(0xFF160F2A)
            val light = Color.White
            drawRect(color = light, size = size)
            for (y in 0 until modules) {
                for (x in 0 until modules) {
                    val inFinder =
                        (x < 7 && y < 7) || (x >= modules - 7 && y < 7) || (x < 7 && y >= modules - 7)
                    val filled =
                        if (inFinder) {
                            isFinderFilled(x, y, modules)
                        } else {
                            // Deterministic pseudo-random fill; no runtime randomness.
                            (x * 31 + y * 17 + x * y) % 7 < 3
                        }
                    if (filled) {
                        drawRect(
                            color = dark,
                            topLeft = Offset(x * module, y * module),
                            size = Size(module, module),
                        )
                    }
                }
            }
        }
    }
}

/** Finder-pattern squares (7x7) of a QR code, anchored at a corner. */
private fun isFinderFilled(
    x: Int,
    y: Int,
    modules: Int,
): Boolean {
    val fx = finderOffset(x, modules)
    val fy = finderOffset(y, modules)
    // Outer ring plus the centre 3x3 block.
    return fx != null &&
        fy != null &&
        (fx == 0 || fx == 6 || fy == 0 || fy == 6 || (fx in 2..4 && fy in 2..4))
}

/** Offset of a coordinate inside its corner finder square, or null. */
private fun finderOffset(
    value: Int,
    modules: Int,
): Int? =
    when {
        value < 7 -> value
        value >= modules - 7 -> value - (modules - 7)
        else -> null
    }
