package com.example.siriusaihaber.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.siriusaihaber.data.models.Article
import com.example.siriusaihaber.data.models.ArticleSourceLink

@Entity(tableName = "cached_articles")
data class CachedArticleEntity(
    @PrimaryKey val id: String,
    val sequenceId: Long?,
    val title: String?,
    val category: String?,
    val imageUrl: String?,
    val sourceUrl: String?,
    val sourceName: String?,
    val createdAt: String?,
    val clusterId: String?,
    val summaryShort: String?,
    val summaryDetail: String?,
    val sourceCount: Int?,
    val sources: List<String>,
    val sourceLinks: List<ArticleSourceLink>,
    val newsCount: Int?,
    val sourceLabel: String?,
    val sourceNamesText: String?,
    val readableDate: String?,
    val cachedAt: Long = System.currentTimeMillis()
) {
    fun toArticle(): Article = Article(
        sequenceId = sequenceId,
        title = title,
        category = category,
        imageUrl = imageUrl,
        sourceUrl = sourceUrl,
        sourceName = sourceName,
        createdAt = createdAt,
        clusterId = clusterId,
        summaryShort = summaryShort,
        summaryDetail = summaryDetail,
        sourceCount = sourceCount,
        sources = sources,
        sourceLinks = sourceLinks,
        newsCount = newsCount,
        sourceLabel = sourceLabel,
        sourceNamesText = sourceNamesText,
        readableDate = readableDate
    )

    companion object {
        fun fromArticle(article: Article): CachedArticleEntity = CachedArticleEntity(
            id = article.id?.toString() ?: article.sourceUrl ?: article.title ?: article.hashCode().toString(),
            sequenceId = article.sequenceId,
            title = article.title,
            category = article.category,
            imageUrl = article.imageUrl,
            sourceUrl = article.sourceUrl,
            sourceName = article.sourceName,
            createdAt = article.createdAt,
            clusterId = article.clusterId,
            summaryShort = article.summaryShort,
            summaryDetail = article.summaryDetail,
            sourceCount = article.sourceCount,
            sources = article.sources.orEmpty(),
            sourceLinks = article.sourceLinks.orEmpty(),
            newsCount = article.newsCount,
            sourceLabel = article.sourceLabel,
            sourceNamesText = article.sourceNamesText,
            readableDate = article.readableDate
        )
    }
}
