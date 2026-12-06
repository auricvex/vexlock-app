package tech.auricvex.vexlock.core.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Spacing from the VexLock Vault System design system (4px/8px grid).
 * `xxl` is the YAML `2xl` token and `xxxl` is the YAML `3xl` token;
 * Kotlin identifiers cannot start with a digit.
 */
@Immutable
data class VexLockSpacing(
    val xs: Dp = 4.dp,
    val sm: Dp = 8.dp,
    val md: Dp = 12.dp,
    val lg: Dp = 16.dp,
    val xl: Dp = 20.dp,
    val xxl: Dp = 24.dp,
    val xxxl: Dp = 32.dp,
    val section: Dp = 40.dp,
)

val LocalVexLockSpacing: ProvidableCompositionLocal<VexLockSpacing> =
    staticCompositionLocalOf { VexLockSpacing() }
