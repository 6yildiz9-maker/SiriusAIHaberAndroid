package com.example.siriusaihaber.data.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Cluster(
    @SerialName("id")
    val id: String,

    @SerialName("cluster_summary")
    val clusterSummary: String? = null,

    @SerialName("category")
    val category: String? = null,

    @SerialName("is_detective_ready")
    val isDetectiveReady: Boolean = false,

    @SerialName("created_at")
    val createdAtRaw: String? = null,

    @SerialName("articles")
    val articles: List<RemoteArticle>? = null
)

@Serializable
data class RemoteArticle(
    @SerialName("id")
    val id: Long? = null,

    @SerialName("title")
    val title: String? = null,

    @SerialName("summary")
    val summary: String? = null,

    @SerialName("link")
    val link: String? = null,

    @SerialName("source")
    val source: String? = null,

    @SerialName("published")
    val published: String? = null,

    @SerialName("category")
    val category: String? = null,

    @SerialName("image_url")
    val imageUrl: String? = null
)

@Serializable
data class ArticleWithCluster(
    val article: Article,
    val cluster: Cluster? = null
)
