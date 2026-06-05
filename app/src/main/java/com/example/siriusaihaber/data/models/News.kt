package com.example.siriusaihaber.data.models

import java.util.Date

data class News(
    val id: String,
    val title: String,
    val summary: String,
    val content: String,
    val imageUrl: String,
    val source: String,
    val author: String? = null,
    val category: Category,
    val isLive: Boolean = false,
    val publishedAt: Date,
    val readTime: Int = 3, // dakika
    val isBookmarked: Boolean = false,
    val tags: List<String> = emptyList(),
    val viewCount: Int = 0
)

data class Category(
    val id: String,
    val name: String,
    val icon: String,
    val color: String,
    val newsCount: Int = 0
)

enum class NewsCategory {
    ALL, POLITICS, SPORTS, ECONOMY, WORLD, SCIENCE, TECHNOLOGY, CULTURE, HEALTH
}
