package com.example.siriusaihaber.util

import com.example.siriusaihaber.data.models.Article

data class SiriusAiInsight(
    val title: String,
    val summary: String,
    val sections: List<SiriusAiInsightSection>,
    val metrics: List<SiriusAiMetric> = emptyList()
)

data class SiriusAiInsightSection(
    val title: String,
    val body: String
)

data class SiriusAiMetric(
    val label: String,
    val value: Int,
    val level: SiriusAiMetricLevel,
    val helper: String
)

enum class SiriusAiMetricLevel {
    LOW,
    MEDIUM,
    HIGH
}

object SiriusAiInsights {
    fun build(article: Article): SiriusAiInsight {
        val sourceCount = maxOf(article.sourceCount ?: 0, article.sourceList.size)
        val toneSignal = calculateToneSignal(article)
        val reliabilityScore = calculateReliabilityScore(article, sourceCount, toneSignal)
        val metrics = listOf(
            SiriusAiMetric(
                label = "Kaynak Çeşitliliği",
                value = when {
                    sourceCount >= 4 -> 92
                    sourceCount == 3 -> 78
                    sourceCount == 2 -> 58
                    else -> 34
                },
                level = when {
                    sourceCount >= 3 -> SiriusAiMetricLevel.HIGH
                    sourceCount == 2 -> SiriusAiMetricLevel.MEDIUM
                    else -> SiriusAiMetricLevel.LOW
                },
                helper = if (sourceCount >= 2) {
                    "$sourceCount kaynak sinyali bulundu."
                } else {
                    "Tek kaynaklı haberlerde çapraz kontrol daha önemli."
                }
            ),
            SiriusAiMetric(
                label = "Dil Sakinliği",
                value = (100 - toneSignal * 18).coerceIn(18, 96),
                level = when {
                    toneSignal <= 1 -> SiriusAiMetricLevel.HIGH
                    toneSignal <= 3 -> SiriusAiMetricLevel.MEDIUM
                    else -> SiriusAiMetricLevel.LOW
                },
                helper = when {
                    toneSignal <= 1 -> "Abartılı veya yönlendirici dil sinyali düşük."
                    toneSignal <= 3 -> "Başlık ve özette bazı güçlü vurgu kelimeleri var."
                    else -> "Duygusal ton belirgin; kaynak metni kontrol edilmeli."
                }
            ),
            SiriusAiMetric(
                label = "Bilgi Güven Sinyali",
                value = reliabilityScore,
                level = when {
                    reliabilityScore >= 75 -> SiriusAiMetricLevel.HIGH
                    reliabilityScore >= 50 -> SiriusAiMetricLevel.MEDIUM
                    else -> SiriusAiMetricLevel.LOW
                },
                helper = "Kaynak sayısı, özet doluluğu ve başlık bütünlüğü birlikte puanlandı."
            )
        )
        val sentences = article.displaySummary
            .split('.', '!', '?')
            .map { it.trim() }
            .filter { it.length > 24 }
            .take(3)
        val sourceNames = article.sourceList.take(4).ifEmpty {
            listOf(article.displaySource)
        }
        val sourcePerspective = if (sourceCount > 1) {
            "${sourceNames.joinToString(", ")} gibi kaynaklarda geçen haber, ortak olayı farklı başlık ve önceliklerle sunabilir."
        } else {
            "Haber tek ana kaynak üzerinden göründüğü için farklı kaynaklardan doğrulama yapmak kullanıcıya daha dengeli bir bağlam sağlar."
        }
        val biasSignal = detectToneSignal(article)
        val reliability = buildReliabilityNote(article, sourceCount)
        val contradiction = buildContradictionNote(article, sourceNames, sourceCount)
        val historicalContext = buildHistoricalContext(article)
        val context = sentences.firstOrNull()
            ?: article.title
            ?: "Haberin ana bağlamı kaynak metinden ve kategori bilgisinden okunabilir."

        val sections = listOf(
            SiriusAiInsightSection(
                title = "Kısa Bağlam",
                body = context
            ),
            SiriusAiInsightSection(
                title = "Kaynak Perspektifi",
                body = sourcePerspective
            ),
            SiriusAiInsightSection(
                title = "Çelişki Notu",
                body = contradiction
            ),
            SiriusAiInsightSection(
                title = "Bilgi Güvenilirliği",
                body = reliability
            ),
            SiriusAiInsightSection(
                title = "Tarihsel Bağlam",
                body = historicalContext
            ),
            SiriusAiInsightSection(
                title = "Dikkat Edilmesi Gerekenler",
                body = biasSignal
            ),
            SiriusAiInsightSection(
                title = "Tarafsız Özet",
                body = buildNeutralSummary(article, sentences)
            )
        )

        return SiriusAiInsight(
            title = "Sirius AI Analizi",
            summary = if (sourceCount > 1) {
                "Bu haber ${sourceCount} kaynakta izleniyor. Aşağıdaki notlar, haberi daha dengeli okumak için hızlı bir kontrol çerçevesi sunar."
            } else {
                "Bu haber için hızlı bağlam, kaynak ve dil kontrolü hazırlandı."
            },
            sections = sections,
            metrics = metrics
        )
    }

    private fun buildNeutralSummary(article: Article, sentences: List<String>): String {
        if (sentences.size >= 2) return sentences.take(2).joinToString(". ") + "."
        return article.summaryShort
            ?: article.summaryDetail
            ?: article.title
            ?: "Haberi değerlendirmek için başlık, kaynak ve kategori bilgileri birlikte okunmalı."
    }

    private fun detectToneSignal(article: Article): String {
        val text = "${article.title.orEmpty()} ${article.displaySummary}".lowercase()
        val assertiveWords = listOf("şok", "bomba", "kriz", "skandal", "son dakika", "iddia", "çarpıcı")
        val matched = assertiveWords.firstOrNull { text.contains(it) }
        return when {
            matched != null -> "Metinde \"$matched\" gibi güçlü vurgu taşıyan ifadeler var. Başlığı okurken olayın doğrulanmış bilgi mi, iddia mı olduğuna dikkat etmek iyi olur."
            article.hasMultipleSources -> "Birden fazla kaynak bulunduğu için başlık dilindeki farklılıklar haberin nasıl çerçevelendiğini gösterebilir."
            else -> "Belirgin abartılı dil işareti bulunmadı; yine de orijinal kaynak ve tarih bilgisi kontrol edilmeli."
        }
    }

    private fun calculateToneSignal(article: Article): Int {
        val text = "${article.title.orEmpty()} ${article.displaySummary}".lowercase()
        val assertiveWords = listOf(
            "şok",
            "bomba",
            "kriz",
            "skandal",
            "son dakika",
            "iddia",
            "çarpıcı",
            "korkunç",
            "muhteşem",
            "gündem oldu",
            "sert tepki"
        )
        val wordHits = assertiveWords.count { text.contains(it) }
        val punctuationHits = listOf('!', '?').sumOf { marker -> text.count { it == marker } }
        return (wordHits + punctuationHits).coerceAtMost(5)
    }

    private fun calculateReliabilityScore(
        article: Article,
        sourceCount: Int,
        toneSignal: Int
    ): Int {
        var score = 24
        if (sourceCount >= 2) score += 18
        if (sourceCount >= 3) score += 12
        if (!article.summaryDetail.isNullOrBlank() || article.displaySummary.length > 120) score += 18
        if (article.displaySource.isNotBlank()) score += 12
        if (!article.title.isNullOrBlank()) score += 10
        score -= toneSignal * 5
        return score.coerceIn(12, 96)
    }

    private fun buildReliabilityNote(article: Article, sourceCount: Int): String {
        val hasDetail = !article.summaryDetail.isNullOrBlank() || article.displaySummary.length > 120
        val hasSource = article.displaySource.isNotBlank()
        val score = listOf(
            sourceCount >= 3,
            sourceCount >= 2,
            hasDetail,
            hasSource,
            !article.title.isNullOrBlank()
        ).count { it }

        val label = when {
            score >= 4 -> "Yüksek"
            score >= 3 -> "Orta"
            else -> "Düşük"
        }

        return "$label güven sinyali: kaynak sayısı, özet bütünlüğü ve kaynak adı birlikte değerlendirildi. Bu skor kesin doğruluk iddiası değil, okuma önceliği veren pratik bir göstergedir."
    }

    private fun buildContradictionNote(
        article: Article,
        sourceNames: List<String>,
        sourceCount: Int
    ): String {
        val text = "${article.title.orEmpty()} ${article.displaySummary}".lowercase()
        val uncertaintyWords = listOf("iddia", "savundu", "öne sürdü", "yalanladı", "tartışma", "tepki", "açıklama")
        val matched = uncertaintyWords.filter { text.contains(it) }.take(3)

        return when {
            sourceCount <= 1 -> "Çelişki kontrolü için en az iki bağımsız kaynak daha faydalı olur. Şimdilik haber tek kaynak çerçevesinde okunmalı."
            matched.isNotEmpty() -> "Metinde ${matched.joinToString(", ")} gibi farklı anlatım veya karşı açıklama ihtimali taşıyan sinyaller var. ${sourceNames.joinToString(", ")} başlıklarının olay adlandırmasını karşılaştırmak iyi olur."
            else -> "Açık bir çelişki sinyali yakalanmadı. Yine de kaynakların hangi ayrıntıları öne çıkardığı, haberin tonunu değiştirebilir."
        }
    }

    private fun buildHistoricalContext(article: Article): String {
        val text = "${article.title.orEmpty()} ${article.displaySummary} ${article.category.orEmpty()}".lowercase()
        val context = when {
            listOf("ekonomi", "enflasyon", "merkez bankası", "dolar", "faiz").any { text.contains(it) } ->
                "Ekonomi haberlerinde tek veriden çok eğilim önemlidir; önceki kararlar, piyasa beklentisi ve resmi veri takvimiyle birlikte okunmalı."
            listOf("seçim", "meclis", "parti", "bakan", "siyaset").any { text.contains(it) } ->
                "Siyasi gelişmelerde açıklamanın zamanı, önceki tutumlar ve kurumlar arası bağlam haberin anlamını değiştirebilir."
            listOf("teknoloji", "yapay zeka", "uygulama", "veri", "siber").any { text.contains(it) } ->
                "Teknoloji haberlerinde duyuru ile kullanıma sunulma tarihi ayrışabilir; ürün, mevzuat ve güvenlik etkisi ayrı ayrı kontrol edilmeli."
            listOf("spor", "maç", "transfer", "lig").any { text.contains(it) } ->
                "Spor haberlerinde resmi kulüp açıklaması, federasyon kararı ve maç takvimi haberin kesinleşme derecesini belirler."
            else ->
                "Bu haber, benzer gelişmelerin önceki açıklamaları ve resmi kaynak kayıtlarıyla birlikte okunduğunda daha net konumlanır."
        }
        return context
    }
}
