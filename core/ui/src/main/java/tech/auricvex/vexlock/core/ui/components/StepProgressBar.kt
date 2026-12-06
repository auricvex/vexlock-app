package tech.auricvex.vexlock.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp

// @Composable functions use PascalCase by Compose convention; ktlint
// function-naming flags them, so these are suppressed, not renamed.

/**
 * Two-segment setup progress bar (Stitch 05/24): [totalSteps] 6dp
 * rounded-full segments; the first [currentStep] are primary, the
 * rest surface-variant. Step 1 of 2 fills the first segment only;
 * step 2 of 2 fills both. [currentStep] is 1-based and clamped to
 * [totalSteps].
 *
 * Built here; screens 05/24 adopt it in later waves (both
 * currently show only a "Step N of 2" text label).
 */
@Suppress("ktlint:standard:function-naming")
@Composable
fun StepProgressBar(
    currentStep: Int,
    modifier: Modifier = Modifier,
    totalSteps: Int = 2,
) {
    val done = currentStep.coerceIn(0, totalSteps)
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        repeat(totalSteps) { index ->
            Box(
                modifier =
                    Modifier
                        .weight(1f)
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(
                            if (index < done) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                        ),
            )
        }
    }
}
