package tech.auricvex.vexlock.core.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Corner radii from the VexLock Vault System design system:
 * cards 16dp, buttons/inputs 12dp (md 14dp), pills full,
 * bottom sheets 28dp top corners.
 */
object VexLockShapes {
    val card: RoundedCornerShape = RoundedCornerShape(16.dp)
    val button: RoundedCornerShape = RoundedCornerShape(12.dp)
    val input: RoundedCornerShape = RoundedCornerShape(12.dp)
    val buttonMedium: RoundedCornerShape = RoundedCornerShape(14.dp)
    val pill: RoundedCornerShape = RoundedCornerShape(50)
    val bottomSheet: RoundedCornerShape =
        RoundedCornerShape(
            topStart = 28.dp,
            topEnd = 28.dp,
        )
}

/** Material 3 shapes wired to the design-system radii. */
val VexLockMaterialShapes: Shapes =
    Shapes(
        extraSmall = RoundedCornerShape(12.dp),
        small = RoundedCornerShape(12.dp),
        medium = RoundedCornerShape(14.dp),
        large = RoundedCornerShape(16.dp),
        extraLarge =
            RoundedCornerShape(
                topStart = 28.dp,
                topEnd = 28.dp,
                bottomStart = 0.dp,
                bottomEnd = 0.dp,
            ),
    )
