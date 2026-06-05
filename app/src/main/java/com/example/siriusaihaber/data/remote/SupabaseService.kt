package com.example.siriusaihaber.data.remote

import com.example.siriusaihaber.data.models.Article
import com.example.siriusaihaber.data.models.NewsCategoryNormalizer
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

class SupabaseService {

    companion object {
        private const val BASE_URL = "https://sirius-news-cloudflare.sirius-haber.workers.dev"
    }

    private val client = HttpClient(OkHttp) {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                explicitNulls = false
            })
        }
        install(HttpTimeout) {
            requestTimeoutMillis = 20_000
            connectTimeoutMillis = 12_000
            socketTimeoutMillis = 20_000
        }
    }

    suspend fun getAllArticles(
        page: Int = 0,
        pageSize: Int = 20,
        source: String? = null,
        offset: Int? = null
    ): Result<List<Article>> = withContext(Dispatchers.IO) {
        fetchFeed(page = page, pageSize = pageSize, source = source, offset = offset)
    }

    suspend fun getArticlesByCategory(
        category: String,
        page: Int = 0,
        pageSize: Int = 20,
        source: String? = null,
        offset: Int? = null
    ): Result<List<Article>> = withContext(Dispatchers.IO) {
        fetchFeed(page = page, pageSize = pageSize, category = category, source = source, offset = offset)
    }

    suspend fun searchArticles(
        query: String,
        page: Int = 0,
        pageSize: Int = 20,
        source: String? = null
    ): Result<List<Article>> = withContext(Dispatchers.IO) {
        fetchFeed(page = page, pageSize = pageSize, source = source, query = query)
    }

    suspend fun getArticleById(id: Long): Result<Article> = withContext(Dispatchers.IO) {
        try {
            Result.success(client.get("$BASE_URL/articles/$id.json").body<Article>())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getRelatedArticles(clusterId: String, excludeId: Long, limit: Long = 5): Result<List<Article>> =
        withContext(Dispatchers.IO) {
            fetchFeed(
                page = 0,
                pageSize = limit.toInt(),
                clusterId = clusterId,
                excludeId = excludeId
            )
        }

    suspend fun getCategories(): Result<List<String>> = withContext(Dispatchers.IO) {
        try {
            val articles = fetchFeed(page = 0, pageSize = 80).getOrNull().orEmpty()
            val categories = NewsCategoryNormalizer.cleanList(
                categories = articles.mapNotNull { it.category?.trim() },
                includeAll = false
            )
            Result.success(categories.ifEmpty { NewsCategoryNormalizer.defaults })
        } catch (e: Exception) {
            Result.success(NewsCategoryNormalizer.defaults)
        }
    }

    suspend fun getSources(): Result<List<String>> = withContext(Dispatchers.IO) {
        try {
            val articles = fetchFeed(page = 0, pageSize = 80).getOrNull().orEmpty()
            val sources = articles.flatMap { article ->
                article.sourceList + listOfNotNull(article.sourceName?.trim()?.takeIf { it.isNotBlank() })
            }
                .filter { it.isNotBlank() }
                .distinct()
                .sorted()

            Result.success(listOf("Hepsi") + sources)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun fetchFeed(
        page: Int,
        pageSize: Int,
        category: String? = null,
        source: String? = null,
        query: String? = null,
        clusterId: String? = null,
        excludeId: Long? = null,
        offset: Int? = null
    ): Result<List<Article>> {
        return try {
            val response = client.get("$BASE_URL/api/feed") {
                parameter("limit", pageSize.coerceIn(1, 60))
                parameter("offset", offset ?: page * pageSize)
                category?.takeIf { it.isNotBlank() && it != "Tümü" }?.let { parameter("category", it) }
                source?.takeIf { it.isNotBlank() && it != "Hepsi" }?.let { parameter("source", it) }
                query?.takeIf { it.isNotBlank() }?.let { parameter("q", it.trim()) }
                clusterId?.takeIf { it.isNotBlank() }?.let { parameter("cluster_id", it) }
                excludeId?.let { parameter("exclude_id", it) }
            }.body<CloudflareFeedResponse>()

            Result.success(response.news)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

@Serializable
private data class CloudflareFeedResponse(
    val success: Boolean = false,
    val news: List<Article> = emptyList(),
    @SerialName("next_cursor")
    val nextCursor: String? = null
)
