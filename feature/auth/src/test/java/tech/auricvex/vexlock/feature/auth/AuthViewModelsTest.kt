package tech.auricvex.vexlock.feature.auth

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import tech.auricvex.vexlock.core.ui.components.PasswordStrength

/**
 * Fake initial state for every Wave 3 auth ViewModel, plus the
 * fake transitions the screens depend on. No Android framework is
 * needed: the ViewModels are plain StateFlow holders.
 */
class AuthViewModelsTest {
    @Test
    fun authDestinations_matchSpecSection64() {
        assertEquals("unlock", AuthDestinations.UNLOCK)
        assertEquals("first-launch", AuthDestinations.FIRST_LAUNCH)
        assertEquals("setup/recovery-code", AuthDestinations.SETUP_RECOVERY_CODE)
        assertEquals("restore/recovery-code", AuthDestinations.RESTORE_RECOVERY_CODE)
        assertEquals("pairing/qr", AuthDestinations.PAIRING_QR)
        assertEquals("restore/set-password", AuthDestinations.RESTORE_SET_PASSWORD)
        assertEquals("restore/lost-phone", AuthDestinations.RESTORE_LOST_PHONE)
        assertEquals("revoked", AuthDestinations.REVOKED)
        assertEquals("setup/master-password", AuthDestinations.SETUP_MASTER_PASSWORD)
        assertEquals("pairing/approve", AuthDestinations.PAIRING_APPROVE)
        assertEquals("auth/biometric-changed", AuthDestinations.BIOMETRIC_CHANGED)
        assertEquals("restore/sign-out-old-device", AuthDestinations.RESTORE_SIGN_OUT_OLD_DEVICE)
    }

    @Test
    fun unlock_initialState_isLockedWithBiometric() {
        val state = UnlockViewModel().uiState.value
        assertEquals("", state.password)
        assertFalse(state.passwordVisible)
        assertFalse(state.wrongPassword)
        assertFalse(state.unlocked)
        assertTrue(state.useBiometric)
    }

    @Test
    fun unlock_wrongPassword_showsErrorAndDemoPasswordUnlocks() {
        val viewModel = UnlockViewModel()
        viewModel.onPasswordChange("not-the-demo-password")
        viewModel.onUnlockAttempt()
        assertTrue(viewModel.uiState.value.wrongPassword)
        assertFalse(viewModel.uiState.value.unlocked)

        viewModel.onPasswordChange(AuthDemoData.DEMO_UNLOCK_PASSWORD)
        assertFalse(viewModel.uiState.value.wrongPassword)
        viewModel.onUnlockAttempt()
        assertTrue(viewModel.uiState.value.unlocked)
    }

    @Test
    fun unlock_biometricUnlock_succeeds() {
        val viewModel = UnlockViewModel()
        viewModel.onBiometricUnlock()
        assertTrue(viewModel.uiState.value.unlocked)
    }

    @Test
    fun unlock_useBiometric_togglesBetweenFingerprintAndPassword() {
        val viewModel = UnlockViewModel()
        assertTrue(viewModel.uiState.value.useBiometric)
        viewModel.onUseMasterPassword()
        assertFalse(viewModel.uiState.value.useBiometric)
        viewModel.onUseBiometric()
        assertTrue(viewModel.uiState.value.useBiometric)
    }

    @Test
    fun firstLaunch_initialState_hidesRestoreMethods() {
        assertFalse(FirstLaunchViewModel().uiState.value.showRestoreMethods)
        val viewModel = FirstLaunchViewModel()
        viewModel.onRestoreClicked()
        assertTrue(viewModel.uiState.value.showRestoreMethods)
    }

    @Test
    fun setupRecoveryCode_initialState_hasDemoWordsUnconfirmed() {
        val state = SetupRecoveryCodeViewModel().uiState.value
        assertEquals(24, state.words.words.size)
        assertEquals("cedar", state.words.words.first())
        assertEquals("across", state.words.words.last())
        assertFalse(state.confirmedWrittenDown)
    }

    @Test
    fun enterRecoveryCode_initialState_isEmptyAndIncomplete() {
        val viewModel = EnterRecoveryCodeViewModel()
        val state = viewModel.uiState.value
        assertEquals(24, state.words.size)
        assertTrue(state.words.all { it.isEmpty() })
        assertFalse(state.allWordsFilled)
        assertFalse(state.showIncompleteError)
        assertFalse(viewModel.onRestoreClicked())
        assertTrue(viewModel.uiState.value.showIncompleteError)
    }

    @Test
    fun enterRecoveryCode_allWordsFilled_allowsRestore() {
        val viewModel = EnterRecoveryCodeViewModel()
        AuthDemoData.demoRecoveryWords.words.forEachIndexed { index, word ->
            viewModel.onWordChange(index, word)
        }
        assertTrue(viewModel.uiState.value.allWordsFilled)
        assertTrue(viewModel.onRestoreClicked())
        assertFalse(viewModel.uiState.value.showIncompleteError)
    }

    @Test
    fun qrPairing_initialState_showsDemoCodeAndWaits() {
        val state = QrPairingViewModel().uiState.value
        assertEquals("PAIR-7492-VEX", state.pairingCode)
        assertTrue(state.waitingForApproval)
    }

    @Test
    fun setNewPassword_initialState_requiresTwelveCharsAndMatch() {
        val viewModel = SetNewPasswordViewModel()
        val initial = viewModel.uiState.value
        assertFalse(initial.canSave)
        assertFalse(initial.saved)

        viewModel.onPasswordChange("short")
        viewModel.onConfirmPasswordChange("short")
        assertFalse(viewModel.uiState.value.canSave)

        viewModel.onPasswordChange("correct horse battery staple")
        viewModel.onConfirmPasswordChange("correct horse battery staple")
        assertTrue(viewModel.uiState.value.canSave)
        assertEquals("Strong", viewModel.uiState.value.strengthLabel)

        viewModel.onSaveClicked()
        assertTrue(viewModel.uiState.value.saved)
    }

    @Test
    fun setNewPassword_strength_followsSharedIndicatorLevels() {
        val viewModel = SetNewPasswordViewModel()
        assertNull(viewModel.uiState.value.strength)
        viewModel.onPasswordChange("short")
        assertEquals(PasswordStrength.WEAK, viewModel.uiState.value.strength)
        viewModel.onPasswordChange("correct horse battery staple")
        assertEquals(PasswordStrength.STRONG, viewModel.uiState.value.strength)
    }

    @Test
    fun oldPhoneLost_initialState_hasNoSelection() {
        val viewModel = OldPhoneLostViewModel()
        assertNull(viewModel.uiState.value.selectedOption)
        viewModel.onOptionSelected(LostPhoneOption.RECOVERY_WORDS)
        assertEquals(LostPhoneOption.RECOVERY_WORDS, viewModel.uiState.value.selectedOption)
    }

    @Test
    fun createMasterPassword_initialState_isStepOneOfTwo() {
        val viewModel = CreateMasterPasswordViewModel()
        assertFalse(viewModel.uiState.value.canContinue)
        assertFalse(viewModel.uiState.value.continued)
        viewModel.onPasswordChange("four random words here")
        viewModel.onConfirmPasswordChange("four random words here")
        assertTrue(viewModel.uiState.value.canContinue)
        viewModel.onContinueClicked()
        assertTrue(viewModel.uiState.value.continued)
    }

    @Test
    fun createMasterPassword_strength_followsSharedIndicatorLevels() {
        val viewModel = CreateMasterPasswordViewModel()
        assertNull(viewModel.uiState.value.strength)
        viewModel.onPasswordChange("short")
        assertEquals(PasswordStrength.WEAK, viewModel.uiState.value.strength)
        viewModel.onPasswordChange("twelve chars!!")
        assertEquals(PasswordStrength.MEDIUM, viewModel.uiState.value.strength)
        viewModel.onPasswordChange("correct horse battery staple")
        assertEquals(PasswordStrength.STRONG, viewModel.uiState.value.strength)
    }

    @Test
    fun pairingApproval_initialState_selectsFirstPendingRequest() {
        val viewModel = PairingApprovalViewModel()
        val state = viewModel.uiState.value
        assertEquals(2, state.pendingRequests.size)
        assertEquals("PAIR-7492-VEX", state.selectedPairingCode)
        assertEquals("Samsung Galaxy S24", state.selectedRequest.deviceName)
        assertEquals("8f3a 9c12 4b7e d051 e2a4 71c8", AuthDemoData.DEMO_DEVICE_FINGERPRINT)
        assertFalse(state.approved)
        assertFalse(state.rejected)
        assertFalse(state.notificationEntryPending)
    }

    @Test
    fun pairingApproval_approveRejectAndNotificationEntry() {
        val viewModel = PairingApprovalViewModel()
        viewModel.onSelectRequest("PAIR-3108-VEX")
        assertEquals("iPad Air · M2", viewModel.uiState.value.selectedRequest.deviceName)
        viewModel.onApproveClicked()
        assertTrue(viewModel.uiState.value.approved)
        viewModel.onRejectClicked()
        assertTrue(viewModel.uiState.value.rejected)
        assertFalse(viewModel.uiState.value.approved)

        viewModel.onNotificationTapped()
        assertTrue(viewModel.uiState.value.notificationEntryPending)
        viewModel.onNotificationEntryHandled()
        assertFalse(viewModel.uiState.value.notificationEntryPending)
    }

    @Test
    fun biometricChanged_initialState_isLocked() {
        val viewModel = BiometricChangedViewModel()
        val initial = viewModel.uiState.value
        assertEquals("", initial.password)
        assertFalse(initial.unlocked)
        assertFalse(initial.fingerprintReEnrolled)

        viewModel.onContinueClicked()
        assertFalse(viewModel.uiState.value.unlocked)

        viewModel.onPasswordChange("demo-unlock-password")
        viewModel.onContinueClicked()
        assertTrue(viewModel.uiState.value.unlocked)
        viewModel.onReEnrolFingerprint()
        assertTrue(viewModel.uiState.value.fingerprintReEnrolled)
    }

    @Test
    fun signOutOldDevice_initialState_showsOldPhone() {
        val viewModel = SignOutOldDeviceViewModel()
        val state = viewModel.uiState.value
        assertEquals("Pixel 9 Pro", state.oldDeviceName)
        assertEquals("Last active 3 days ago", state.oldDeviceLastActive)
        assertFalse(state.signedOut)
        assertFalse(state.keptSignedIn)

        viewModel.onSignOutOldDevice()
        assertTrue(viewModel.uiState.value.signedOut)
    }
}
