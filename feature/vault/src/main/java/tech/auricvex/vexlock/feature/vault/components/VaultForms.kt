package tech.auricvex.vexlock.feature.vault.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import tech.auricvex.vexlock.core.ui.components.VexIconButton
import tech.auricvex.vexlock.core.ui.theme.VexLockMonoTypography
import tech.auricvex.vexlock.core.ui.theme.VexLockShapes

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so these are suppressed, not renamed.

/** Single-line (or multi-line) text field following the design system. */
@Suppress("ktlint:standard:function-naming")
@Composable
fun VaultTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    style: VaultFieldStyle = VaultFieldStyle.SINGLE_LINE,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = modifier.fillMaxWidth(),
        singleLine = style != VaultFieldStyle.MULTI_LINE,
        textStyle =
            if (style == VaultFieldStyle.MONO) {
                VexLockMonoTypography.medium
            } else {
                MaterialTheme.typography.bodyLarge
            },
    )
}

/**
 * One grouped container for a set of [GroupedField]s (Stitch 25 / 39
 * card form): a single surface-container-low card with an
 * outline-variant border and 16dp padding.
 */
@Suppress("ktlint:standard:function-naming")
@Composable
fun GroupedCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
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
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content,
        )
    }
}

/**
 * One field in a grouped container (Stitch 25 / 39): a small
 * uppercase label above a filled input box — not a floating-label
 * outlined box with an in-field placeholder. [placeholder] renders
 * only as faint hint text inside the box.
 */
@Suppress("ktlint:standard:function-naming")
@Composable
fun GroupedField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    mono: Boolean = false,
    singleLine: Boolean = true,
    minLines: Int = 1,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    trailingIcon: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = singleLine,
            minLines = minLines,
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            trailingIcon = trailingIcon,
            placeholder =
                if (placeholder != null) {
                    { Text(placeholder) }
                } else {
                    null
                },
            textStyle =
                if (mono) {
                    VexLockMonoTypography.medium
                } else {
                    MaterialTheme.typography.bodyLarge
                },
            colors =
                OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    disabledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                ),
        )
    }
}

/**
 * Password field: JetBrains Mono text (the design system reserves mono
 * strictly for TOTP codes and passwords) with a visibility toggle.
 * When [onOpenGenerator] is given, the generator (dice) icon sits
 * inside the field next to the visibility toggle (Stitch 07 / 38).
 * Callers that need a weighted width wrap this in a Box.
 */
@Suppress("ktlint:standard:function-naming")
@Composable
fun PasswordField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    visible: Boolean,
    onToggleVisibility: () -> Unit,
    onOpenGenerator: (() -> Unit)? = null,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        visualTransformation =
            if (visible) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        trailingIcon = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (onOpenGenerator != null) {
                    IconButton(onClick = onOpenGenerator) {
                        Icon(
                            imageVector = Icons.Filled.Casino,
                            contentDescription = "Open password generator",
                        )
                    }
                }
                IconButton(onClick = onToggleVisibility) {
                    Icon(
                        imageVector =
                            if (visible) {
                                Icons.Filled.Visibility
                            } else {
                                Icons.Filled.VisibilityOff
                            },
                        contentDescription =
                            if (visible) {
                                "Hide password"
                            } else {
                                "Show password"
                            },
                    )
                }
            }
        },
        textStyle = VexLockMonoTypography.medium,
    )
}

/**
 * Small section label used above each group of fields. An optional
 * leading [icon] renders before the label (Stitch 02 "Favourites"
 * star, tinted [iconTint]).
 */
@Suppress("ktlint:standard:function-naming")
@Composable
fun SectionHeader(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    iconTint: Color = Color.Unspecified,
) {
    if (icon == null) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = modifier,
        )
    } else {
        Row(
            modifier = modifier,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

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

/**
 * TOTP countdown ring: seconds remaining in the current 30-second
 * step. [size] is 64dp by default; Stitch 03's ring is 44dp.
 */
@Suppress("ktlint:standard:function-naming")
@Composable
fun TotpCountdownRing(
    secondsRemaining: Int,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator(
            progress = { secondsRemaining / 30f },
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.secondary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            strokeWidth = 4.dp,
        )
        Text(
            text = secondsRemaining.toString(),
            style = MaterialTheme.typography.titleMedium,
        )
    }
}

/** Transient "Copied to clipboard" confirmation row. */
@Suppress("ktlint:standard:function-naming")
@Composable
fun CopiedMessage(text: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Filled.CheckCircle,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

/** "Login saved" / "Changes saved" confirmation row. */
@Suppress("ktlint:standard:function-naming")
@Composable
fun SavedMessage(text: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Filled.CheckCircle,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

/** Sync reassurance line on the Credential Provider prompt screens. */
@Suppress("ktlint:standard:function-naming")
@Composable
fun SyncNoteRow(text: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Filled.Sync,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/**
 * Labelled value row with a copy button in a filled circular
 * container (item detail screen). Rows carry their own 16dp
 * horizontal / 12dp vertical padding, so dividers in a
 * [DetailGroup] run edge to edge. Pass [trailing] to render a
 * different trailing action instead of the copy button — the
 * Website row opens the site (Stitch 03), it does not copy.
 */
@Suppress("ktlint:standard:function-naming")
@Composable
fun DetailRow(
    label: String,
    value: String,
    onCopy: () -> Unit,
    mono: Boolean = false,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value,
                style =
                    if (mono) {
                        VexLockMonoTypography.medium
                    } else {
                        MaterialTheme.typography.bodyLarge
                    },
            )
        }
        if (trailing != null) {
            trailing()
        } else {
            VexIconButton(
                imageVector = Icons.Filled.ContentCopy,
                contentDescription = "Copy $label",
                onClick = onCopy,
            )
        }
    }
}

/**
 * One shared container for a group of detail rows (Stitch 03):
 * a single surface-container-low card with an outline-variant
 * border. Callers put outline-variant [HorizontalDivider]s between
 * the rows; rows carry their own horizontal padding so the
 * dividers run edge to edge.
 */
@Suppress("ktlint:standard:function-naming")
@Composable
fun DetailGroup(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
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
        Column(content = content)
    }
}
