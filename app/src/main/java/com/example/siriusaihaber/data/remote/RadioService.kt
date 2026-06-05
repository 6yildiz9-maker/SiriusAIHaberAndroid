package com.example.siriusaihaber.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

class RadioService {
    private val client = HttpClient(OkHttp) {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                explicitNulls = false
            })
        }
        install(HttpTimeout) {
            requestTimeoutMillis = 15_000
            connectTimeoutMillis = 10_000
            socketTimeoutMillis = 15_000
        }
    }

    suspend fun getStatus(): RadioStatusResponse {
        return client.get("$BASE_URL/api/radio/status").body()
    }

    companion object {
        private const val BASE_URL = "https://sirius-news-cloudflare.sirius-haber.workers.dev"
    }
}

@Serializable
data class RadioStatusResponse(
    val success: Boolean = false,
    val current: RadioTrackDto? = null,
    val upcoming: List<RadioTrackDto> = emptyList(),
    @SerialName("generated_at")
    val generatedAt: String? = null
)

@Serializable
data class RadioTrackDto(
    val id: Long? = null,
    @SerialName("track_id")
    val trackId: Long? = null,
    val title: String? = null,
    val artist: String? = null,
    val category: String? = null,
    val mood: String? = null,
    @SerialName("duration_seconds")
    val durationSeconds: Int? = null,
    @SerialName("audio_url")
    val audioUrl: String? = null,
    @SerialName("cover_image_url")
    val coverImageUrl: String? = null,
    @SerialName("start_at")
    val startAt: String? = null,
    @SerialName("end_at")
    val endAt: String? = null
)
