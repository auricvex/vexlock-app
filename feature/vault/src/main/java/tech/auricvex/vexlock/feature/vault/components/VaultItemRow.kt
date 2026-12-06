package tech.auricvex.vexlock.feature.vault.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Description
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import tech.auricvex.vexlock.core.model.CardItem
import tech.auricvex.vexlock.core.model.LoginItem
import tech.auricvex.vexlock.core.model.SecureNoteItem
import tech.auricvex.vexlock.core.model.VaultItem
import tech.auricvex.vexlock.core.ui.components.VexIconButton

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so these are suppressed, not renamed.

/**
 * One vault row, bare (no card of its own): a 44dp rounded-square
 * avatar tile, title + badges, a single-line subtitle, and a copy
 * button in a filled circular container. Rows live inside
 * [VaultItemGroup]'s single shared container (Stitch 02) — never
 * as individual cards.
 */
@Suppress("ktlint:standard:function-naming")
@Composable
fun VaultItemRow(
    item: VaultItem,
    onClick: () -> Unit,
    onCopy: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .clickable(onClick = onClick)
                .padding(horizontal = 12.dp, vertical = 8.dp),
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
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                ItemBadges(item)
            }
            Text(
                text = subtitleFor(item),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        VexIconButton(
            imageVector = Icons.Filled.ContentCopy,
            contentDescription = "Copy ${item.title}",
            onClick = onCopy,
        )
    }
}

/**
 * One shared container for a group of vault rows (Stitch 02):
 * a single surface-container-low card with an outline-variant
 * border; rows inside are divided by outline-variant dividers.
 * Used for the Favourites section and the All items section.
 */
@Suppress("ktlint:standard:function-naming")
@Composable
fun VaultItemGroup(
    items: List<VaultItem>,
    onItemClick: (VaultItem) -> Unit,
    onCopy: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column {
            items.forEachIndexed { index, item ->
                if (index > 0) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
                VaultItemRow(
                    item = item,
                    onClick = { onItemClick(item) },
                    onCopy = onCopy,
                )
            }
        }
    }
}

/**
 * 44dp rounded-square avatar tile (Stitch 02): the first letter for
 * a login, the card / note icon for other types. Login tiles use
 * the primary container; card and note tiles use
 * surface-container-high with their Material icon.
 */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun ItemAvatar(item: VaultItem) {
    Surface(
        modifier = Modifier.size(44.dp),
        shape = RoundedCornerShape(12.dp),
        color =
            if (item is LoginItem) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceContainerHigh
            },
    ) {
        Box(contentAlignment = Alignment.Center) {
            when (item) {
                is LoginItem ->
                    Text(
                        text = item.title.take(1),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                is CardItem ->
                    Icon(
                        imageVector = Icons.Filled.CreditCard,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                is SecureNoteItem ->
                    Icon(
                        imageVector = Icons.Filled.Description,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
            }
        }
    }
}

/**
 * Passkey and 2FA badges for a login row; nothing for other item
 * types. The Passkey badge is surface-container-high with primary
 * text; the 2FA badge is secondary-container with
 * on-secondary-container text (Stitch 02). The 2FA badge follows
 * [LoginItem.twoFactorEnabled], not the TOTP secret.
 */
@Suppress("ktlint:standard:function-naming")
@Composable
fun ItemBadges(item: VaultItem) {
    val login = item as? LoginItem ?: return
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (login.passkey != null) {
            Badge(
                text = "Passkey",
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.primary,
            )
        }
        if (login.twoFactorEnabled) {
            Badge(
                text = "2FA",
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }
    }
}

/** Small pill badge used for the Passkey / 2FA markers. */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun Badge(
    text: String,
    containerColor: Color,
    contentColor: Color,
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = containerColor,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}

/**
 * Second line of a vault row, per item type (Stitch 02). An email
 * username stands alone — it already identifies the account —
 * while a bare username is shown with its host
 * ("auricvex · github.com"). The home rows carry no TOTP countdown;
 * the countdown lives on the detail screen's TOTP card.
 */
private fun subtitleFor(item: VaultItem): String =
    when (item) {
        is LoginItem -> {
            val host =
                item.url
                    .removePrefix("https://")
                    .removePrefix("http://")
                    .substringBefore("/")
            if (item.username.isBlank()) {
                host
            } else if ("@" in item.username) {
                item.username
            } else {
                "${item.username} · $host"
            }
        }
        is CardItem -> {
            val lastFour = item.cardNumber.takeLast(4)
            "•••• $lastFour · Exp ${item.expiry}"
        }
        is SecureNoteItem -> "Secure note"
    }
