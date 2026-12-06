package tech.auricvex.vexlock.core.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

/**
 * VexLock theme, dark-first: the design system defaults to the deep
 * violet dark mode, so [darkTheme] defaults to true. Callers pass the
 * user's theme setting (System / Light / Dark, screen 32) once that
 * setting exists; until then every screen renders dark.
 *
 * Dynamic (wallpaper) colour is intentionally off: the brand violet
 * and cyan must never be replaced by a wallpaper palette.
 *
 * Composable functions use PascalCase by Compose convention; ktlint 1.5
 * function-naming flags them, so this one is suppressed, not renamed
 * (the .editorconfig ignore_when_annotated_with property does not work
 * in ktlint 1.5).
 */
@Suppress("ktlint:standard:function-naming")
@Composable
fun VexLockTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val semanticColors = if (darkTheme) DarkSemanticColors else LightSemanticColors
    CompositionLocalProvider(
        LocalVexLockSpacing provides VexLockSpacing(),
        LocalVexLockSemanticColors provides semanticColors,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = VexLockTypography,
            shapes = VexLockMaterialShapes,
            content = content,
        )
    }
}
