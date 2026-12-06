package tech.auricvex.vexlock.core.ui.components

/**
 * Password strength levels. The fill fraction follows the Stitch 24
 * design: "Strong" fills four fifths of the bar.
 */
enum class PasswordStrength(
    val fraction: Float,
    val label: String,
) {
    WEAK(0.25f, "Weak"),
    MEDIUM(0.5f, "Medium"),
    STRONG(0.8f, "Strong"),
}

/**
 * Demo strength estimate for a typed password (screens 07 / 38).
 * Length dominates: 16+ characters with two character classes, or
 * 12+ with three, is Strong; 8+ with two classes is Medium;
 * anything shorter or plainer is Weak. Deliberately lenient about
 * long demo passwords — a 20-character lowercase password with one
 * separator counts as Strong. Phase 4 replaces this with the core's
 * real estimator.
 */
fun passwordStrength(password: String): PasswordStrength {
    val classes =
        listOf(
            password.any { it.isLowerCase() },
            password.any { it.isUpperCase() },
            password.any { it.isDigit() },
            password.any { !it.isLetterOrDigit() },
        ).count { it }
    return when {
        password.length >= 16 && classes >= 2 -> PasswordStrength.STRONG
        password.length >= 12 && classes >= 3 -> PasswordStrength.STRONG
        password.length >= 8 && classes >= 2 -> PasswordStrength.MEDIUM
        else -> PasswordStrength.WEAK
    }
}
