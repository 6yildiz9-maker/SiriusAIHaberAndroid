package com.example.siriusaihaber.util

import com.example.siriusaihaber.data.models.Article

object SearchTopicSuggester {
    private val stopWords = setOf(
        "bir", "ve", "ile", "için", "son", "daha", "yeni", "olan", "sonra", "önce",
        "göre", "karşı", "haber", "haberi", "açıklandı", "başladı", "devam"
    )

    private val semanticGroups = mapOf(
        "enflasyon" to listOf("fiyat artışı", "merkez bankası", "faiz", "dolar", "ekonomi"),
        "ekonomi" to listOf("piyasa", "dolar", "euro", "faiz", "borsa", "enflasyon"),
        "yapay zeka" to listOf("ai", "teknoloji", "veri", "model", "otomasyon"),
        "teknoloji" to listOf("yapay zeka", "uygulama", "siber", "veri", "telefon"),
        "siyaset" to listOf("meclis", "bakan", "parti", "seçim", "açıklama"),
        "spor" to listOf("maç", "transfer", "lig", "kulüp", "teknik direktör"),
        "sağlık" to listOf("hastane", "doktor", "ilaç", "tedavi", "bakanlık")
    )

    fun fromArticles(articles: List<Article>, limit: Int = 8): List<String> {
        val categoryTopics = articles
            .mapNotNull { it.category }
            .filter { it.isNotBlank() }

        val titleTopics = articles
            .flatMap { article ->
                article.title.orEmpty()
                    .replace(Regex("[^A-Za-zÇĞİÖŞÜçğıöşü0-9\\s]"), " ")
                    .split(Regex("\\s+"))
            }
            .map { it.trim() }
            .filter { it.length >= 4 }
            .filterNot { it.lowercase() in stopWords }

        return (categoryTopics + titleTopics)
            .groupingBy { it.replaceFirstChar { char -> char.titlecase() } }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .map { "#${it.key}" }
            .distinct()
            .take(limit)
    }

    fun expandQuery(query: String): List<String> {
        val normalized = query.trim().lowercase()
        if (normalized.isBlank()) return emptyList()

        val direct = semanticGroups[normalized].orEmpty()
        val partial = semanticGroups
            .filterKeys { key -> normalized.contains(key) || key.contains(normalized) }
            .values
            .flatten()

        return (listOf(normalized) + direct + partial)
            .map { it.trim().lowercase() }
            .filter { it.isNotBlank() }
            .distinct()
            .take(8)
    }

    fun semanticFilter(articles: List<Article>, query: String, limit: Int = 50): List<Article> {
        val terms = expandQuery(query)
        if (terms.isEmpty()) return emptyList()

        return articles
            .mapNotNull { article ->
                val text = listOf(
                    article.title,
                    article.summaryShort,
                    article.summaryDetail,
                    article.category,
                    article.sourceName
                ).joinToString(" ").lowercase()
                val score = terms.count { term -> text.contains(term) }
                if (score > 0) article to score else null
            }
            .sortedWith(compareByDescending<Pair<Article, Int>> { it.second }.thenByDescending { it.first.createdAt })
            .map { it.first }
            .distinctBy { it.id ?: it.title }
            .take(limit)
    }
}
