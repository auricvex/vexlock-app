package tech.auricvex.vexlock.feature.settings

/**
 * Route strings for the settings screens (spec §6.4). These are the
 * exact spec routes; do not invent new ones. [UNLOCK] and [PAIRING_QR]
 * are spec routes owned by other waves that settings screens navigate
 * to; they are listed here so the hub does not hardcode strings.
 */
object SettingsDestinations {
    const val SETTINGS: String = "settings"
    const val AUTOFILL: String = "settings/autofill"
    const val SECURITY_CHECKLIST: String = "settings/security-checklist"
    const val CHANGE_PASSWORD: String = "settings/change-password"
    const val ROTATE_RECOVERY_CODE: String = "settings/rotate-recovery-code"
    const val SHOW_RECOVERY_CODE: String = "settings/show-recovery-code"
    const val ENCRYPTED_QR: String = "settings/encrypted-qr"
    const val DEVICES: String = "settings/devices"
    const val ROTATE_VAULT_KEY: String = "settings/rotate-vault-key"
    const val ROTATE_VAULT_KEY_CODE_CHOICE: String = "settings/rotate-vault-key/code-choice"
    const val ROTATE_VAULT_KEY_DONE: String = "settings/rotate-vault-key/done"
    const val EXPORT_IMPORT: String = "settings/export-import"
    const val CSV_IMPORT: String = "import/csv"
    const val SYNC_CONFLICT: String = "sync/conflict"
    const val APPEARANCE: String = "settings/appearance"
    const val SYNC_CONFLICT_MERGE: String = "sync/conflict/merge"
    const val IMPORT_EXPORT_FILE: String = "import/export-file"
    const val RENAME_DEVICE: String = "settings/devices/rename"

    /** Argument name for the optional `?deviceId=` query on [RENAME_DEVICE]. */
    const val DEVICE_ID_ARG: String = "deviceId"

    /** Rename route for one device; the base route has no device id (spec §6.4). */
    fun renameDevice(deviceId: String): String = "$RENAME_DEVICE?deviceId=$deviceId"

    /** Screen 01, owned by the auth wave. */
    const val UNLOCK: String = "unlock"

    /** Screen 11, owned by the pairing wave. */
    const val PAIRING_QR: String = "pairing/qr"
}
