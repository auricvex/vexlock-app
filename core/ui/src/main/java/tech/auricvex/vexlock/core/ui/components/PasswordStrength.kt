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
