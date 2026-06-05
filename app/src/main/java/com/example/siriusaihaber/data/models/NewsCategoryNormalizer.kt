package com.example.siriusaihaber.data.models

object NewsCategoryNormalizer {
    const val ALL = "Tümü"
    const val GENERAL = "Gündem"

    val defaults = listOf(
        GENERAL,
        "Ekonomi",
        "Spor",
        "Dünya",
        "Teknoloji",
        "Sağlık",
        "Kültür",
        "Siyaset",
        "Eğitim",
        "Yaşam"
    )

    private val blockedParts = listOf(
        "aa",
        "dha",
        "iha",
        "i̇ha",
        "anka",
        "ajansı",
        "haberleri",
        "son dakika",
        "http",
        "www."
    )

    private val aliases = mapOf(
        "genel" to GENERAL,
        "gundem" to GENERAL,
        "gündem" to GENERAL,
        "sondakika" to GENERAL,
        "son dakika" to GENERAL,
        "siyaset" to "Siyaset",
        "politika" to "Siyaset",
        "ekonomi" to "Ekonomi",
        "finans" to "Ekonomi",
        "spor" to "Spor",
        "dünya" to "Dünya",
        "dunya" to "Dünya",
        "teknoloji" to "Teknoloji",
        "bilim teknoloji" to "Teknoloji",
        "sağlık" to "Sağlık",
        "saglik" to "Sağlık",
        "kültür" to "Kültür",
        "kultur" to "Kültür",
        "sanat" to "Kültür",
        "eğitim" to "Eğitim",
        "egitim" to "Eğitim",
        "yaşam" to "Yaşam",
        "yasam" to "Yaşam",
        "magazin" to "Magazin",
        "otomobil" to "Otomobil"
    )

    fun normalize(raw: String?): String {
        val cleaned = raw
            ?.trim()
            ?.replace(Regex("\\s+"), " ")
            ?.removeSurrounding("\"")
            .orEmpty()

        if (cleaned.isBlank()) return GENERAL

        val lower = cleaned.lowercase()
        val isDirty = cleaned.length > 24 ||
            blockedParts.any { lower.contains(it) } ||
            lower.any { it == '/' || it == '\\' || it == '?' || it == '&' || it == '=' }

        if (isDirty) return GENERAL

        aliases[lower]?.let { return it }

        return cleaned.replaceFirstChar { char ->
            if (char.isLowerCase()) char.titlecase() else char.toString()
        }
    }

    fun cleanList(categories: List<String>, includeAll: Boolean = true): List<String> {
        val cleaned = categories
            .map { normalize(it) }
            .filter { it.isNotBlank() }
            .distinct()

        val orderedDefaults = defaults.filter { it in cleaned }
        val custom = cleaned
            .filterNot { it in defaults }
            .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it })

        val result = orderedDefaults + custom
        return if (includeAll) listOf(ALL) + result else result
    }
}
