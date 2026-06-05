package com.example.siriusaihaber.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val id: String,
    val title: String,
    val summary: String,
    val content: String,
    val imageUrl: String,
    val source: String,
    val author: String?,
    val categoryId: String,
    val categoryName: String,
    val categoryIcon: String,
    val categoryColor: String,
    val publishedAt: Date,
    val readTime: Int,
    val tags: List<String>,
    val viewCount: Int,
    val bookmarkedAt: Long = System.currentTimeMillis()
)
