package com.example.siriusaihaber.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.siriusaihaber.data.local.entities.NotificationHistoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NotificationHistoryDao {
    @Query("SELECT * FROM notification_history ORDER BY deliveredAt DESC LIMIT :limit")
    fun getLatest(limit: Int = 50): Flow<List<NotificationHistoryEntity>>

    @Query("SELECT COUNT(*) FROM notification_history WHERE isRead = 0")
    fun unreadCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(notification: NotificationHistoryEntity)

    @Query("UPDATE notification_history SET isRead = 1 WHERE articleId IN (:ids)")
    suspend fun markRead(ids: Collection<String>)

    @Query("DELETE FROM notification_history WHERE deliveredAt < :threshold")
    suspend fun deleteOlderThan(threshold: Long)
}
