package com.app.sakinah.core.database

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val id: String,
    val title: String,
    val subtitle: String,
    val kind: String,
    val route: String,
    val sourceLabel: String,
    val sourceUrl: String,
    val savedAtMs: Long,
)

@Entity(tableName = "downloads")
data class DownloadRecordEntity(
    @PrimaryKey val key: String,
    val title: String,
    val sourceUrl: String,
    val localPath: String,
    val sizeBytes: Long,
    val downloadedAtMs: Long,
)

@Dao
interface SakinahBookmarkDao {
    @Query("SELECT * FROM bookmarks ORDER BY savedAtMs DESC")
    fun observeAll(): Flow<List<BookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT EXISTS(SELECT 1 FROM bookmarks WHERE id = :id)")
    suspend fun exists(id: String): Boolean
}

@Dao
interface SakinahDownloadDao {
    @Query("SELECT * FROM downloads ORDER BY downloadedAtMs DESC")
    fun observeAll(): Flow<List<DownloadRecordEntity>>

    @Query("SELECT * FROM downloads WHERE `key` = :key LIMIT 1")
    suspend fun getByKey(key: String): DownloadRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: DownloadRecordEntity)

    @Query("DELETE FROM downloads WHERE `key` = :key")
    suspend fun deleteByKey(key: String)
}

@Database(
    entities = [
        BookmarkEntity::class,
        DownloadRecordEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class SakinahDatabase : RoomDatabase() {
    abstract fun bookmarkDao(): SakinahBookmarkDao
    abstract fun downloadDao(): SakinahDownloadDao

    companion object {
        @Volatile
        private var instance: SakinahDatabase? = null

        fun getInstance(context: Context): SakinahDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    SakinahDatabase::class.java,
                    "sakinah_v2.db",
                ).build().also { instance = it }
            }
    }
}
