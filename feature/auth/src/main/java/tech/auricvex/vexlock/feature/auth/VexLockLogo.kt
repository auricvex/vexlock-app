package tech.auricvex.vexlock.feature.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.dp

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so these are suppressed, not renamed.

/**
 * The VexLock brand mark (Stitch 01/04): two gradient violet chevrons
 * forming a V over a cyan keyhole, drawn in a 100x100 space and
 * scaled to 56dp. The gradients follow the Stitch SVG exactly —
 * diagonal violet fades on the chevrons, a vertical cyan fade on
 * the keyhole — with each gradient spanning its own shape's bounds.
 */
@Suppress("ktlint:standard:function-naming")
@Composable
fun VexLockLogo(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(56.dp)) {
        val scale = size.width / 100f
        withTransform({ scale(scale, scale) }) {
            val leftViolet =
                Brush.linearGradient(
                    colors = listOf(Color(0xFFA96BFA), Color(0xFF6D28D9)),
                    start = Offset(8f, 14f),
                    end = Offset(50f, 88f),
                )
            val rightViolet =
                Brush.linearGradient(
                    colors = listOf(Color(0xFF7C42E0), Color(0xFF2E0F68)),
                    start = Offset(50f, 14f),
                    end = Offset(92f, 88f),
                )
            val keyCyan =
                Brush.linearGradient(
                    colors = listOf(Color(0xFF5CEBFA), Color(0xFF0EA5D0)),
                    start = Offset(50f, 43.5f),
                    end = Offset(50f, 74f),
                )
            drawPath(path = leftChevronPath(), brush = leftViolet)
            drawPath(path = rightChevronPath(), brush = rightViolet)
            drawCircle(
                brush = keyCyan,
                radius = 8.5f,
                center = Offset(50f, 52f),
            )
            drawPath(path = keyholeStemPath(), brush = keyCyan)
        }
    }
}

/** Left violet chevron of the VexLock mark, in the 100x100 logo space. */
private fun leftChevronPath(): Path =
    Path().apply {
        moveTo(8f, 14f)
        lineTo(38f, 14f)
        lineTo(50f, 44f)
        lineTo(50f, 88f)
        lineTo(20f, 52f)
        close()
    }

/** Right violet chevron of the VexLock mark, in the 100x100 logo space. */
private fun rightChevronPath(): Path =
    Path().apply {
        moveTo(92f, 14f)
        lineTo(62f, 14f)
        lineTo(50f, 44f)
        lineTo(50f, 88f)
        lineTo(80f, 52f)
        close()
    }

/** Cyan keyhole stem of the VexLock mark, in the 100x100 logo space. */
private fun keyholeStemPath(): Path =
    Path().apply {
        moveTo(45.5f, 57f)
        lineTo(54.5f, 57f)
        lineTo(57f, 74f)
        lineTo(43f, 74f)
        close()
    }

/**
 * Logo tile (Stitch 01/04): a 96dp rounded (16dp) container on
 * surface-container-low with an outline-variant border and a soft
 * shadow, holding the [VexLockLogo].
 */
@Suppress("ktlint:standard:function-naming")
@Composable
fun VexLockLogoTile(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.size(96.dp),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 6.dp,
    ) {
        Box(contentAlignment = Alignment.Center) {
            VexLockLogo()
        }
    }
}
