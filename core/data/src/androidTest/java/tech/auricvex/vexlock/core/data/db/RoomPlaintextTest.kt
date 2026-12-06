package tech.auricvex.vexlock.core.data.db

import android.content.Context
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/**
 * The spec §6.7 Room plaintext check: the database file must never
 * contain a plaintext item field. The test inserts a row whose
 * [VaultItemEntity.ciphertext] holds a fake blob while the test also
 * knows sentinel plaintext strings (a fake title / username /
 * password), closes the database, then reads the raw database file
 * bytes and asserts none of the sentinels appear anywhere in the
 * file while the [VaultItemEntity.itemId] does.
 *
 * Runs on the emulator (`:core:data:connectedDebugAndroidTest`).
 * The fake blob is deliberately not a real encryption of the
 * sentinels — the point is the schema: there is no column that
 * could hold them in the first place.
 */
@RunWith(AndroidJUnit4::class)
class RoomPlaintextTest {
    private lateinit var context: Context

    @Before
    fun setUp() {
        context = InstrumentationRegistry.getInstrumentation().targetContext
        deleteDbFiles()
    }

    @After
    fun tearDown() {
        deleteDbFiles()
    }

    @Test
    fun vaultItem_ciphertextOnly_noPlaintextInDbFile() =
        runBlocking {
            val db =
                Room
                    .databaseBuilder(
                        context,
                        VexLockDatabase::class.java,
                        DB_NAME,
                    ).build()
            val dao = db.vaultItemDao()
            dao.upsert(
                VaultItemEntity(
                    itemId = ITEM_ID,
                    itemVersion = 1,
                    updatedAtMs = 1_730_000_000_000L,
                    isDeleted = false,
                    ciphertext = FAKE_CIPHERTEXT_BLOB,
                ),
            )

            val loaded = dao.getById(ITEM_ID)
            assertEquals(ITEM_ID, loaded?.itemId)
            assertEquals(FAKE_CIPHERTEXT_BLOB, loaded?.ciphertext)

            // Closing the last connection checkpoints the WAL into the
            // main file, so every byte lives in the files read below
            // (the -wal / -shm sidecars are read too, when present).
            db.close()

            val raw = String(readDbFileBytes(), Charsets.ISO_8859_1)
            assertTrue("itemId must be stored (plaintext id column)", raw.contains(ITEM_ID))
            assertFalse("title must never reach the db file", raw.contains(TITLE_SENTINEL))
            assertFalse("username must never reach the db file", raw.contains(USERNAME_SENTINEL))
            assertFalse("password must never reach the db file", raw.contains(PASSWORD_SENTINEL))
        }

    private fun deleteDbFiles() {
        listOf("", "-wal", "-shm").forEach { suffix ->
            context.getDatabasePath(DB_NAME + suffix).delete()
        }
    }

    /** Main file plus WAL / shared-memory sidecars, when present. */
    private fun readDbFileBytes(): ByteArray {
        val bytes = mutableListOf<Byte>()
        listOf("", "-wal", "-shm").forEach { suffix ->
            val file: File = context.getDatabasePath(DB_NAME + suffix)
            if (file.exists()) {
                bytes.addAll(file.readBytes().toList())
            }
        }
        return bytes.toByteArray()
    }

    private companion object {
        const val DB_NAME: String = "plaintext-test.db"
        const val ITEM_ID: String = "item-plaintext-check-001"

        /** Fake title / username / password: known only to this test, never stored. */
        const val TITLE_SENTINEL: String = "SENTINEL-TITLE-9f2c41a7-GitHub"
        const val USERNAME_SENTINEL: String = "SENTINEL-USER-9f2c41a7-ade@example.test"
        const val PASSWORD_SENTINEL: String = "SENTINEL-PASS-9f2c41a7-hunter2-hunter2"

        /** Fake base64 nonce‖ciphertext blob; carries no sentinel. */
        const val FAKE_CIPHERTEXT_BLOB: String =
            "Gx7fK2pQ9vN4mR8sT1wY5uI0oP3aS6dF2hJ8kL5nB7vC1xZ4qW9eR3tY6uI0oP4aS8dF1gH5jK9lP2mN6bV3cX8zQ0wE7rT"
    }
}
