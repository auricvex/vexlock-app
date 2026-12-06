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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import tech.auricvex.vexlock.core.ui.theme.LocalVexLockSpacing

/**
 * Which navigation icon the shared scaffold renders in the top app
 * bar. [BACK] is the plain back arrow (the default everywhere);
 * [CLOSE] is a close (×) in a filled circular container, tinted
 * primary — the Stitch add / edit / prompt screens (07, 25, 26, 27,
 * 30, 36, 38, 39, 40) close instead of going back.
 */
enum class VexTopBarNavigation {
    BACK,
    CLOSE,
}

/**
 * Shared screen scaffold for feature screens: a top app bar with an
 * optional back action, a 16dp horizontal page gutter, 12dp vertical
 * gaps between stacked children, and vertically scrolling content.
 * Screens that need a snackbar host or FAB wrap this in their own
 * Scaffold instead of growing this helper.
 */
@OptIn(ExperimentalMaterial3Api::class)
// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so this one is suppressed, not renamed.
@Suppress("ktlint:standard:function-naming")
@Composable
fun VexLockScaffold(
    title: String,
    modifier: Modifier = Modifier,
    onNavigateUp: (() -> Unit)? = null,
    navigation: VexTopBarNavigation = VexTopBarNavigation.BACK,
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) {
    val spacing = LocalVexLockSpacing.current
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(title, style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    if (onNavigateUp != null) {
                        when (navigation) {
                            VexTopBarNavigation.BACK -> {
                                IconButton(onClick = onNavigateUp) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Back",
                                    )
                                }
                            }
                            VexTopBarNavigation.CLOSE -> {
                                VexIconButton(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Close",
                                    onClick = onNavigateUp,
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                },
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
