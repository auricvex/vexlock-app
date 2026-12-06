package tech.auricvex.vexlock.core.ui.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import tech.auricvex.vexlock.core.ui.theme.VexLockShapes

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so these are suppressed, not renamed.

/** Primary CTA: filled, 12dp corners, 48dp minimum touch target. */
@Suppress("ktlint:standard:function-naming")
@Composable
fun VexPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        enabled = enabled,
        shape = VexLockShapes.button,
        contentPadding = PaddingValues(horizontal = 16.dp),
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}

/** Secondary action: outlined, same size and corners as primary. */
@Suppress("ktlint:standard:function-naming")
@Composable
fun VexSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        enabled = enabled,
        shape = VexLockShapes.button,
        contentPadding = PaddingValues(horizontal = 16.dp),
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}
