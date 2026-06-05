package com.example.siriusaihaber.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.siriusaihaber.data.local.dao.BookmarkDao
import com.example.siriusaihaber.data.local.dao.CachedArticleDao
import com.example.siriusaihaber.data.local.dao.NotificationHistoryDao
import com.example.siriusaihaber.data.local.entities.BookmarkEntity
import com.example.siriusaihaber.data.local.entities.CachedArticleEntity
import com.example.siriusaihaber.data.local.entities.NotificationHistoryEntity

@Database(
    entities = [
        BookmarkEntity::class,
        CachedArticleEntity::class,
        NotificationHistoryEntity::class
    ],
    version = 3,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun bookmarkDao(): BookmarkDao
    abstract fun cachedArticleDao(): CachedArticleDao
    abstract fun notificationHistoryDao(): NotificationHistoryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "sirius_haber_database"
                )
                    .addMigrations(MIGRATION_2_3)
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS cached_articles (
                        id TEXT NOT NULL PRIMARY KEY,
                        sequenceId INTEGER,
                        title TEXT,
                        category TEXT,
                        imageUrl TEXT,
                        sourceUrl TEXT,
                        sourceName TEXT,
                        createdAt TEXT,
                        clusterId TEXT,
                        summaryShort TEXT,
                        summaryDetail TEXT,
                        sourceCount INTEGER,
                        sources TEXT NOT NULL,
                        sourceLinks TEXT NOT NULL,
                        newsCount INTEGER,
                        sourceLabel TEXT,
                        sourceNamesText TEXT,
                        readableDate TEXT,
                        cachedAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS notification_history (
                        articleId TEXT NOT NULL PRIMARY KEY,
                        title TEXT NOT NULL,
                        source TEXT NOT NULL,
                        category TEXT NOT NULL,
                        createdAt TEXT,
                        deliveredAt INTEGER NOT NULL,
                        isRead INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }
    }
}
