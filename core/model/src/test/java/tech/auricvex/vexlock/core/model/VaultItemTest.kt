package tech.auricvex.vexlock.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VaultItemTest {
    @Test
    fun loginItem_defaultsAreVersionOneNotDeletedNotFavourite() {
        val item = LoginItem(itemId = "id-1", updatedAtMs = 100L, title = "GitHub")
        assertEquals(1, item.itemVersion)
        assertFalse(item.isDeleted)
        assertFalse(item.favourite)
        assertEquals(ItemType.LOGIN, item.type)
        assertEquals("", item.username)
        assertNull(item.totpSecret)
        assertNull(item.passkey)
        assertFalse(item.twoFactorEnabled)
    }

    @Test
    fun cardItem_defaultsAndType() {
        val item = CardItem(itemId = "id-2", updatedAtMs = 100L, title = "Sapphire Visa")
        assertEquals(ItemType.CARD, item.type)
        assertEquals("", item.cardNumber)
        assertEquals("", item.cvv)
    }

    @Test
    fun secureNoteItem_defaultsAndType() {
        val item = SecureNoteItem(itemId = "id-3", updatedAtMs = 100L, title = "Note", body = "body")
        assertEquals(ItemType.SECURE_NOTE, item.type)
        assertEquals("body", item.body)
    }

    @Test
    fun withIncrementedVersion_bumpsVersionAndTimestampForEachType() {
        val login = LoginItem(itemId = "id-1", itemVersion = 3, updatedAtMs = 100L, title = "GitHub")
        val bumpedLogin = login.withIncrementedVersion(updatedAtMs = 200L)
        assertEquals(4, bumpedLogin.itemVersion)
        assertEquals(200L, bumpedLogin.updatedAtMs)
        assertEquals("id-1", bumpedLogin.itemId)
        assertTrue(bumpedLogin is LoginItem)

        val card = CardItem(itemId = "id-2", updatedAtMs = 100L, title = "Card")
        val bumpedCard = card.withIncrementedVersion(updatedAtMs = 300L)
        assertEquals(2, bumpedCard.itemVersion)
        assertEquals(300L, bumpedCard.updatedAtMs)

        val note = SecureNoteItem(itemId = "id-3", updatedAtMs = 100L, title = "Note")
        assertEquals(2, note.withIncrementedVersion(updatedAtMs = 400L).itemVersion)
    }

    @Test
    fun tombstonedItem_keepsIdentity() {
        val item = LoginItem(itemId = "id-1", updatedAtMs = 100L, title = "GitHub", isDeleted = true)
        assertTrue(item.isDeleted)
        assertEquals("id-1", item.itemId)
    }

    @Test
    fun itemType_serialNamesMatchSpec() {
        assertEquals("login", ItemType.LOGIN.serialName)
        assertEquals("card", ItemType.CARD.serialName)
        assertEquals("secure_note", ItemType.SECURE_NOTE.serialName)
    }
}
