package tech.auricvex.vexlock.feature.vault.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import tech.auricvex.vexlock.core.model.CardItem
import tech.auricvex.vexlock.core.model.LoginItem
import tech.auricvex.vexlock.core.model.SecureNoteItem
import tech.auricvex.vexlock.core.model.VaultItem

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so these are suppressed, not renamed.

/**
 * One vault row: avatar letter, title, badges, subtitle, copy button.
 * `totpSecondsRemaining` is only shown for logins that have a TOTP
 * secret; pass null for every other row.
 */
@Suppress("ktlint:standard:function-naming")
@Composable
fun VaultItemRow(
    item: VaultItem,
    onClick: () -> Unit,
    onCopy: () -> Unit,
    modifier: Modifier = Modifier,
    totpSecondsRemaining: Int? = null,
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
            ),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ItemAvatar(item)
            Column(
                modifier =
                    Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    ItemBadges(item)
                }
                Text(
                    text = subtitleFor(item, totpSecondsRemaining),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(
                onClick = onCopy,
                modifier = Modifier.size(48.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.ContentCopy,
                    contentDescription = "Copy ${item.title}",
                )
            }
        }
    }
}

/** Circle with the first letter of the item title. */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun ItemAvatar(item: VaultItem) {
    Surface(
        modifier = Modifier.size(40.dp),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = item.title.take(1),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
    }
}

/** Passkey and 2FA badges for a login row; nothing for other item types. */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun ItemBadges(item: VaultItem) {
    val login = item as? LoginItem ?: return
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (login.passkey != null) {
            Badge(text = "Passkey")
        }
        if (login.totpSecret != null) {
            Badge(text = "2FA")
        }
    }
}

/** Small pill badge used for the Passkey / 2FA markers. */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun Badge(text: String) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}

/** Second line of a vault row, per item type. */
private fun subtitleFor(
    item: VaultItem,
    totpSecondsRemaining: Int?,
): String =
    when (item) {
        is LoginItem -> {
            val host =
                item.url
                    .removePrefix("https://")
                    .removePrefix("http://")
                    .substringBefore("/")
            val base = if (item.username.isBlank()) host else "${item.username} · $host"
            if (item.totpSecret != null && totpSecondsRemaining != null) {
                "$base · 2FA ${totpSecondsRemaining}s"
            } else {
                base
            }
        }
        is CardItem -> {
            val lastFour = item.cardNumber.takeLast(4)
            "•••• $lastFour · Exp ${item.expiry}"
        }
        is SecureNoteItem -> "Secure note"
    }
