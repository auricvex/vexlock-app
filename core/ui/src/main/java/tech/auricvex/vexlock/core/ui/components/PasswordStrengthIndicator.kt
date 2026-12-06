package tech.auricvex.vexlock.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import tech.auricvex.vexlock.core.ui.theme.LocalVexLockSemanticColors

// @Composable functions use PascalCase by Compose convention; ktlint
// function-naming flags them, so these are suppressed, not renamed.

/**
 * Password strength levels. The fill fraction follows the Stitch 24
 * design: "Strong" fills four fifths of the bar.
 */
enum class PasswordStrength(
    val fraction: Float,
    val label: String,
) {
    WEAK(0.25f, "Weak"),
    MEDIUM(0.5f, "Medium"),
    STRONG(0.8f, "Strong"),
}

/**
 * Password strength bar + label (Stitch 24): a 6dp rounded-full
 * track on surface-variant with a coloured fill, and a label in the
 * same colour. "Strong" is success green (#55DF94 dark / #006D3F
 * light, from [LocalVexLockSemanticColors]) — NEVER cyan: cyan is
 * reserved for 2FA codes and live sync. Weak is error, Medium is
 * warning.
 *
 * Built here; screens 07/24/30 adopt it in later waves (24
 * currently shows a bare strength label, 07 shows none).
 */
@Suppress("ktlint:standard:function-naming")
@Composable
fun PasswordStrengthIndicator(
    strength: PasswordStrength,
    modifier: Modifier = Modifier,
) {
    val semanticColors = LocalVexLockSemanticColors.current
    val color: Color =
        when (strength) {
            PasswordStrength.WEAK -> MaterialTheme.colorScheme.error
            PasswordStrength.MEDIUM -> semanticColors.warning
            PasswordStrength.STRONG -> semanticColors.success
        }
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier =
                Modifier
                    .weight(1f)
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
        ) {
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth(strength.fraction)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(color),
            )
        }
        Text(
            text = strength.label,
            style = MaterialTheme.typography.labelMedium,
            color = color,
        )
    }
}
