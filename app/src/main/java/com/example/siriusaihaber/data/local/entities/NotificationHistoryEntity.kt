package com.example.siriusaihaber.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notification_history")
data class NotificationHistoryEntity(
    @PrimaryKey val articleId: String,
    val title: String,
    val source: String,
    val category: String,
    val createdAt: String?,
    val deliveredAt: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)
