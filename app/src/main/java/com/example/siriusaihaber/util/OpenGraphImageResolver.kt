package com.example.siriusaihaber.util

import com.example.siriusaihaber.data.models.Article
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.ConcurrentHashMap

object OpenGraphImageResolver {
    private val cache = ConcurrentHashMap<String, String>()
    private val missingCache = ConcurrentHashMap.newKeySet<String>()
    private val metaTagRegex = Regex("<meta\\s+[^>]*>", RegexOption.IGNORE_CASE)
    private val attrRegex = Regex("""([a-zA-Z:-]+)\s*=\s*["']([^"']+)["']""")
    private val imageKeys = setOf("og:image", "og:image:url", "twitter:image", "twitter:image:src")

    suspend fun resolve(article: Article): String? {
        val sourceUrl = article.sourceUrl?.trim()?.takeIf { it.startsWith("http", ignoreCase = true) }
            ?: article.readableSourceLinks.firstOrNull()?.sourceUrl?.trim()?.takeIf { it.startsWith("http", ignoreCase = true) }
            ?: return null

        cache[sourceUrl]?.let { return it }
        if (sourceUrl in missingCache) return null

        val resolved = fetchOpenGraphImage(sourceUrl)
        if (resolved.isNullOrBlank()) {
            missingCache.add(sourceUrl)
            return null
        }

        cache[sourceUrl] = resolved
        return resolved
    }

    private suspend fun fetchOpenGraphImage(sourceUrl: String): String? = withContext(Dispatchers.IO) {
        runCatching {
            val connection = (URL(sourceUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = true
                connectTimeout = 3500
                readTimeout = 4500
                requestMethod = "GET"
                setRequestProperty("User-Agent", "Mozilla/5.0 SiriusAIHaber/1.0")
                setRequestProperty("Accept", "text/html,application/xhtml+xml")
            }

            connection.inputStream.bufferedReader(Charsets.UTF_8).use { reader ->
                val htmlHead = buildString {
                    var total = 0
                    while (total < MAX_HEAD_CHARS) {
                        val line = reader.readLine() ?: break
                        appendLine(line)
                        total += line.length
                        if (line.contains("</head>", ignoreCase = true)) break
                    }
                }
                extractImageUrl(htmlHead, sourceUrl)
            }.also {
                connection.disconnect()
            }
        }.getOrNull()
    }

    private fun extractImageUrl(html: String, baseUrl: String): String? {
        return metaTagRegex.findAll(html)
            .mapNotNull { tagMatch ->
                val attrs = attrRegex.findAll(tagMatch.value)
                    .associate { match ->
                        match.groupValues[1].lowercase() to decodeHtml(match.groupValues[2].trim())
                    }
                val key = attrs["property"] ?: attrs["name"]
                val content = attrs["content"]
                if (key?.lowercase() in imageKeys && !content.isNullOrBlank()) {
                    resolveUrl(baseUrl, content)
                } else {
                    null
                }
            }
            .firstOrNull { it.startsWith("http", ignoreCase = true) }
    }

    private fun resolveUrl(baseUrl: String, imageUrl: String): String {
        return runCatching { URL(URL(baseUrl), imageUrl).toString() }.getOrDefault(imageUrl)
    }

    private fun decodeHtml(value: String): String {
        return value
            .replace("&amp;", "&")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
    }

    private const val MAX_HEAD_CHARS = 80_000
}
