package tech.auricvex.vexlock.core.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import tech.auricvex.vexlock.core.ui.theme.VexLockMonoTypography
import tech.auricvex.vexlock.core.ui.theme.VexLockShapes

// @Composable functions use PascalCase by Compose convention; ktlint
// function-naming flags them, so these are suppressed, not renamed.

/**
 * 3-column grid of 24 individual bordered word cards (Stitch 05):
 * the grid sits in a surface-container-low container card with an
 * outline-variant border; each word is its own surface-container
 * card (12dp corners, outline-variant border) with its number
 * (label-medium, on-surface-variant) and the word in mono. Spacing
 * follows the design (8dp container padding, 4dp gaps, 4/8dp cell
 * padding); the word is single-line with an ellipsis, as the
 * design's `truncate` — with the design spacing the longest BIP39
 * words (8 letters) fit, so the ellipsis is only a safety net.
 *
 * Takes [tech.auricvex.vexlock.core.model.RecoveryWords.numbered()]
 * pairs. Built here; screen 05 adopts it in a later wave (it
 * currently uses the 2-column RecoveryWordGrid in feature/auth,
 * which keeps all 24 words in one undivided card).
 */
@Suppress("ktlint:standard:function-naming")
@Composable
fun WordGrid(
    words: List<Pair<Int, String>>,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = VexLockShapes.card,
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            words.chunked(3).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    row.forEach { (number, word) ->
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border =
                                BorderStroke(
                                    1.dp,
                                    MaterialTheme.colorScheme.outlineVariant,
                                ),
                        ) {
                            Row(
                                modifier =
                                    Modifier.padding(
                                        horizontal = 4.dp,
                                        vertical = 8.dp,
                                    ),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "%02d".format(number),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = word,
                                    style = VexLockMonoTypography.medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
