package tech.auricvex.vexlock.core.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Typography from the VexLock Vault System design system.
// TODO - bundle the Plus Jakarta Sans and JetBrains Mono font files
// (res/ or assets/) and wire them in as FontFamily resources. Until
// then the system default sans / monospace families are used with
// the design system's exact sizes, weights, line heights and letter
// spacing. Do not download font files from an unverified source.
private val VexLockFontFamily: FontFamily = FontFamily.Default
private val VexLockMonoFontFamily: FontFamily = FontFamily.Monospace

val VexLockTypography: Typography =
    Typography(
        // display-md (mobile size from the design system: 32sp).
        displayMedium =
            TextStyle(
                fontFamily = VexLockFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 32.sp,
                lineHeight = 38.sp,
                letterSpacing = (-0.25).sp,
            ),
        // headline-lg.
        headlineLarge =
            TextStyle(
                fontFamily = VexLockFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                lineHeight = 32.sp,
                letterSpacing = (-0.25).sp,
            ),
        // headline-md.
        headlineMedium =
            TextStyle(
                fontFamily = VexLockFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                lineHeight = 28.sp,
                letterSpacing = (-0.2).sp,
            ),
        // title-lg.
        titleLarge =
            TextStyle(
                fontFamily = VexLockFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                lineHeight = 24.sp,
                letterSpacing = 0.sp,
            ),
        // title-md.
        titleMedium =
            TextStyle(
                fontFamily = VexLockFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                lineHeight = 22.sp,
                letterSpacing = 0.sp,
            ),
        // body-lg.
        bodyLarge =
            TextStyle(
                fontFamily = VexLockFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 15.sp,
                lineHeight = 22.sp,
                letterSpacing = 0.sp,
            ),
        // body-md.
        bodyMedium =
            TextStyle(
                fontFamily = VexLockFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                letterSpacing = 0.sp,
            ),
        // body-sm.
        bodySmall =
            TextStyle(
                fontFamily = VexLockFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                letterSpacing = 0.sp,
            ),
        // label-lg.
        labelLarge =
            TextStyle(
                fontFamily = VexLockFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                letterSpacing = 0.1.sp,
            ),
        // label-md.
        labelMedium =
            TextStyle(
                fontFamily = VexLockFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                letterSpacing = 0.4.sp,
            ),
        // label-sm.
        labelSmall =
            TextStyle(
                fontFamily = VexLockFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                lineHeight = 14.sp,
                letterSpacing = 0.5.sp,
            ),
    )

/**
 * Monospace styles for TOTP codes, passwords, key fingerprints and
 * recovery word indices. Material 3's Typography has no mono slot,
 * so these live outside it. See the font note at the top of this file about bundling
 * the JetBrains Mono font files.
 */
object VexLockMonoTypography {
    // mono-code: TOTP verification codes.
    val code: TextStyle =
        TextStyle(
            fontFamily = VexLockMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 32.sp,
            lineHeight = 38.sp,
            letterSpacing = 2.sp,
        )

    // mono-md: passwords, fingerprints, recovery indices.
    val medium: TextStyle =
        TextStyle(
            fontFamily = VexLockMonoFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            letterSpacing = 0.sp,
        )
}
