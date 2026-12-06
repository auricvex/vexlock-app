package tech.auricvex.vexlock.core.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// @Composable functions use PascalCase by Compose convention; ktlint
// function-naming flags them, so these are suppressed, not renamed.

/**
 * Top-bar / row icon button in a filled circular container
 * (Stitch 02/03/06): a 40dp circle on surface-container-high with
 * the icon tinted [tint] (on-surface-variant by default). Replaces
 * bare [androidx.compose.material3.IconButton]s, whose icons float on
 * the screen background with no container — the detail screen's
 * copy / visibility / back / star / edit actions and the home rows'
 * copy buttons all use this.
 *
 * The FAB and the pill nav do NOT use this: the FAB is a
 * [androidx.compose.material3.FloatingActionButton] and the pill nav
 * is [BottomPillNav].
 */
@Suppress("ktlint:standard:function-naming")
@Composable
fun VexIconButton(
    imageVector: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    tint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.size(size),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = imageVector,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}
