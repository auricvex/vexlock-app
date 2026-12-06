package tech.auricvex.vexlock.core.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Guards the design-system tokens: if a hex value or scale entry
 * drifts from vexlock-design-system-2026-12-06.md, this fails.
 */
class ThemeTokensTest {
    @Test
    fun darkScheme_usesDesignSystemValues() {
        assertEquals(Color(0xFFD3BBFF), DarkColorScheme.primary)
        assertEquals(Color(0xFF3F008D), DarkColorScheme.onPrimary)
        assertEquals(Color(0xFF6D28D9), DarkColorScheme.primaryContainer)
        assertEquals(Color(0xFF63D3FF), DarkColorScheme.secondary)
        assertEquals(Color(0xFFFFB3AE), DarkColorScheme.error)
        assertEquals(Color(0xFF160F2A), DarkColorScheme.background)
        assertEquals(Color(0xFF160F2A), DarkColorScheme.surface)
        assertEquals(Color(0xFF1E1733), DarkColorScheme.surfaceContainerLow)
        assertEquals(Color(0xFF221B37), DarkColorScheme.surfaceContainer)
        assertEquals(Color(0xFF2D2642), DarkColorScheme.surfaceContainerHigh)
        assertEquals(Color(0xFF38304E), DarkColorScheme.surfaceContainerHighest)
    }

    @Test
    fun lightScheme_usesDesignSystemValues() {
        assertEquals(Color(0xFF5300B7), LightColorScheme.primary)
        assertEquals(Color(0xFF6D28D9), LightColorScheme.primaryContainer)
        assertEquals(Color(0xFFFDF7FF), LightColorScheme.background)
        assertEquals(Color(0xFFFDF7FF), LightColorScheme.surface)
        assertEquals(Color(0xFFF8F1FF), LightColorScheme.surfaceContainerLow)
        assertEquals(Color(0xFFF3EAFF), LightColorScheme.surfaceContainer)
        assertEquals(Color(0xFFEDE4FF), LightColorScheme.surfaceContainerHigh)
        assertEquals(Color(0xFFE8DDFF), LightColorScheme.surfaceContainerHighest)
    }

    @Test
    fun semanticColors_matchDesignSystem() {
        assertEquals(Color(0xFF55DF94), DarkSemanticColors.success)
        assertEquals(Color(0xFFFFB94F), DarkSemanticColors.warning)
        assertEquals(Color(0xFF006D3F), LightSemanticColors.success)
        assertEquals(Color(0xFF825500), LightSemanticColors.warning)
    }

    @Test
    fun typography_matchesDesignSystemScale() {
        assertEquals(32.sp, VexLockTypography.displayMedium.fontSize)
        assertEquals(FontWeight.ExtraBold, VexLockTypography.displayMedium.fontWeight)
        assertEquals(26.sp, VexLockTypography.headlineLarge.fontSize)
        assertEquals(FontWeight.Bold, VexLockTypography.headlineLarge.fontWeight)
        assertEquals(22.sp, VexLockTypography.headlineMedium.fontSize)
        assertEquals(18.sp, VexLockTypography.titleLarge.fontSize)
        assertEquals(16.sp, VexLockTypography.titleMedium.fontSize)
        assertEquals(FontWeight.SemiBold, VexLockTypography.titleMedium.fontWeight)
        assertEquals(15.sp, VexLockTypography.bodyLarge.fontSize)
        assertEquals(14.sp, VexLockTypography.bodyMedium.fontSize)
        assertEquals(13.sp, VexLockTypography.bodySmall.fontSize)
        assertEquals(FontWeight.Medium, VexLockTypography.bodySmall.fontWeight)
        assertEquals(14.sp, VexLockTypography.labelLarge.fontSize)
        assertEquals(12.sp, VexLockTypography.labelMedium.fontSize)
        assertEquals(11.sp, VexLockTypography.labelSmall.fontSize)
        assertEquals(32.sp, VexLockMonoTypography.code.fontSize)
        assertEquals(2.sp, VexLockMonoTypography.code.letterSpacing)
        assertEquals(14.sp, VexLockMonoTypography.medium.fontSize)
    }

    @Test
    fun spacing_matchesDesignSystemGrid() {
        val spacing = VexLockSpacing()
        assertEquals(4.dp, spacing.xs)
        assertEquals(8.dp, spacing.sm)
        assertEquals(12.dp, spacing.md)
        assertEquals(16.dp, spacing.lg)
        assertEquals(20.dp, spacing.xl)
        assertEquals(24.dp, spacing.xxl)
        assertEquals(32.dp, spacing.xxxl)
        assertEquals(40.dp, spacing.section)
    }

    @Test
    fun shapes_matchDesignSystemRadii() {
        assertEquals(RoundedCornerShape(16.dp), VexLockShapes.card)
        assertEquals(RoundedCornerShape(12.dp), VexLockShapes.button)
        assertEquals(RoundedCornerShape(12.dp), VexLockShapes.input)
        assertEquals(RoundedCornerShape(14.dp), VexLockShapes.buttonMedium)
        assertEquals(RoundedCornerShape(16.dp), VexLockMaterialShapes.large)
        assertEquals(RoundedCornerShape(14.dp), VexLockMaterialShapes.medium)
    }
}
