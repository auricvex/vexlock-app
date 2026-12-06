package tech.auricvex.vexlock.core.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test

class PasswordStrengthTest {
    @Test
    fun strong_generatedStylePassword() {
        assertEquals(PasswordStrength.STRONG, passwordStrength("Xk9!mQ2\$vL8#pR4w"))
    }

    @Test
    fun strong_longPasswordWithOneSeparator() {
        assertEquals(PasswordStrength.STRONG, passwordStrength("fake-password-github"))
    }

    @Test
    fun medium_shortMixedPassword() {
        assertEquals(PasswordStrength.MEDIUM, passwordStrength("Password1"))
    }

    @Test
    fun weak_shortPlainPassword() {
        assertEquals(PasswordStrength.WEAK, passwordStrength("password"))
        assertEquals(PasswordStrength.WEAK, passwordStrength(""))
        assertEquals(PasswordStrength.WEAK, passwordStrength("abc123"))
    }
}
