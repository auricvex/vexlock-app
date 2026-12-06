package tech.auricvex.vexlock.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FakeVaultDataTest {
    @Test
    fun demoVault_hasSevenItemsAcrossAllTypes() {
        assertEquals(7, FakeVaultData.fakeVaultItems.size)
        assertEquals(5, FakeVaultData.fakeLogins.size)
        assertEquals(1, FakeVaultData.fakeCards.size)
        assertEquals(1, FakeVaultData.fakeNotes.size)
        assertTrue(FakeVaultData.fakeVaultItems.any { it.type == ItemType.LOGIN })
        assertTrue(FakeVaultData.fakeVaultItems.any { it.type == ItemType.CARD })
        assertTrue(FakeVaultData.fakeVaultItems.any { it.type == ItemType.SECURE_NOTE })
    }

    @Test
    fun demoVault_itemIdsAreUnique() {
        val ids = FakeVaultData.fakeVaultItems.map { it.itemId }
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test
    fun demoRecoveryWords_hasTwentyFourWords() {
        assertEquals(24, FakeVaultData.demoRecoveryWords.words.size)
        assertEquals("cedar", FakeVaultData.demoRecoveryWords.words.first())
        assertEquals("across", FakeVaultData.demoRecoveryWords.words.last())
    }

    @Test
    fun fakeDevices_hasExactlyOneCurrentDevice() {
        assertEquals(2, FakeVaultData.fakeDevices.size)
        assertEquals(1, FakeVaultData.fakeDevices.count { it.isCurrentDevice })
        assertEquals("Pixel 9 Pro", FakeVaultData.fakeDevices.first { it.isCurrentDevice }.name)
    }
}
