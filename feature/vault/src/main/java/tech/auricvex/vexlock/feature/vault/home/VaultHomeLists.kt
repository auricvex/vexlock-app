package tech.auricvex.vexlock.feature.vault.home

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import tech.auricvex.vexlock.core.ui.theme.LocalVexLockSemanticColors
import tech.auricvex.vexlock.core.ui.theme.LocalVexLockSpacing
import tech.auricvex.vexlock.feature.vault.VaultDestinations
import tech.auricvex.vexlock.feature.vault.components.SectionHeader
import tech.auricvex.vexlock.feature.vault.components.VaultItemGroup

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so these are suppressed, not renamed.


/** Search field and the All/Logins/Cards/Notes/Passkeys filter chips. */
@Suppress("ktlint:standard:function-naming")
@Composable
internal fun SearchAndFilters(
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
        placeholder = { Text(text = "Search logins, cards, or notes") },
        leadingIcon = {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = null,
            )
        },
        singleLine = true,
        shape = CircleShape,
        colors =
            OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                focusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
            ),
    )
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        for (filter in VaultFilter.entries) {
            val selected = selectedFilter == filter
            FilterChip(
                selected = selected,
                onClick = { onFilterSelected(filter) },
                label = { Text(text = filter.label) },
                modifier = Modifier.height(40.dp),
                colors =
                    FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        labelColor = MaterialTheme.colorScheme.onSurface,
                    ),
                border =
                    FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selected,
                        borderColor = MaterialTheme.colorScheme.outlineVariant,
                        selectedBorderColor = Color.Transparent,
                        borderWidth = 1.dp,
                    ),
            )
        }
    }
}


/** Favourites section, all-items list, or the empty-search state. */
@Suppress("ktlint:standard:function-naming")
@Composable
internal fun HomeItemLists(
    state: VaultHomeUiState,
    onNavigate: (String) -> Unit,
    onCopyItem: () -> Unit,
) {
    val semanticColors = LocalVexLockSemanticColors.current
    if (state.query.isBlank() &&
        state.selectedFilter == VaultFilter.ALL &&
        state.favouriteItems.isNotEmpty()
    ) {
        SectionHeader(
            text = "FAVOURITES",
            icon = Icons.Filled.Star,
            iconTint = semanticColors.warning,
        )
        VaultItemGroup(
            items = state.favouriteItems,
            onItemClick = { item -> onNavigate(VaultDestinations.itemDetail(item.itemId)) },
            onCopy = onCopyItem,
        )
    }
    if (state.filteredItems.isEmpty()) {
        Text(
            text = "No items match. Try another word, or tap + to add one.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    } else {
        SectionHeader(text = "ALL ITEMS")
        VaultItemGroup(
            items = state.filteredItems,
            onItemClick = { item -> onNavigate(VaultDestinations.itemDetail(item.itemId)) },
            onCopy = onCopyItem,
        )
    }
}
