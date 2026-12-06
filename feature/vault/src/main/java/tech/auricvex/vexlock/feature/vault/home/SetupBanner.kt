package tech.auricvex.vexlock.feature.vault.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import tech.auricvex.vexlock.core.ui.theme.LocalVexLockSpacing

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so these are suppressed, not renamed.

/**
 * "Finish setting up VexLock" card (Stitch 02): a primary-bordered
 * container, the "0 of 2" pill badge, bordered rows with checkbox
 * dots, and two bordered footer buttons instead of text links.
 */
@Suppress("ktlint:standard:function-naming")
@Composable
internal fun SetupBanner(
    onAutofillClick: () -> Unit,
    onDismiss: () -> Unit,
) {
    val spacing = LocalVexLockSpacing.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
    ) {
        Column(
            modifier = Modifier.padding(spacing.lg),
            verticalArrangement = Arrangement.spacedBy(spacing.md),
        ) {
            SetupBannerHeader()
            SetupBannerRow(
                text = "Make VexLock your autofill",
                onClick = onAutofillClick,
            )
            SetupBannerRow(
                text = "Turn it on in Chrome",
                onClick = onAutofillClick,
            )
            SetupBannerFooter(onDismiss = onDismiss)
        }
    }
}

/** Title + subtitle with the "0 of 2" pill badge. */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun SetupBannerHeader() {
    val spacing = LocalVexLockSpacing.current
    Row(
        horizontalArrangement = Arrangement.spacedBy(spacing.md),
        verticalAlignment = Alignment.Top,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(spacing.xs),
        ) {
            Text(
                text = "Finish setting up VexLock",
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = "Enable autofill for apps and Chrome.",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
            Text(
                text = "0 of 2",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }
    }
}

/** Two bordered footer buttons instead of plain text links. */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun SetupBannerFooter(onDismiss: () -> Unit) {
    val spacing = LocalVexLockSpacing.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        OutlinedButton(
            onClick = onDismiss,
            modifier =
                Modifier
                    .weight(1f)
                    .height(40.dp),
            shape = RoundedCornerShape(8.dp),
            colors =
                ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.onSurface,
                ),
        ) {
            Text(text = "Not now · 24h")
        }
        OutlinedButton(
            onClick = onDismiss,
            modifier =
                Modifier
                    .weight(1f)
                    .height(40.dp),
            shape = RoundedCornerShape(8.dp),
            colors =
                ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.onSurface,
                ),
        ) {
            Text(text = "Don’t ask again")
        }
    }
}

/** One autofill setup row inside the setup banner. */
@Suppress("ktlint:standard:function-naming")
@Composable
internal fun SetupBannerRow(
    text: String,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier =
                    Modifier
                        .size(20.dp)
                        .border(
                            BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
                            CircleShape,
                        ),
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.weight(1f),
            )
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
