package tech.auricvex.vexlock.feature.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import tech.auricvex.vexlock.core.ui.theme.LocalVexLockSemanticColors

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so these are suppressed, not renamed.

/** Small section header inside a settings screen. */
@Suppress("ktlint:standard:function-naming")
@Composable
internal fun SettingsSectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 8.dp),
    )
}

/**
 * One tappable settings row: optional leading icon, title, optional
 * subtitle, and a chevron (or a caller-supplied trailing slot).
 * Minimum 56dp tall, so the 48dp touch target is always met.
 */
@Suppress("ktlint:standard:function-naming")
@Composable
internal fun SettingsRow(
    title: String,
    onClick: (() -> Unit)?,
    icon: ImageVector? = null,
    subtitle: String? = null,
    trailing: @Composable (() -> Unit)? = null,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(16.dp),
        modifier =
            Modifier
                .fillMaxWidth()
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(16.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (trailing != null) {
                trailing()
            } else if (onClick != null) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** A settings row with a trailing on/off switch instead of a chevron. */
@Suppress("ktlint:standard:function-naming")
@Composable
internal fun SettingsSwitchRow(
    title: String,
    subtitle: String?,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    icon: ImageVector? = null,
) {
    SettingsRow(
        title = title,
        onClick = null,
        icon = icon,
        subtitle = subtitle,
        trailing = {
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        },
    )
}

/** Calm informational banner card. */
@Suppress("ktlint:standard:function-naming")
@Composable
internal fun InfoCard(text: String) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(
                imageVector = Icons.Filled.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

/** Which semantic tone a warning banner uses. */
internal enum class WarningTone {
    /** Destructive consequence: the outcome cannot be undone. */
    Error,

    /** Advisory warning (screen 21: other devices need to unlock once). */
    Warning,
}

/**
 * Warning banner card. [tone] picks the semantic colours: [WarningTone.Error]
 * is the red error container for destructive consequences,
 * [WarningTone.Warning] the amber warning container (screens 16, 18, 21).
 * An optional [title] renders as a separate
 * bold heading above the body, as the Stitch designs do — the heading must
 * never be folded into the body copy.
 */
@Suppress("ktlint:standard:function-naming")
@Composable
internal fun WarningCard(
    text: String,
    title: String? = null,
    tone: WarningTone = WarningTone.Error,
) {
    val semanticColors = LocalVexLockSemanticColors.current
    val containerColor =
        if (tone == WarningTone.Warning) {
            semanticColors.warningContainer
        } else {
            MaterialTheme.colorScheme.errorContainer
        }
    val contentColor =
        if (tone == WarningTone.Warning) {
            semanticColors.onWarningContainer
        } else {
            MaterialTheme.colorScheme.onErrorContainer
        }
    val iconTint =
        if (tone == WarningTone.Warning) {
            semanticColors.onWarningContainer
        } else {
            MaterialTheme.colorScheme.error
        }
    Surface(
        color = containerColor,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(
                imageVector = Icons.Filled.Warning,
                contentDescription = null,
                tint = iconTint,
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                if (title != null) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = contentColor,
                    )
                }
                Text(
                    text = text,
                    style =
                        if (title != null) {
                            MaterialTheme.typography.bodySmall
                        } else {
                            MaterialTheme.typography.bodyMedium
                        },
                    color = contentColor,
                )
            }
        }
    }
}

/**
 * A selectable option card (radio behaviour). Used for code choice,
 * conflict choice, CSV format and theme selection. The Stitch designs
 * keep a surface card for the selected option and mark it with a 2px
 * primary border — never a solid violet fill — with a hollow-ring
 * radio dot; the unselected card has a 1px outline-variant border.
 */
@Suppress("ktlint:standard:function-naming")
@Composable
internal fun SelectionCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(16.dp),
        border =
            if (selected) {
                BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
            } else {
                BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            },
        modifier = modifier.fillMaxWidth(),
        onClick = onClick,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            SelectionRadioDot(selected = selected)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** Hollow-ring radio dot, as the Stitch option cards draw it. */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun SelectionRadioDot(selected: Boolean) {
    Box(
        modifier =
            Modifier
                .size(20.dp)
                .background(
                    color =
                        if (selected) {
                            MaterialTheme.colorScheme.surfaceContainerLowest
                        } else {
                            Color.Transparent
                        },
                    shape = CircleShape,
                ).border(
                    width = if (selected) 4.dp else 2.dp,
                    color =
                        if (selected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outline
                        },
                    shape = CircleShape,
                ),
    )
}

/** Password field with a show/hide toggle. */
@Suppress("ktlint:standard:function-naming")
@Composable
internal fun PasswordTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    showPassword: Boolean,
    onToggleVisibility: () -> Unit,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        visualTransformation =
            if (showPassword) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
        trailingIcon = {
            IconButton(onClick = onToggleVisibility) {
                Icon(
                    imageVector =
                        if (showPassword) {
                            Icons.Filled.VisibilityOff
                        } else {
                            Icons.Filled.Visibility
                        },
                    contentDescription =
                        if (showPassword) {
                            "Hide password"
                        } else {
                            "Show password"
                        },
                )
            }
        },
        modifier = Modifier.fillMaxWidth(),
    )
}
