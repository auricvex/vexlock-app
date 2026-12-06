package tech.auricvex.vexlock.feature.vault.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import tech.auricvex.vexlock.core.ui.theme.VexLockMonoTypography
import tech.auricvex.vexlock.core.ui.theme.VexLockShapes

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so these are suppressed, not renamed.

/**
 * TOTP card (Stitch 03): a secondary-bordered container; a header
 * row with the shield, the "Verification code · tap to copy" label
 * and the countdown ring; the code centred in mono 32sp on-surface;
 * the next code and seconds line centred below it. The whole card
 * copies the code.
 *
 * Only rendered for a login with a TOTP secret (see
 * `ItemDetailUiState.hasTotp`); the fake vault's TOTP item is
 * Proton Mail, not GitHub, so the verification tour must open the
 * Proton item (`item/00000000-0000-0000-0000-000000000002`) to see
 * this card.
 */
@Suppress("ktlint:standard:function-naming")
@Composable
fun TotpCard(
    totpCode: String,
    nextTotpCode: String,
    secondsRemaining: Int,
    onCopy: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onCopy,
        modifier = modifier.fillMaxWidth(),
        shape = VexLockShapes.card,
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Filled.Shield,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = "Verification code · tap to copy".uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f),
                )
                TotpCountdownRing(secondsRemaining = secondsRemaining, size = 44.dp)
            }
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = totpCode,
                    style = VexLockMonoTypography.code,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text =
                        "Next code $nextTotpCode · changes in $secondsRemaining s",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}
