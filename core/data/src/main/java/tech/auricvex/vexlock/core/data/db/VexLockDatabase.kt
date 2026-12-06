package tech.auricvex.vexlock.core.data.db

import androidx.room.Database
import androidx.room.RoomDatabase

/**
 * The VexLock Room database (spec §6.3). Version 1 holds only the
 * ciphertext-only vault items table; sync metadata and settings
 * tables land with the Phase 4 repository.
 */
@Database(entities = [VaultItemEntity::class], version = 1, exportSchema = false)
abstract class VexLockDatabase : RoomDatabase() {
    abstract fun vaultItemDao(): VaultItemDao
}
