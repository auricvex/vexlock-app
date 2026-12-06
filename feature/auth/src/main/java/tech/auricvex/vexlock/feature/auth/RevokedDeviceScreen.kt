package tech.auricvex.vexlock.feature.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NoAccounts
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import tech.auricvex.vexlock.core.ui.components.VexPrimaryButton
import tech.auricvex.vexlock.core.ui.components.VexSecondaryButton

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so these are suppressed, not renamed.

/** Screen 20 — Revoked Device (spec §6.4, route `revoked`). */
@Suppress("ktlint:standard:function-naming")
@Composable
fun RevokedDeviceScreen(
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    // Stitch 20 has no top bar ("Signed out" was an extra header the
    // design doesn't have): a centred icon, headline and subtitle,
    // then the two actions. The "Local vault data cleared" line was
    // redundant — the subtitle already says the data was cleared.
    AuthBackground(modifier = modifier) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 32.dp)
                    .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically),
        ) {
            Icon(
                imageVector = Icons.Filled.NoAccounts,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.error,
            )
            RevokedDeviceHeading()
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                VexPrimaryButton(
                    text = "Restore my vault",
                    onClick = { onNavigate(AuthDestinations.RESTORE_RECOVERY_CODE) },
                    modifier = Modifier.fillMaxWidth(),
                )
                VexSecondaryButton(
                    text = "Start fresh",
                    onClick = { onNavigate(AuthDestinations.SETUP_MASTER_PASSWORD) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

/** Centred headline + subtitle (Stitch 20). */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun RevokedDeviceHeading() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = "This device was signed out",
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
        )
        Text(
            text =
                "Another device removed access for this phone. " +
                    "Local vault data has been cleared for your safety.",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 280.dp),
        )
    }
}
