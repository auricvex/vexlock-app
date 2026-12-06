package tech.auricvex.vexlock.feature.auth

/**
 * Route strings for the auth screens, exactly as defined in spec
 * §6.4. The navigation wave wires these into the NavHost; auth
 * screens navigate by calling `onNavigate` with one of these strings
 * and never hard-code a route inline.
 */
object AuthDestinations {
    const val UNLOCK: String = "unlock"
    const val FIRST_LAUNCH: String = "first-launch"
    const val SETUP_RECOVERY_CODE: String = "setup/recovery-code"
    const val RESTORE_RECOVERY_CODE: String = "restore/recovery-code"
    const val PAIRING_QR: String = "pairing/qr"
    const val RESTORE_SET_PASSWORD: String = "restore/set-password"
    const val RESTORE_LOST_PHONE: String = "restore/lost-phone"
    const val REVOKED: String = "revoked"
    const val SETUP_MASTER_PASSWORD: String = "setup/master-password"
    const val PAIRING_APPROVE: String = "pairing/approve"
    const val BIOMETRIC_CHANGED: String = "auth/biometric-changed"
    const val RESTORE_SIGN_OUT_OLD_DEVICE: String = "restore/sign-out-old-device"

    /** Vault home (spec §6.4 routes 02/06), owned by the vault wave. */
    const val VAULT_HOME: String = "home"
}
