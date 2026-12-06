package tech.auricvex.vexlock.feature.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ChangePasswordViewModelTest {
    @Test
    fun initialState_fieldsBlankAndCannotSubmit() {
        val viewModel = ChangePasswordViewModel()
        val state = viewModel.uiState.value

        assertEquals("", state.currentPassword)
        assertEquals("", state.newPassword)
        assertEquals("", state.confirmPassword)
        assertFalse(state.canSubmit)
        assertFalse(state.passwordUpdated)
    }

    @Test
    fun matchingNewPasswords_canSubmit() {
        val viewModel = ChangePasswordViewModel()

        viewModel.onCurrentPasswordChange("old-password")
        viewModel.onNewPasswordChange("new-password-123")
        viewModel.onConfirmPasswordChange("new-password-123")

        assertTrue(viewModel.uiState.value.canSubmit)
    }

    @Test
    fun mismatchedNewPasswords_cannotSubmit() {
        val viewModel = ChangePasswordViewModel()

        viewModel.onCurrentPasswordChange("old-password")
        viewModel.onNewPasswordChange("new-password-123")
        viewModel.onConfirmPasswordChange("different-password")

        assertFalse(viewModel.uiState.value.canSubmit)
    }

    @Test
    fun onUpdatePassword_marksUpdated() {
        val viewModel = ChangePasswordViewModel()

        viewModel.onCurrentPasswordChange("old-password")
        viewModel.onNewPasswordChange("new-password-123")
        viewModel.onConfirmPasswordChange("new-password-123")
        viewModel.onUpdatePassword()

        assertTrue(viewModel.uiState.value.passwordUpdated)
    }
}
