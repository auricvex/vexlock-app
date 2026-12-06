package tech.auricvex.vexlock.feature.vault.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import tech.auricvex.vexlock.core.ui.components.VexIconButton

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so these are suppressed, not renamed.

/** Favourite star in a filled circular container (Stitch add / edit headers). */
@Suppress("ktlint:standard:function-naming")
@Composable
fun FavouriteStarButton(
    favourite: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    VexIconButton(
        imageVector =
            if (favourite) {
                Icons.Filled.Star
            } else {
                Icons.Filled.StarBorder
            },
        contentDescription =
            if (favourite) {
                "Remove from favourites"
            } else {
                "Add to favourites"
            },
        onClick = onToggle,
        modifier = modifier,
        tint =
            if (favourite) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
    )
}

/**
 * "Favourited" / "Add to favourites" text next to the star in the
 * top bar (Stitch 07 / 25 / 26 / 38 / 39 / 40 headers).
 */
@Suppress("ktlint:standard:function-naming")
@Composable
fun FavouriteLabel(
    favourite: Boolean,
    modifier: Modifier = Modifier,
) {
    Text(
        text =
            if (favourite) {
                "Favourited"
            } else {
                "Add to favourites"
            },
        style = MaterialTheme.typography.labelMedium,
        color =
            if (favourite) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
        modifier = modifier,
    )
}

/** Save check in a filled circular container (Stitch add / edit headers). */
@Suppress("ktlint:standard:function-naming")
@Composable
fun SaveCheckButton(
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    VexIconButton(
        imageVector = Icons.Filled.Check,
        contentDescription = contentDescription,
        onClick = onClick,
        modifier = modifier,
        tint = MaterialTheme.colorScheme.primary,
    )
}
