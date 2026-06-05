package com.example.siriusaihaber.data.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Serializable
data class ArticleSourceLink(
    @SerialName("source_name")
    val sourceName: String? = null,

    @SerialName("source_url")
    val sourceUrl: String? = null
) {
    val displayName: String
        get() = sourceName?.trim()?.takeIf { it.isNotBlank() } ?: "Kaynak"
}

@Serializable
data class Article(
    @SerialName("sequence_id")
    val sequenceId: Long? = null,

    @SerialName("title")
    val title: String? = null,

    @SerialName("category")
    val category: String? = null,

    @SerialName("image_url")
    val imageUrl: String? = null,

    @SerialName("source_url")
    val sourceUrl: String? = null,

    @SerialName("source_name")
    val sourceName: String? = null,

    @SerialName("created_at")
    val createdAt: String? = null,

    @SerialName("cluster_id")
    val clusterId: String? = null,

    @SerialName("summary_short")
    val summaryShort: String? = null,

    @SerialName("summary_detail")
    val summaryDetail: String? = null,

    @SerialName("source_count")
    val sourceCount: Int? = null,

    @SerialName("sources")
    val sources: List<String>? = null,

    @SerialName("source_links")
    val sourceLinks: List<ArticleSourceLink>? = null,

    @SerialName("news_count")
    val newsCount: Int? = null,

    @SerialName("source_label")
    val sourceLabel: String? = null,

    @SerialName("source_names_text")
    val sourceNamesText: String? = null,

    @SerialName("readable_date")
    val readableDate: String? = null,

    @kotlinx.serialization.Transient
    val relatedArticles: List<Article> = emptyList()
) {
    val id: Long? get() = sequenceId

    val isClustered: Boolean get() = !clusterId.isNullOrEmpty()

    val displaySummary: String
        get() = summaryShort ?: summaryDetail ?: ""

    val sourceList: List<String>
        get() = sources.orEmpty()
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()

    val hasMultipleSources: Boolean
        get() = maxOf(sourceCount ?: 0, sourceList.size) > 1

    val displaySource: String
        get() {
            val label = sourceLabel?.trim()
            if (!label.isNullOrBlank()) return label

            val primary = sourceName?.trim()?.takeIf { it.isNotBlank() }
                ?: sourceList.firstOrNull()
                ?: "Bilinmiyor"
            val resolvedCount = maxOf(sourceCount ?: 0, sourceList.size, if (primary == "Bilinmiyor") 0 else 1)

            return if (resolvedCount > 1) {
                "$primary + ${resolvedCount - 1} kaynak"
            } else {
                primary
            }
        }

    val displaySourceList: String
        get() = sourceList.takeIf { it.isNotEmpty() }?.joinToString(", ") ?: displaySource

    val readableSourceLinks: List<ArticleSourceLink>
        get() {
            val links = sourceLinks.orEmpty()
                .filter { !it.sourceUrl.isNullOrBlank() }
                .distinctBy { "${it.displayName.lowercase(Locale.getDefault())}|${it.sourceUrl}" }

            if (links.isNotEmpty()) return links

            val fallbackUrl = sourceUrl?.trim()?.takeIf { it.isNotBlank() } ?: return emptyList()
            return listOf(ArticleSourceLink(sourceName = sourceName, sourceUrl = fallbackUrl))
        }

    val displayLink: String
        get() = sourceUrl ?: ""

    val published: String
        get() = readableDate ?: formatDate(createdAt)

    val displayImageUrl: String
        get() = imageUrl ?: "https://placehold.co/600x400/1A73E8/FFFFFF?text=Sirius+Haber"

    val timeAgo: String
        get() = readableDate ?: calculateTimeAgo(createdAt)

    companion object {
        private fun formatDate(isoString: String?): String {
            if (isoString.isNullOrEmpty()) return "Bilinmiyor"
            return try {
                val instant = Instant.parse(isoString)
                val formatter = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", Locale("tr"))
                    .withZone(ZoneId.of("Europe/Istanbul"))
                formatter.format(instant)
            } catch (e: Exception) {
                isoString
            }
        }

        private fun calculateTimeAgo(isoString: String?): String {
            if (isoString.isNullOrEmpty()) return "Bilinmiyor"
            return try {
                val published = Instant.parse(isoString)
                val now = Instant.now()
                val minutes = java.time.Duration.between(published, now).toMinutes()
                val hours = minutes / 60
                val days = hours / 24

                when {
                    minutes < 1 -> "Az önce"
                    minutes < 60 -> "$minutes dakika önce"
                    hours < 24 -> "$hours saat önce"
                    days < 7 -> "$days gün önce"
                    else -> formatDate(isoString)
                }
            } catch (e: Exception) {
                "Bilinmiyor"
            }
        }
    }
}
