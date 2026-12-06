package tech.auricvex.vexlock.feature.vault.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import kotlinx.coroutines.delay
import tech.auricvex.vexlock.core.ui.components.BottomPillDestination
import tech.auricvex.vexlock.core.ui.components.BottomPillNav
import tech.auricvex.vexlock.core.ui.theme.LocalVexLockSpacing
import tech.auricvex.vexlock.feature.settings.SettingsDestinations
import tech.auricvex.vexlock.feature.vault.VaultDestinations
import tech.auricvex.vexlock.feature.vault.components.CopiedMessage

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so these are suppressed, not renamed.

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so these are suppressed, not renamed.

/**
 * Vault Home (screen 02). Screen 06 is the same screen with an empty
 * item list — same header, no FAB, centred empty content.
 * `onNavigate` takes a route string; the navigation wave wires it to
 * real routes. The floating pill nav (Vault / Settings) replaces the
 * old gear-only top-bar navigation; the FAB sits above it.
 */
@Suppress("ktlint:standard:function-naming")
@Composable
fun VaultHomeScreen(
    onNavigate: (String) -> Unit,
    viewModel: VaultHomeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val spacing = LocalVexLockSpacing.current

    LaunchedEffect(state.copiedMessage) {
        if (state.copiedMessage != null) {
            delay(2000)
            viewModel.onDismissCopied()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = { VaultHomeHeader(itemCount = state.items.size) },
        ) { padding ->
            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(horizontal = spacing.lg)
                        .padding(bottom = 72.dp),
            ) {
                if (state.isEmpty) {
                    EmptyVaultContent(
                        onNavigate = onNavigate,
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    VaultHomeContent(
                        state = state,
                        onNavigate = onNavigate,
                        viewModel = viewModel,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
        BottomPillNav(
            selected = BottomPillDestination.VAULT,
            onVaultClick = {},
            onSettingsClick = { onNavigate(SettingsDestinations.SETTINGS) },
            modifier =
                Modifier
                    .align(Alignment.BottomCenter)
                    .padding(start = spacing.lg, end = spacing.lg, bottom = spacing.lg),
        )
        if (!state.isEmpty) {
            AddItemFab(onClick = { onNavigate(VaultDestinations.ADD_LOGIN) })
        }
    }
}

/**
 * Non-empty home content: offline banner, setup card, search and
 * filters, the item lists, and bottom clearance for the FAB and
 * the pill nav.
 */
@Suppress("ktlint:standard:function-naming")
@Composable
internal fun VaultHomeContent(
    state: VaultHomeUiState,
    onNavigate: (String) -> Unit,
    viewModel: VaultHomeViewModel,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalVexLockSpacing.current
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        if (state.isOffline) {
            OfflineBanner()
        }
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
        Spacer(modifier = Modifier.height(88.dp))
    }
}

/** Round + button that opens Add Login (screen 07). */
@Suppress("ktlint:standard:function-naming")
@Composable
internal fun BoxScope.AddItemFab(onClick: () -> Unit) {
    val spacing = LocalVexLockSpacing.current
    FloatingActionButton(
        onClick = onClick,
        modifier =
            Modifier
                .align(Alignment.BottomEnd)
                .padding(end = spacing.lg, bottom = 96.dp),
    ) {
        Icon(
            imageVector = Icons.Filled.Add,
            contentDescription = "Add item",
        )
    }
}
