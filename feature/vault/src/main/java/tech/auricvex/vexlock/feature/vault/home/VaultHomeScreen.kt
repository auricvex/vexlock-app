package tech.auricvex.vexlock.feature.vault.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import tech.auricvex.vexlock.core.model.LoginItem
import tech.auricvex.vexlock.core.model.VaultItem
import tech.auricvex.vexlock.core.ui.components.VexLockScaffold
import tech.auricvex.vexlock.core.ui.components.VexPrimaryButton
import tech.auricvex.vexlock.core.ui.components.VexSecondaryButton
import tech.auricvex.vexlock.core.ui.theme.LocalVexLockSpacing
import tech.auricvex.vexlock.feature.settings.SettingsDestinations
import tech.auricvex.vexlock.feature.vault.VaultDestinations
import tech.auricvex.vexlock.feature.vault.components.CopiedMessage
import tech.auricvex.vexlock.feature.vault.components.SectionHeader
import tech.auricvex.vexlock.feature.vault.components.VaultItemRow

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so these are suppressed, not renamed.

/**
 * Vault Home (screen 02). Screen 06 is the same screen with an empty
 * item list. `onNavigate` takes a route string; the navigation wave
 * wires it to real routes. The fake TOTP countdown ticks once a second.
 */
@Suppress("ktlint:standard:function-naming")
@Composable
fun VaultHomeScreen(
    onNavigate: (String) -> Unit,
    viewModel: VaultHomeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val spacing = LocalVexLockSpacing.current

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            viewModel.onTotpTick()
        }
    }
    LaunchedEffect(state.copiedMessage) {
        if (state.copiedMessage != null) {
            delay(2000)
            viewModel.onDismissCopied()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        VexLockScaffold(
            title = "Vault",
            modifier = Modifier.fillMaxSize(),
            actions = {
                IconButton(onClick = { onNavigate(SettingsDestinations.SETTINGS) }) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = "Settings",
                    )
                }
            },
        ) {
            Text(
                text = "${state.items.size} items · Encrypted",
                style = MaterialTheme.typography.titleMedium,
            )
            SyncStatus(isOffline = state.isOffline)
            if (state.showSetupBanner) {
                SetupBanner(
                    onAutofillClick = { onNavigate(SettingsDestinations.AUTOFILL) },
                    onDismiss = viewModel::onDismissSetupBanner,
                )
            }
            SearchAndFilters(
                query = state.query,
                onQueryChange = viewModel::onQueryChange,
                selectedFilter = state.selectedFilter,
                onFilterSelected = viewModel::onFilterSelected,
            )
            HomeItemLists(
                state = state,
                onNavigate = onNavigate,
                onCopyItem = viewModel::onCopyItem,
            )
            val copiedMessage = state.copiedMessage
            if (copiedMessage != null) {
                CopiedMessage(text = copiedMessage)
            }
        }
        AddItemFab(onClick = { onNavigate(VaultDestinations.ADD_LOGIN) })
    }
}

/** Round + button that opens Add Login (screen 07). */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun BoxScope.AddItemFab(onClick: () -> Unit) {
    val spacing = LocalVexLockSpacing.current
    FloatingActionButton(
        onClick = onClick,
        modifier =
            Modifier
                .align(Alignment.BottomEnd)
                .padding(spacing.lg),
    ) {
        Icon(
            imageVector = Icons.Filled.Add,
            contentDescription = "Add item",
        )
    }
}

/** Offline banner, or a "Synced" row when back online. */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun SyncStatus(isOffline: Boolean) {
    val spacing = LocalVexLockSpacing.current
    if (isOffline) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors =
                CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                ),
        ) {
            Row(
                modifier = Modifier.padding(spacing.lg),
                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Filled.CloudOff,
                    contentDescription = null,
                )
                Text(
                    text = "Offline — changes will sync when you're back online",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    } else {
        Row(
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
            )
            Text(
                text = "Synced",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

/** Search field and the All/Logins/Cards/Notes/Passkeys filter chips. */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun SearchAndFilters(
    query: String,
    onQueryChange: (String) -> Unit,
    selectedFilter: VaultFilter,
    onFilterSelected: (VaultFilter) -> Unit,
) {
    val spacing = LocalVexLockSpacing.current
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text(text = "Search") },
        leadingIcon = {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = null,
            )
        },
        singleLine = true,
    )
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(spacing.sm),
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        for (filter in VaultFilter.entries) {
            FilterChip(
                selected = selectedFilter == filter,
                onClick = { onFilterSelected(filter) },
                label = { Text(text = filter.label) },
            )
        }
    }
}

/** Favourites section, all-items list, or the empty-search / empty-vault state. */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun HomeItemLists(
    state: VaultHomeUiState,
    onNavigate: (String) -> Unit,
    onCopyItem: () -> Unit,
) {
    if (state.isEmpty) {
        EmptyVaultContent(onNavigate = onNavigate)
        return
    }
    if (state.query.isBlank() &&
        state.selectedFilter == VaultFilter.ALL &&
        state.favouriteItems.isNotEmpty()
    ) {
        SectionHeader(text = "Favourites")
        for (item in state.favouriteItems) {
            ItemRow(
                item = item,
                state = state,
                onNavigate = onNavigate,
                onCopyItem = onCopyItem,
            )
        }
    }
    if (state.filteredItems.isEmpty()) {
        Text(
            text = "No items match. Try another word, or tap + to add one.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    } else {
        SectionHeader(text = "All items")
        for (item in state.filteredItems) {
            ItemRow(
                item = item,
                state = state,
                onNavigate = onNavigate,
                onCopyItem = onCopyItem,
            )
        }
    }
}

/** One vault row, with the fake TOTP countdown for 2FA logins. */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun ItemRow(
    item: VaultItem,
    state: VaultHomeUiState,
    onNavigate: (String) -> Unit,
    onCopyItem: () -> Unit,
) {
    VaultItemRow(
        item = item,
        onClick = { onNavigate(VaultDestinations.itemDetail(item.itemId)) },
        onCopy = onCopyItem,
        totpSecondsRemaining =
            if ((item as? LoginItem)?.totpSecret != null) {
                state.totpSecondsRemaining
            } else {
                null
            },
    )
}

/** "Finish setting up VexLock" card: the autofill setup prompt (Stitch 02). */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun SetupBanner(
    onAutofillClick: () -> Unit,
    onDismiss: () -> Unit,
) {
    val spacing = LocalVexLockSpacing.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
            ),
    ) {
        Column(
            modifier = Modifier.padding(spacing.lg),
            verticalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            Text(
                text = "Finish setting up VexLock",
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = "Enable autofill for apps and Chrome.",
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                text = "0 of 2",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            SetupBannerRow(
                text = "Make VexLock your autofill",
                onClick = onAutofillClick,
            )
            SetupBannerRow(
                text = "Turn it on in Chrome",
                onClick = onAutofillClick,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                TextButton(onClick = onDismiss) {
                    Text(text = "Not now · 24h")
                }
                TextButton(onClick = onDismiss) {
                    Text(text = "Don't ask again")
                }
            }
        }
    }
}

/** One autofill setup row inside the setup banner. */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun SetupBannerRow(
    text: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TextButton(onClick = onClick) {
            Text(text = text)
        }
        Icon(
            imageVector = Icons.Filled.ChevronRight,
            contentDescription = null,
        )
    }
}

/** Empty vault state (screen 06): the same `home` route with no items. */
@Suppress("ktlint:standard:function-naming")
@Composable
private fun EmptyVaultContent(onNavigate: (String) -> Unit) {
    val spacing = LocalVexLockSpacing.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        Icon(
            imageVector = Icons.Filled.Lock,
            contentDescription = null,
            modifier = Modifier.size(48.dp),
            tint = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = "Your vault is ready",
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            text = "Add your first login, card, or passkey. Everything stays encrypted on your device.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        VexPrimaryButton(
            text = "Add your first login",
            onClick = { onNavigate(VaultDestinations.ADD_LOGIN) },
            modifier = Modifier.fillMaxWidth(),
        )
        VexSecondaryButton(
            text = "Add a card",
            onClick = { onNavigate(VaultDestinations.ADD_CARD) },
            modifier = Modifier.fillMaxWidth(),
        )
        VexSecondaryButton(
            text = "Add a secure note",
            onClick = { onNavigate(VaultDestinations.ADD_NOTE) },
            modifier = Modifier.fillMaxWidth(),
        )
        TextButton(onClick = { onNavigate(VaultDestinations.SAVE_PASSKEY) }) {
            Text(text = "Save a passkey")
        }
    }
}
