package tech.auricvex.vexlock.core.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// VexLock Vault System colours, copied verbatim from
// vexlock-design-system-2026-12-06.md. Do not invent or "improve"
// values here; the design-system YAML is the source of truth.

// Brand marks.
val VexViolet: Color = Color(0xFF6D28D9)
val KeyCyan: Color = Color(0xFF0EA5D0)

// Semantic status colours are not part of Material 3's ColorScheme,
// so they travel in their own CompositionLocal (see below).
@Immutable
data class VexLockSemanticColors(
    val success: Color,
    val onSuccess: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val warning: Color,
    val onWarning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
)

val LightSemanticColors: VexLockSemanticColors =
    VexLockSemanticColors(
        success = Color(0xFF006D3F),
        onSuccess = Color(0xFFFFFFFF),
        successContainer = Color(0xFF74FCAE),
        onSuccessContainer = Color(0xFF002110),
        warning = Color(0xFF825500),
        onWarning = Color(0xFFFFFFFF),
        warningContainer = Color(0xFFFFDDB3),
        onWarningContainer = Color(0xFF291800),
    )

val DarkSemanticColors: VexLockSemanticColors =
    VexLockSemanticColors(
        success = Color(0xFF55DF94),
        onSuccess = Color(0xFF00391E),
        successContainer = Color(0xFF00522E),
        onSuccessContainer = Color(0xFF74FCAE),
        warning = Color(0xFFFFB94F),
        onWarning = Color(0xFF452B00),
        warningContainer = Color(0xFF624000),
        onWarningContainer = Color(0xFFFFDDB3),
    )

val LocalVexLockSemanticColors: ProvidableCompositionLocal<VexLockSemanticColors> =
    staticCompositionLocalOf { DarkSemanticColors }

val LightColorScheme: ColorScheme =
    lightColorScheme(
        primary = Color(0xFF5300B7),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFF6D28D9),
        onPrimaryContainer = Color(0xFFDAC5FF),
        secondary = Color(0xFF006783),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFF59D1FE),
        onSecondaryContainer = Color(0xFF005870),
        tertiary = Color(0xFF6B3000),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFF8F4200),
        onTertiaryContainer = Color(0xFFFFC19E),
        error = Color(0xFFB12A2E),
        onError = Color(0xFFFFFFFF),
        errorContainer = Color(0xFFFFDAD7),
        onErrorContainer = Color(0xFF8F0D19),
        background = Color(0xFFFDF7FF),
        onBackground = Color(0xFF1E1733),
        surface = Color(0xFFFDF7FF),
        onSurface = Color(0xFF1E1733),
        surfaceVariant = Color(0xFFE9DFF4),
        onSurfaceVariant = Color(0xFF4A4455),
        surfaceDim = Color(0xFFE0D4FA),
        surfaceBright = Color(0xFFFDF7FF),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF8F1FF),
        surfaceContainer = Color(0xFFF3EAFF),
        surfaceContainerHigh = Color(0xFFEDE4FF),
        surfaceContainerHighest = Color(0xFFE8DDFF),
        outline = Color(0xFF7B7486),
        outlineVariant = Color(0xFFCCC3D7),
        inverseSurface = Color(0xFF332C49),
        inverseOnSurface = Color(0xFFF5EEFF),
        inversePrimary = Color(0xFFD3BBFF),
    )

val DarkColorScheme: ColorScheme =
    darkColorScheme(
        primary = Color(0xFFD3BBFF),
        onPrimary = Color(0xFF3F008D),
        primaryContainer = Color(0xFF6D28D9),
        onPrimaryContainer = Color(0xFFDAC5FF),
        secondary = Color(0xFF63D3FF),
        onSecondary = Color(0xFF003545),
        secondaryContainer = Color(0xFF01A2CD),
        onSecondaryContainer = Color(0xFF003343),
        tertiary = Color(0xFFFFB68B),
        onTertiary = Color(0xFF522300),
        tertiaryContainer = Color(0xFF8F4200),
        onTertiaryContainer = Color(0xFFFFC19E),
        error = Color(0xFFFFB3AE),
        onError = Color(0xFF68000C),
        errorContainer = Color(0xFF8F0D19),
        onErrorContainer = Color(0xFFFFDAD7),
        background = Color(0xFF160F2A),
        onBackground = Color(0xFFE8DDFF),
        surface = Color(0xFF160F2A),
        onSurface = Color(0xFFE8DDFF),
        surfaceVariant = Color(0xFF4A4455),
        onSurfaceVariant = Color(0xFFCCC3D7),
        surfaceDim = Color(0xFF160F2A),
        surfaceBright = Color(0xFF3C3553),
        surfaceContainerLowest = Color(0xFF100925),
        surfaceContainerLow = Color(0xFF1E1733),
        surfaceContainer = Color(0xFF221B37),
        surfaceContainerHigh = Color(0xFF2D2642),
        surfaceContainerHighest = Color(0xFF38304E),
        outline = Color(0xFF958DA1),
        outlineVariant = Color(0xFF4A4455),
        inverseSurface = Color(0xFFE8DDFF),
        inverseOnSurface = Color(0xFF332C49),
        inversePrimary = Color(0xFF7331DF),
    )
