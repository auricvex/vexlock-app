package tech.auricvex.vexlock.core.data.db

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Guards the ciphertext-only schema (spec §6.7): the entity must
 * have exactly the five plaintext-safe fields — id, version,
 * timestamp, deleted flag, ciphertext blob. Adding a column for a
 * title, username or password must fail this test first, so the
 * plaintext leak is a deliberate decision, never an accident.
 * [RoomPlaintextTest] proves the same property on the real file.
 */
class VaultItemEntityTest {
    @Test
    fun entity_hasOnlyCiphertextSafeFields() {
        // Compose adds a $stable field; it is not a column.
        val fields =
            VaultItemEntity::class.java.declaredFields
                .filter { !it.name.startsWith("$") }
                .map { it.name }
                .toSet()

        assertEquals(
            setOf("itemId", "itemVersion", "updatedAtMs", "isDeleted", "ciphertext"),
            fields,
        )
    }

    @Test
    fun entity_roundTripsThroughCopy() {
        val item =
            VaultItemEntity(
                itemId = "item-1",
                itemVersion = 2,
                updatedAtMs = 1_730_000_000_000L,
                isDeleted = false,
                ciphertext = "nonce||ciphertext",
            )

        assertEquals("item-1", item.itemId)
        assertEquals(2, item.itemVersion)
        assertTrue(item.copy(isDeleted = true).isDeleted)
    }
}
