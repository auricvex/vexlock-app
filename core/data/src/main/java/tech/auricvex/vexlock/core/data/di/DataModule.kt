package tech.auricvex.vexlock.core.data.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import tech.auricvex.vexlock.core.data.db.VaultItemDao
import tech.auricvex.vexlock.core.data.db.VexLockDatabase
import javax.inject.Singleton

/**
 * Hilt module for the data layer (spec §6.3 / §6.7). Phase 2
 * provides only the Room database and its DAO — no repository or
 * sync wiring yet. The vault UI runs on fake data in Phase 2 and
 * the real repository lands in Phase 4. The database stores
 * ciphertext only (see [tech.auricvex.vexlock.core.data.db.VaultItemEntity]);
 * no plaintext item field ever reaches a column.
 */
@Module
@InstallIn(SingletonComponent::class)
object DataModule {
    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
    ): VexLockDatabase = Room.databaseBuilder(context, VexLockDatabase::class.java, "vexlock.db").build()

    @Provides
    fun provideVaultItemDao(db: VexLockDatabase): VaultItemDao = db.vaultItemDao()
}
