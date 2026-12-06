package tech.auricvex.vexlock.core.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

// @Composable functions use PascalCase by Compose convention; ktlint
// function-naming flags them, so these are suppressed, not renamed.

/** Which tab of [BottomPillNav] is selected. */
enum class BottomPillDestination {
    VAULT,
    SETTINGS,
}

/**
 * Floating Vault / Settings pill navigation (Stitch 02/03/06): a
 * full-width (max 358dp) rounded-full bar on surface-container with
 * an outline-variant border and 4dp inner padding. The selected tab
 * is a primary pill — lavender in dark mode, never cyan — with icon
 * and label; the other tab is a plain row. Taps on the selected tab
 * are ignored, so the home tab never stacks another home on top of
 * itself.
 *
 * The FAB sits above this bar; screens place it themselves (only
 * Vault Home has one — the empty vault, screen 06, hides it), so
 * this component is the pill only. It takes route-agnostic
 * callbacks because `:core:ui` cannot depend on the feature
 * modules that own the route strings; callers pass lambdas that
 * navigate to their Vault / Settings destinations.
 */
@Suppress("ktlint:standard:function-naming")
@Composable
fun BottomPillNav(
    selected: BottomPillDestination,
    onVaultClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier =
            modifier
                .fillMaxWidth()
                .widthIn(max = 358.dp),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            PillTab(
                selected = selected == BottomPillDestination.VAULT,
                icon = Icons.Filled.Lock,
                label = "Vault",
                onClick = onVaultClick,
            )
            PillTab(
                selected = selected == BottomPillDestination.SETTINGS,
                icon = Icons.Filled.Settings,
                label = "Settings",
                onClick = onSettingsClick,
            )
        }
    }
}

/** One tab of the pill nav: a primary pill when selected, plain otherwise. */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun RowScope.PillTab(
    selected: Boolean,
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    Surface(
        onClick = { if (!selected) onClick() },
        modifier =
            Modifier
                .weight(1f)
                .height(48.dp),
        shape = CircleShape,
        color =
            if (selected) {
                MaterialTheme.colorScheme.primary
            } else {
                Color.Transparent
            },
    ) {
        Row(
            horizontalArrangement =
                Arrangement.spacedBy(
                    8.dp,
                    Alignment.CenterHorizontally,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint =
                    if (selected) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color =
                    if (selected) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
            )
        }
    }
}
