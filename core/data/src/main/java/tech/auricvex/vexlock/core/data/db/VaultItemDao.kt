package tech.auricvex.vexlock.core.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VaultItemDao {
    /** Insert or replace one item (upsert by [VaultItemEntity.itemId]). */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: VaultItemEntity)

    /** All live items, newest first. */
    @Query("SELECT * FROM vault_items WHERE isDeleted = 0 ORDER BY updatedAtMs DESC")
    fun observeItems(): Flow<List<VaultItemEntity>>

    /** All live items, newest first. */
    @Query("SELECT * FROM vault_items WHERE isDeleted = 0 ORDER BY updatedAtMs DESC")
    suspend fun getAll(): List<VaultItemEntity>

    /** One item by id, or null. Deleted items are returned too. */
    @Query("SELECT * FROM vault_items WHERE itemId = :itemId")
    suspend fun getById(itemId: String): VaultItemEntity?

    /** Soft-delete: marks the item deleted without removing its row. */
    @Query("UPDATE vault_items SET isDeleted = 1 WHERE itemId = :itemId")
    suspend fun markDeleted(itemId: String)

    /** Hard-delete: removes the row entirely. */
    @Query("DELETE FROM vault_items WHERE itemId = :itemId")
    suspend fun delete(itemId: String)
}
