package com.example.siriusaihaber.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.siriusaihaber.data.local.entities.CachedArticleEntity

@Dao
interface CachedArticleDao {
    @Query("SELECT * FROM cached_articles ORDER BY cachedAt DESC LIMIT :limit")
    suspend fun getLatest(limit: Int = 100): List<CachedArticleEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(articles: List<CachedArticleEntity>)

    @Query("DELETE FROM cached_articles WHERE cachedAt < :threshold")
    suspend fun deleteOlderThan(threshold: Long)

    @Query("""
        DELETE FROM cached_articles
        WHERE id NOT IN (
            SELECT id FROM cached_articles
            ORDER BY cachedAt DESC
            LIMIT :maxItems
        )
    """)
    suspend fun deleteExcess(maxItems: Int)
}
