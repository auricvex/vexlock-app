package tech.auricvex.vexlock.feature.vault.detail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import tech.auricvex.vexlock.core.model.CardItem
import tech.auricvex.vexlock.core.model.LoginItem
import tech.auricvex.vexlock.core.model.PasskeyInfo
import tech.auricvex.vexlock.core.model.SecureNoteItem
import tech.auricvex.vexlock.core.ui.components.VexIconButton
import tech.auricvex.vexlock.core.ui.theme.VexLockMonoTypography
import tech.auricvex.vexlock.feature.vault.components.DetailGroup
import tech.auricvex.vexlock.feature.vault.components.DetailRow
import tech.auricvex.vexlock.feature.vault.components.TotpCard

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so these are suppressed, not renamed.

/**
 * Login fields: TOTP card (only for a login with a TOTP secret),
 * then username / password / website in one shared container, the
 * passkey card, and notes. The Website row opens the site — its
 * trailing action is open-in-new, not copy.
 */
@Suppress("ktlint:standard:function-naming")
@Composable
internal fun LoginDetailContent(
    item: LoginItem,
    state: ItemDetailUiState,
    viewModel: ItemDetailViewModel,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (state.hasTotp) {
            TotpCard(
                totpCode = state.totpCode,
                nextTotpCode = state.nextTotpCode,
                secondsRemaining = state.totpSecondsRemaining,
                onCopy = viewModel::onCopy,
            )
        }
        LoginFieldsGroup(item = item, state = state, viewModel = viewModel)
        val passkey = item.passkey
        if (passkey != null) {
            PasskeyCard(passkey = passkey)
        }
        if (item.notes.isNotBlank()) {
            DetailRow(
                label = "Notes",
                value = item.notes,
                onCopy = viewModel::onCopy,
            )
        }
    }
}

/**
 * Username / password / website in one shared container. The
 * Website row opens the site — its trailing action is open-in-new,
 * not copy.
 */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun LoginFieldsGroup(
    item: LoginItem,
    state: ItemDetailUiState,
    viewModel: ItemDetailViewModel,
) {
    DetailGroup {
        DetailRow(
            label = "Username",
            value = item.username,
            onCopy = viewModel::onCopy,
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        PasswordDetailRow(
            password = item.password,
            visible = state.passwordVisible,
            onToggleVisibility = viewModel::onTogglePasswordVisibility,
            onCopy = viewModel::onCopy,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        DetailRow(
            label = "Website",
            value =
                item.url
                    .removePrefix("https://")
                    .removePrefix("http://")
                    .substringBefore("/"),
            onCopy = viewModel::onCopy,
            trailing = {
                VexIconButton(
                    imageVector = Icons.Filled.OpenInNew,
                    contentDescription = "Open website",
                    onClick = viewModel::onOpenWebsite,
                )
            },
        )
    }
}

/** "Passkey saved for ..." card (Stitch 03). */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun PasskeyCard(passkey: PasskeyInfo) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                modifier = Modifier.size(36.dp),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Key,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Text(
                text = "Passkey saved for ${passkey.rpId}",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

/** Masked password with visibility toggle and copy button, both in circular containers. */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun PasswordDetailRow(
    password: String,
    visible: Boolean,
    onToggleVisibility: () -> Unit,
    onCopy: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Password",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = if (visible) password else "••••••••••••",
                style = VexLockMonoTypography.medium,
            )
        }
        VexIconButton(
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
            onClick = onToggleVisibility,
        )
        VexIconButton(
            imageVector = Icons.Filled.ContentCopy,
            contentDescription = "Copy password",
            onClick = onCopy,
        )
    }
}

/** Card fields: cardholder, number, expiry, CVV, notes — one shared container. */
@Suppress("ktlint:standard:function-naming")
@Composable
internal fun CardDetailContent(
    item: CardItem,
    state: ItemDetailUiState,
    viewModel: ItemDetailViewModel,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        DetailGroup {
            DetailRow(
                label = "Cardholder name",
                value = item.cardholderName,
                onCopy = viewModel::onCopy,
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            DetailRow(
                label = "Card number",
                value = item.cardNumber,
                onCopy = viewModel::onCopy,
                mono = true,
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    DetailRow(
                        label = "Expiry",
                        value = item.expiry,
                        onCopy = viewModel::onCopy,
                    )
                }
                Column(
                    modifier =
                        Modifier
                            .weight(1f)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    Text(
                        text = "CVV",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = if (state.passwordVisible) item.cvv else "•••",
                        style = VexLockMonoTypography.medium,
                    )
                }
            }
            if (item.notes.isNotBlank()) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                DetailRow(
                    label = "Notes",
                    value = item.notes,
                    onCopy = viewModel::onCopy,
                )
            }
        }
    }
}

/** Secure note body, shown as plain text. */
@Suppress("ktlint:standard:function-naming")
@Composable
internal fun NoteDetailContent(item: SecureNoteItem) {
    Text(
        text = item.body,
        style = MaterialTheme.typography.bodyLarge,
    )
}
