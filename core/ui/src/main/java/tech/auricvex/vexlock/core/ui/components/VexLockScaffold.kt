package tech.auricvex.vexlock.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import tech.auricvex.vexlock.core.ui.theme.LocalVexLockSpacing

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so these are suppressed, not renamed.

/**
 * Shared screen scaffold for feature screens: a top app bar with an
 * optional back action, a 16dp horizontal page gutter, 12dp vertical
 * gaps between stacked children, and vertically scrolling content.
 * Screens that need a snackbar host or FAB wrap this in their own
 * Scaffold instead of growing this helper.
 */
@Suppress("ktlint:standard:function-naming")
@Composable
fun VexLockScaffold(
    title: String,
    modifier: Modifier = Modifier,
    onNavigateUp: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) {
    VexLockScaffoldLayout(
        title = title,
        modifier = modifier,
        navigationIcon = {
            if (onNavigateUp != null) {
                // The Stitch designs put the back arrow in a filled
                // circular container (screen 21); a bare IconButton
                // floats on the page background with no container.
                VexIconButton(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    onClick = onNavigateUp,
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        },
        actions = actions,
        content = content,
    )
}

/**
 * The close variant of [VexLockScaffold]: a close (×) in a filled
 * circular container, tinted primary, instead of the back arrow —
 * the Stitch add / edit / prompt screens (07, 25, 26, 27, 36, 38,
 * 39, 40) close instead of going back. A separate function (rather
 * than a flag on [VexLockScaffold]) keeps both parameter lists short.
 */
@Suppress("ktlint:standard:function-naming")
@Composable
fun VexLockCloseScaffold(
    title: String,
    modifier: Modifier = Modifier,
    onClose: () -> Unit,
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) {
    VexLockScaffoldLayout(
        title = title,
        modifier = modifier,
        navigationIcon = {
            VexIconButton(
                imageVector = Icons.Filled.Close,
                contentDescription = "Close",
                onClick = onClose,
                tint = MaterialTheme.colorScheme.primary,
            )
        },
        actions = actions,
        content = content,
    )
}

/** Shared layout for [VexLockScaffold] and [VexLockCloseScaffold]. */
@OptIn(ExperimentalMaterial3Api::class)
@Suppress("ktlint:standard:function-naming")
@Composable
private fun VexLockScaffoldLayout(
    title: String,
    modifier: Modifier = Modifier,
    navigationIcon: @Composable () -> Unit,
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) {
    val spacing = LocalVexLockSpacing.current
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(title, style = MaterialTheme.typography.titleLarge) },
                navigationIcon = navigationIcon,
                actions = actions,
            )
        },
    ) { padding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = spacing.lg)
                    .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(spacing.md),
            content = content,
        )
    }
}
