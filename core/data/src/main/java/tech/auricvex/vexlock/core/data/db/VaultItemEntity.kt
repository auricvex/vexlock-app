package tech.auricvex.vexlock.core.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * One vault item, ciphertext-only (spec §6.3 / §6.7). Only ids,
 * versions and timestamps are plaintext columns: [itemId],
 * [itemVersion], [updatedAtMs], [isDeleted]. Favourite, type, title,
 * username, password and every other item field live INSIDE
 * [ciphertext] — the base64 nonce‖ciphertext blob produced by
 * vexlock-core — and must never become a column. [RoomPlaintextTest]
 * proves no plaintext item field reaches the database file.
 */
@Entity(tableName = "vault_items")
data class VaultItemEntity(
    @PrimaryKey val itemId: String,
    val itemVersion: Int,
    val updatedAtMs: Long,
    val isDeleted: Boolean,
    val ciphertext: String,
)
