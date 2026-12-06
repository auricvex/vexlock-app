package tech.auricvex.vexlock.feature.vault.detail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import kotlinx.coroutines.delay
import tech.auricvex.vexlock.core.model.CardItem
import tech.auricvex.vexlock.core.model.LoginItem
import tech.auricvex.vexlock.core.model.SecureNoteItem
import tech.auricvex.vexlock.core.model.VaultItem
import tech.auricvex.vexlock.core.ui.components.BottomPillDestination
import tech.auricvex.vexlock.core.ui.components.BottomPillNav
import tech.auricvex.vexlock.core.ui.components.VexDestructiveButton
import tech.auricvex.vexlock.core.ui.components.VexIconButton
import tech.auricvex.vexlock.core.ui.components.VexPrimaryButton
import tech.auricvex.vexlock.core.ui.theme.LocalVexLockSpacing
import tech.auricvex.vexlock.core.ui.theme.VexLockShapes
import tech.auricvex.vexlock.feature.settings.SettingsDestinations
import tech.auricvex.vexlock.feature.vault.VaultDestinations
import tech.auricvex.vexlock.feature.vault.components.CopiedMessage
import tech.auricvex.vexlock.feature.vault.components.ItemBadges

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so these are suppressed, not renamed.

/**
 * Item Detail + 2FA (screen 03). Content branches on the item type;
 * the TOTP card only appears for a login with a TOTP secret — the
 * fake vault's TOTP item is Proton Mail, not GitHub. The top bar is
 * back / star / edit in filled circular containers (no title: the
 * hero below carries the one heading). The pill nav replaces any
 * gear navigation.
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
    val spacing = LocalVexLockSpacing.current

    ItemDetailEffects(
        state = state,
        viewModel = viewModel,
        onNavigateUp = onNavigateUp,
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                DetailTopBar(
                    item = item,
                    onNavigateUp = onNavigateUp,
                    onToggleFavourite = viewModel::onToggleFavourite,
                    onEdit = {
                        item?.let { onNavigate(editRouteFor(it)) }
                    },
                )
            },
        ) { padding ->
            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(horizontal = spacing.lg)
                        .padding(bottom = 72.dp),
            ) {
                if (item == null) {
                    Text(
                        text = "This item could not be found.",
                        style = MaterialTheme.typography.bodyLarge,
                    )
                } else {
                    ItemDetailBody(
                        item = item,
                        state = state,
                        viewModel = viewModel,
                        onNavigate = onNavigate,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
        BottomPillNav(
            selected = BottomPillDestination.VAULT,
            onVaultClick = { onNavigate(VaultDestinations.HOME) },
            onSettingsClick = { onNavigate(SettingsDestinations.SETTINGS) },
            modifier =
                Modifier
                    .align(Alignment.BottomCenter)
                    .padding(start = spacing.lg, end = spacing.lg, bottom = spacing.lg),
        )
    }
}

/** Scrollable detail body: hero, type content, actions. */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun ItemDetailBody(
    item: VaultItem,
    state: ItemDetailUiState,
    viewModel: ItemDetailViewModel,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalVexLockSpacing.current
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        ItemHero(item = item)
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
        Spacer(modifier = Modifier.height(16.dp))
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

/** Added/changed line, Edit button, full-width Delete, copied confirmation. */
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
        modifier = Modifier.fillMaxWidth(),
        textAlign = TextAlign.Center,
    )
    VexPrimaryButton(
        text = editLabelFor(item),
        onClick = onEdit,
        modifier = Modifier.fillMaxWidth(),
    )
    VexDestructiveButton(
        text = "Delete this item",
        onClick = onDelete,
        modifier = Modifier.fillMaxWidth(),
    )
    val copiedMessage = state.copiedMessage
    if (copiedMessage != null) {
        CopiedMessage(text = copiedMessage)
    }
}

/**
 * Top bar (Stitch 03): back on the left, star + edit on the right,
 * each in a filled circular container. No title here — the hero
 * below carries the item's one heading.
 */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun DetailTopBar(
    item: VaultItem?,
    onNavigateUp: () -> Unit,
    onToggleFavourite: () -> Unit,
    onEdit: () -> Unit,
) {
    val spacing = LocalVexLockSpacing.current
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = spacing.lg)
                .padding(top = spacing.xl, bottom = spacing.md),
        horizontalArrangement = Arrangement.spacedBy(spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        VexIconButton(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Back",
            onClick = onNavigateUp,
        )
        Spacer(modifier = Modifier.weight(1f))
        if (item != null) {
            VexIconButton(
                imageVector =
                    if (item.favourite) {
                        Icons.Filled.Star
                    } else {
                        Icons.Filled.StarBorder
                    },
                contentDescription =
                    if (item.favourite) {
                        "Remove from favourites"
                    } else {
                        "Add to favourites"
                    },
                onClick = onToggleFavourite,
                tint =
                    if (item.favourite) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
            )
            VexIconButton(
                imageVector = Icons.Filled.Edit,
                contentDescription = "Edit",
                onClick = onEdit,
            )
        }
    }
}

/**
 * Avatar hero (Stitch 03): centred 64dp tile with the first letter,
 * the item title, and the username + Passkey / 2FA badges in one
 * row. This is the screen's one heading — there is no second
 * title in the top bar.
 */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun ItemHero(item: VaultItem) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Surface(
            modifier = Modifier.size(64.dp),
            shape = VexLockShapes.card,
            color = MaterialTheme.colorScheme.surfaceContainerHighest,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = item.title.take(1),
                    style = MaterialTheme.typography.headlineMedium,
                )
            }
        }
        Text(
            text = item.title,
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
        )
        val login = item as? LoginItem
        if (login != null) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (login.username.isNotBlank()) {
                    Text(
                        text = login.username,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                ItemBadges(item)
            }
        }
    }
}
