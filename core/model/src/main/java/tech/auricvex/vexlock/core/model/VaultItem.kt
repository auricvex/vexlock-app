package tech.auricvex.vexlock.core.model

/**
 * A vault item (spec §3.3). Plaintext field values live only inside
 * encrypted item blobs; the fields here are the decrypted model.
 * `itemVersion` increments by 1 on every edit of the item and
 * `updatedAtMs` is the Unix epoch milliseconds of that edit. Both
 * are hooks for a future per-item format; v1 conflict resolution is
 * whole-blob only, so they are not used for sync decisions.
 * Tombstones (`isDeleted = true`) are never hard-deleted locally.
 */
sealed interface VaultItem {
    val itemId: String
    val itemVersion: Int
    val updatedAtMs: Long
    val isDeleted: Boolean
    val favourite: Boolean
    val type: ItemType
    val title: String
}

data class LoginItem(
    override val itemId: String,
    override val itemVersion: Int = 1,
    override val updatedAtMs: Long,
    override val isDeleted: Boolean = false,
    override val favourite: Boolean = false,
    override val title: String,
    val username: String = "",
    val password: String = "",
    val url: String = "",
    val notes: String = "",
    val totpSecret: String? = null,
    val passkey: PasskeyInfo? = null,
    /**
     * True when two-factor authentication is enabled for this login.
     * This is NOT the same as [totpSecret]: the vault can know 2FA is
     * on (Stitch 02 shows a "2FA" badge on GitHub, Proton Mail and
     * Cloudflare) without holding the TOTP secret that generates
     * codes. Only a login with a non-null [totpSecret] shows the
     * TOTP card on the detail screen; the fake vault's TOTP item is
     * Proton Mail, not GitHub.
     */
    val twoFactorEnabled: Boolean = false,
) : VaultItem {
    override val type: ItemType = ItemType.LOGIN
}

data class CardItem(
    override val itemId: String,
    override val itemVersion: Int = 1,
    override val updatedAtMs: Long,
    override val isDeleted: Boolean = false,
    override val favourite: Boolean = false,
    override val title: String,
    val cardholderName: String = "",
    val cardNumber: String = "",
    val expiry: String = "",
    val cvv: String = "",
    val notes: String = "",
) : VaultItem {
    override val type: ItemType = ItemType.CARD
}

data class SecureNoteItem(
    override val itemId: String,
    override val itemVersion: Int = 1,
    override val updatedAtMs: Long,
    override val isDeleted: Boolean = false,
    override val favourite: Boolean = false,
    override val title: String,
    val body: String = "",
) : VaultItem {
    override val type: ItemType = ItemType.SECURE_NOTE
}

/**
 * Returns a copy of this item with [VaultItem.itemVersion] incremented
 * by 1 and [VaultItem.updatedAtMs] set to [updatedAtMs]. Call on every
 * edit of an item (spec §3.3).
 */
fun VaultItem.withIncrementedVersion(updatedAtMs: Long): VaultItem =
    when (this) {
        is LoginItem -> copy(itemVersion = itemVersion + 1, updatedAtMs = updatedAtMs)
        is CardItem -> copy(itemVersion = itemVersion + 1, updatedAtMs = updatedAtMs)
        is SecureNoteItem -> copy(itemVersion = itemVersion + 1, updatedAtMs = updatedAtMs)
    }
