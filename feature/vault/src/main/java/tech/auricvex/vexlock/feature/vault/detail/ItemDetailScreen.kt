package tech.auricvex.vexlock.feature.vault.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import kotlinx.coroutines.delay
import tech.auricvex.vexlock.core.model.CardItem
import tech.auricvex.vexlock.core.model.LoginItem
import tech.auricvex.vexlock.core.model.SecureNoteItem
import tech.auricvex.vexlock.core.model.VaultItem
import tech.auricvex.vexlock.core.ui.components.VexLockScaffold
import tech.auricvex.vexlock.core.ui.components.VexPrimaryButton
import tech.auricvex.vexlock.core.ui.theme.VexLockMonoTypography
import tech.auricvex.vexlock.feature.vault.VaultDestinations
import tech.auricvex.vexlock.feature.vault.components.CopiedMessage
import tech.auricvex.vexlock.feature.vault.components.DetailRow
import tech.auricvex.vexlock.feature.vault.components.FavouriteStarButton
import tech.auricvex.vexlock.feature.vault.components.TotpCountdownRing

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so these are suppressed, not renamed.

/**
 * Item Detail + 2FA (screen 03). Content branches on the item type;
 * the TOTP card only appears for a login with a TOTP secret.
 */
@Suppress("ktlint:standard:function-naming")
@Composable
fun ItemDetailScreen(
    onNavigate: (String) -> Unit,
    onNavigateUp: () -> Unit,
    viewModel: ItemDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val item = state.item

    ItemDetailEffects(
        state = state,
        viewModel = viewModel,
        onNavigateUp = onNavigateUp,
    )

    VexLockScaffold(
        title = item?.title ?: "Item not found",
        onNavigateUp = onNavigateUp,
        actions = {
            if (item != null) {
                FavouriteStarButton(
                    favourite = item.favourite,
                    onToggle = viewModel::onToggleFavourite,
                )
                IconButton(onClick = { onNavigate(editRouteFor(item)) }) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = "Edit",
                    )
                }
            }
        },
    ) {
        if (item == null) {
            Text(
                text = "This item could not be found.",
                style = MaterialTheme.typography.bodyLarge,
            )
            return@VexLockScaffold
        }
        Text(
            text = item.title,
            style = MaterialTheme.typography.headlineMedium,
        )
        when (item) {
            is LoginItem -> LoginDetailContent(item = item, state = state, viewModel = viewModel)
            is CardItem -> CardDetailContent(item = item, state = state, viewModel = viewModel)
            is SecureNoteItem -> NoteDetailContent(item = item)
        }
        ItemDetailActions(
            item = item,
            state = state,
            onEdit = { onNavigate(editRouteFor(item)) },
            onDelete = viewModel::onDelete,
        )
    }
}

private fun editRouteFor(item: VaultItem): String =
    when (item) {
        is LoginItem -> VaultDestinations.editLogin(item.itemId)
        is CardItem -> VaultDestinations.editCard(item.itemId)
        is SecureNoteItem -> VaultDestinations.editNote(item.itemId)
    }

private fun editLabelFor(item: VaultItem): String =
    when (item) {
        is LoginItem -> "Edit login"
        is CardItem -> "Edit card"
        is SecureNoteItem -> "Edit note"
    }

/** TOTP ticker, copied-message auto-dismiss, and navigate up after delete. */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun ItemDetailEffects(
    state: ItemDetailUiState,
    viewModel: ItemDetailViewModel,
    onNavigateUp: () -> Unit,
) {
    if (state.hasTotp) {
        LaunchedEffect(Unit) {
            while (true) {
                delay(1000)
                viewModel.onTotpTick()
            }
        }
    }
    LaunchedEffect(state.copiedMessage) {
        if (state.copiedMessage != null) {
            delay(2000)
            viewModel.onDismissCopied()
        }
    }
    LaunchedEffect(state.deleted) {
        if (state.deleted) {
            onNavigateUp()
        }
    }
}

/** Added/changed line, Edit button, Delete, and the copied confirmation. */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun ItemDetailActions(
    item: VaultItem,
    state: ItemDetailUiState,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    Text(
        text = state.addedChangedText,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    VexPrimaryButton(
        text = editLabelFor(item),
        onClick = onEdit,
        modifier = Modifier.fillMaxWidth(),
    )
    TextButton(
        onClick = onDelete,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = "Delete this item",
            color = MaterialTheme.colorScheme.error,
        )
    }
    val copiedMessage = state.copiedMessage
    if (copiedMessage != null) {
        CopiedMessage(text = copiedMessage)
    }
}

/** Login fields: TOTP card, username, password, website, passkey. */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun LoginDetailContent(
    item: LoginItem,
    state: ItemDetailUiState,
    viewModel: ItemDetailViewModel,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (state.hasTotp) {
            TotpCard(state = state, onCopy = viewModel::onCopy)
        }
        DetailRow(
            label = "Username",
            value = item.username,
            onCopy = viewModel::onCopy,
        )
        PasswordDetailRow(
            password = item.password,
            visible = state.passwordVisible,
            onToggleVisibility = viewModel::onTogglePasswordVisibility,
            onCopy = viewModel::onCopy,
        )
        DetailRow(
            label = "Website",
            value =
                item.url
                    .removePrefix("https://")
                    .removePrefix("http://")
                    .substringBefore("/"),
            onCopy = viewModel::onCopy,
        )
        val passkey = item.passkey
        if (passkey != null) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Filled.Key,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                )
                Text(
                    text = "Passkey saved for ${passkey.rpId}",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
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

/** Masked password with visibility toggle and copy button. */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun PasswordDetailRow(
    password: String,
    visible: Boolean,
    onToggleVisibility: () -> Unit,
    onCopy: () -> Unit,
) {
    Row(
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
        IconButton(onClick = onCopy) {
            Icon(
                imageVector = Icons.Filled.ContentCopy,
                contentDescription = "Copy password",
            )
        }
    }
}

/** Card fields: cardholder, number, expiry, CVV, notes. */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun CardDetailContent(
    item: CardItem,
    state: ItemDetailUiState,
    viewModel: ItemDetailViewModel,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        DetailRow(
            label = "Cardholder name",
            value = item.cardholderName,
            onCopy = viewModel::onCopy,
        )
        DetailRow(
            label = "Card number",
            value = item.cardNumber,
            onCopy = viewModel::onCopy,
            mono = true,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DetailRow(
                label = "Expiry",
                value = item.expiry,
                onCopy = viewModel::onCopy,
                modifier = Modifier.weight(1f),
            )
            Column(modifier = Modifier.weight(1f)) {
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
            DetailRow(
                label = "Notes",
                value = item.notes,
                onCopy = viewModel::onCopy,
            )
        }
    }
}

/** Secure note body, shown as plain text. */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun NoteDetailContent(item: SecureNoteItem) {
    Text(
        text = item.body,
        style = MaterialTheme.typography.bodyLarge,
    )
}

/** TOTP card: verification code in mono, countdown ring, next code. */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun TotpCard(
    state: ItemDetailUiState,
    onCopy: () -> Unit,
) {
    // The whole card copies the code ("Verification code · tap to copy").
    Card(
        onClick = onCopy,
        modifier = Modifier.fillMaxWidth(),
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
            ),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Filled.Shield,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(48.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Verification code · tap to copy",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = state.totpCode,
                    style = VexLockMonoTypography.code,
                    color = MaterialTheme.colorScheme.secondary,
                )
                Text(
                    text =
                        "Next code ${state.nextTotpCode} · changes in ${state.totpSecondsRemaining} s",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            TotpCountdownRing(secondsRemaining = state.totpSecondsRemaining)
        }
    }
}
