package com.sirius.haber.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Serializable
data class Article(
    val id: Long,
    val title: String,
    val summary: String,
    val link: String,
    val source: String,
    val category: String,
    
    @SerialName("published")
    val publishedRaw: String? = null,
    
    @SerialName("created_at")
    val createdAtRaw: String? = null,
    
    @SerialName("image_url")
    val imageUrl: String? = null,
    
    @SerialName("cluster_id")
    val clusterId: String? = null
) {
    val published: String
        get() = formatDate(publishedRaw)
    
    val createdAt: String
        get() = formatDate(createdAtRaw)
    
    val displayImageUrl: String
        get() = imageUrl ?: "https://placehold.co/600x400/1A73E8/FFFFFF?text=Sirius+Haber"
    
    val timeAgo: String
        get() = calculateTimeAgo(publishedRaw)
    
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

@Serializable
data class Cluster(
    val id: String,
    
    @SerialName("cluster_summary")
    val clusterSummary: String? = null,
    
    val category: String? = null,
    
    @SerialName("is_detective_ready")
    val isDetectiveReady: Boolean = false,
    
    @SerialName("created_at")
    val createdAtRaw: String? = null,
    
    val articles: List<Article>? = null
)

@Serializable
data class ArticleWithCluster(
    val article: Article,
    val cluster: Cluster? = null
)
