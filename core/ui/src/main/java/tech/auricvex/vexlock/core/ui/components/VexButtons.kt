package tech.auricvex.vexlock.core.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import tech.auricvex.vexlock.core.ui.theme.VexLockShapes

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so these are suppressed, not renamed.

/**
 * Primary CTA: filled, 12dp corners, 48dp minimum touch target.
 * Full-width everywhere the Stitch design makes it full-width
 * (pass `Modifier.fillMaxWidth()`); content-width where the design
 * does not (screen 06 "Add your first login", screen 09 "Done").
 * An optional leading [icon] (screen 06's add icon, screen 17's QR
 * icon) renders before the label. [containerColor]/[contentColor]
 * override the theme primary only where a design hardcodes its own
 * colour (screen 42's saturated brand violet #6D28D9); they default
 * to the theme primary / on-primary.
 */
@Suppress("ktlint:standard:function-naming")
@Composable
fun VexPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    containerColor: Color? = null,
    contentColor: Color? = null,
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        enabled = enabled,
        shape = VexLockShapes.button,
        colors =
            ButtonDefaults.buttonColors(
                containerColor = containerColor ?: MaterialTheme.colorScheme.primary,
                contentColor = contentColor ?: MaterialTheme.colorScheme.onPrimary,
            ),
        contentPadding = PaddingValues(horizontal = 16.dp),
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}

/**
 * Secondary action: outlined, same size and corners as primary.
 * An optional leading [icon] (screen 17's copy icon) renders before
 * the label.
 */
@Suppress("ktlint:standard:function-naming")
@Composable
fun VexSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        enabled = enabled,
        shape = VexLockShapes.button,
        contentPadding = PaddingValues(horizontal = 16.dp),
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}

/**
 * Destructive action: full-width outlined button in error colours
 * (Stitch 03 "Delete this item"). A text link is not a button:
 * delete is a 44dp tappable target with an error border, so it
 * reads as the destructive action it is.
 */
@Suppress("ktlint:standard:function-naming")
@Composable
fun VexDestructiveButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(44.dp),
        enabled = enabled,
        shape = VexLockShapes.button,
        colors =
            ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.error,
            ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
        contentPadding = PaddingValues(horizontal = 16.dp),
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}
