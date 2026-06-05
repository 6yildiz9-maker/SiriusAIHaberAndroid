package com.example.siriusaihaber.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.automirrored.filled.FactCheck
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.automirrored.outlined.Comment
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.siriusaihaber.data.models.Article
import com.example.siriusaihaber.data.models.ArticleSourceLink
import com.example.siriusaihaber.ui.components.AdMobNativeAd
import com.example.siriusaihaber.ui.components.AdUnits
import com.example.siriusaihaber.ui.components.CategoryChip
import com.example.siriusaihaber.ui.components.CompactNewsCard
import com.example.siriusaihaber.ui.components.NewsImageSurface
import com.example.siriusaihaber.ui.components.siriusPremiumBase
import com.example.siriusaihaber.ui.components.siriusPremiumBrush
import com.example.siriusaihaber.ui.components.siriusPremiumMuted
import com.example.siriusaihaber.ui.components.siriusPremiumText
import com.example.siriusaihaber.ui.components.siriusPremiumWeakOverlay
import com.example.siriusaihaber.ui.viewmodel.HaberViewModel
import com.example.siriusaihaber.util.SiriusAiInsights
import com.example.siriusaihaber.util.SiriusAiMetric
import com.example.siriusaihaber.util.SiriusAiMetricLevel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewsDetailScreen(
    newsId: String,
    viewModel: HaberViewModel,
    onBackClick: () -> Unit,
    onShareClick: () -> Unit
) {
    val selectedArticle by viewModel.selectedArticle.collectAsState()
    val relatedArticles by viewModel.relatedArticles.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val context = LocalContext.current
    val premiumBase = siriusPremiumBase()
    val premiumText = siriusPremiumText()
    val premiumMuted = siriusPremiumMuted()
    val premiumWeakOverlay = siriusPremiumWeakOverlay()
    
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    LaunchedEffect(newsId) {
        val articleId = newsId.toLongOrNull()
        if (articleId != null) {
            viewModel.clearSelectedArticle()
            viewModel.selectArticleById(articleId)
        }
    }

    val article = selectedArticle

    if (article == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            if (isLoading) {
                CircularProgressIndicator(strokeWidth = 3.dp)
            } else {
                Text("Haber bulunamadı")
            }
        }
        return
    }

    val sourceLinks = article.readableSourceLinks
    var showSourceSheet by remember(article.id) { mutableStateOf(false) }

    fun openSourceLink(link: ArticleSourceLink) {
        val url = link.sourceUrl?.trim()
        if (!url.isNullOrBlank()) {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }
    }

    if (showSourceSheet) {
        SourcePickerBottomSheet(
            article = article,
            sourceLinks = sourceLinks,
            onDismiss = { showSourceSheet = false },
            onOpenSource = { link ->
                showSourceSheet = false
                openSourceLink(link)
            }
        )
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            val isBookmarked by viewModel.bookmarkedIds.collectAsState()
            val articleId = article.id?.toString() ?: ""

            LargeTopAppBar(
                title = {
                    Text(
                        article.displaySource,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.5).sp
                        ),
                        color = premiumText
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .padding(8.dp)
                            .clip(CircleShape)
                            .background(premiumWeakOverlay)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri", tint = premiumText)
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.toggleBookmark(article) },
                        modifier = Modifier
                            .padding(4.dp)
                            .clip(CircleShape)
                            .background(premiumWeakOverlay)
                    ) {
                        Icon(
                            imageVector = if (isBookmarked.contains(articleId)) 
                                Icons.Default.Bookmark 
                            else 
                                Icons.Default.BookmarkBorder,
                            contentDescription = "Kaydet",
                            tint = if (isBookmarked.contains(articleId)) 
                                Color(0xFFFFD700) 
                            else 
                                premiumText
                        )
                    }
                    IconButton(
                        onClick = onShareClick,
                        modifier = Modifier
                            .padding(4.dp)
                            .clip(CircleShape)
                            .background(premiumWeakOverlay)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = "Paylaş", tint = premiumText)
                    }
                },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = premiumBase,
                    scrolledContainerColor = premiumBase,
                )
            )
        },
        bottomBar = {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .navigationBarsPadding(),
                shape = RoundedCornerShape(24.dp),
                color = premiumBase,
                shadowElevation = 8.dp
            ) {
                Button(
                    onClick = { showSourceSheet = true },
                    enabled = sourceLinks.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        contentColor = premiumText
                    ),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Icon(Icons.Default.OpenInBrowser, contentDescription = null)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        "Haberi Kaynağından Oku",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
        ) {
            item {
                AdMobNativeAd(
                    adUnitId = AdUnits.CONTENT_NATIVE,
                    slotKey = "detail_top_native_${article.id ?: newsId}",
                    fallbackText = "Sirius AI Haber'i ücretsiz tutan sponsor alanı hazırlanıyor.",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
            }

            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .padding(horizontal = 16.dp)
                        .background(siriusPremiumBrush(), RoundedCornerShape(34.dp))
                        .padding(4.dp)
                        .clip(RoundedCornerShape(32.dp))
                ) {
                    NewsImageSurface(
                        article = article,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.Black.copy(alpha = 0.6f)
                                    ),
                                    startY = 300f
                                )
                            )
                    )
                }
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                ) {
                    CategoryChip(text = article.category ?: "Genel")

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = article.title ?: "",
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(siriusPremiumBrush())
                            .padding(18.dp),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.5).sp,
                            lineHeight = 34.sp
                        ),
                        color = premiumText
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    AdMobNativeAd(
                        adUnitId = AdUnits.CONTENT_NATIVE,
                        slotKey = "detail_title_native_${article.id ?: newsId}",
                        fallbackText = "Sponsorlu alan yüklenirken okuma deneyimi kesilmeden devam eder.",
                        modifier = Modifier.padding(vertical = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(siriusPremiumBrush())
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            modifier = Modifier.size(48.dp),
                            shape = CircleShape,
                            color = premiumWeakOverlay
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Newspaper,
                                    contentDescription = null,
                                    tint = Color(0xFF7CA7FF),
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        
                        Column(modifier = Modifier.padding(start = 16.dp)) {
                            Text(
                                text = article.displaySource,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = premiumText
                            )
                            Text(
                                text = "${article.published} • ${article.timeAgo}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = premiumMuted
                            )
                            if (article.hasMultipleSources) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = article.displaySourceList,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = premiumMuted.copy(alpha = 0.82f),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    SiriusAiInsightCard(article = article)

                    Spacer(modifier = Modifier.height(24.dp))

                    AdMobNativeAd(
                        adUnitId = AdUnits.CONTENT_NATIVE,
                        slotKey = "detail_native_${article.id ?: newsId}",
                        fallbackText = "Bu sponsor alanı, uygulamanın ücretsiz kalmasına destek olur.",
                        modifier = Modifier.padding(vertical = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    val detailContent = article.summaryDetail ?: article.summaryShort
                    if (!detailContent.isNullOrBlank()) {
                        Text(
                            text = detailContent,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(24.dp))
                                .background(siriusPremiumBrush())
                                .padding(18.dp),
                            style = MaterialTheme.typography.bodyLarge.copy(
                                lineHeight = 28.sp,
                                letterSpacing = 0.2.sp
                            ),
                            textAlign = TextAlign.Start,
                            color = premiumMuted
                        )
                        Spacer(modifier = Modifier.height(32.dp))

                        AdMobNativeAd(
                            adUnitId = AdUnits.CONTENT_NATIVE,
                            slotKey = "detail_bottom_native_${article.id ?: newsId}",
                            fallbackText = "Okuma sonu sponsor alanı hazırlanıyor.",
                            modifier = Modifier.padding(vertical = 4.dp)
                        )

                        Spacer(modifier = Modifier.height(32.dp))
                    }
                }
            }

            if (relatedArticles.isNotEmpty()) {
                item {
                    Text(
                        text = "Benzer Haberler",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.5).sp
                        ),
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                    )
                }

                items(relatedArticles) { related ->
                    CompactNewsCard(
                        article = related,
                        onClick = { viewModel.selectArticle(related) },
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                    )
                }
                
                item {
                    Spacer(modifier = Modifier.height(100.dp))
                }
            }
        }
    }
}

@Composable
private fun SiriusAiInsightCard(article: Article) {
    val insight = remember(article.id, article.summaryDetail, article.summaryShort) {
        SiriusAiInsights.build(article)
    }
    val sourceMetric = insight.metrics.getOrNull(0)
    val calmMetric = insight.metrics.getOrNull(1)
    val trustMetric = insight.metrics.getOrNull(2)
    val sourceScore = sourceMetric?.value ?: 0
    val calmScore = calmMetric?.value ?: 0
    val trustScore = trustMetric?.value ?: 0
    val summary = insight.sections.firstOrNull { it.title == "Kısa Bağlam" }?.body
        ?: insight.summary
    val neutralSummary = insight.sections.firstOrNull { it.title == "Tarafsız Özet" }?.body
    val detailSections = insight.sections.filterNot {
        it.title == "Kısa Bağlam" || it.title == "Tarafsız Özet"
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SiriusAiAnalysisSummaryCard(
            sourceScore = sourceScore,
            calmScore = calmScore,
            trustScore = trustScore,
            summary = summary
        )

        neutralSummary?.let {
            SiriusAiNeutralSummaryCard(summary = it)
        }

        SiriusAiDetailList(
            sourceMetric = sourceMetric,
            calmMetric = calmMetric,
            trustMetric = trustMetric,
            sections = detailSections
        )

        Row(
            modifier = Modifier.padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = "Analiz otomatik üretilmiştir. Bilgiler değişiklik gösterebilir.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SiriusAiAnalysisSummaryCard(
    sourceScore: Int,
    calmScore: Int,
    trustScore: Int,
    summary: String,
    modifier: Modifier = Modifier
) {
    val premiumBase = siriusPremiumBase()
    val premiumMuted = siriusPremiumMuted()
    val premiumWeakOverlay = siriusPremiumWeakOverlay()

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = premiumBase),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            SiriusAiHeader(trustScore = trustScore)

            Spacer(Modifier.height(20.dp))

            BoxWithConstraints {
                val scoreItems = listOf(
                    Triple("Kaynak Çeşitliliği", sourceScore, "Düşük"),
                    Triple("Dil Sakinliği", calmScore, siriusScoreLabel(calmScore)),
                    Triple("Bilgi Güven", trustScore, siriusScoreLabel(trustScore))
                )
                if (maxWidth < 390.dp) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        scoreItems.forEach { (title, score, label) ->
                            SiriusAiScoreBox(
                                title = title,
                                score = score,
                                color = siriusScoreColor(score),
                                label = label
                            )
                        }
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        scoreItems.forEach { (title, score, label) ->
                            SiriusAiScoreBox(
                                title = title,
                                score = score,
                                color = siriusScoreColor(score),
                                label = label,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 22.dp),
                color = premiumWeakOverlay
            )

            SiriusAiSectionTitle(
                icon = Icons.Default.Description,
                title = "Hızlı Özet"
            )

            Text(
                text = summary,
                color = premiumMuted,
                fontSize = 15.sp,
                lineHeight = 22.sp,
                modifier = Modifier.padding(top = 10.dp)
            )
        }
    }
}

@Composable
private fun SiriusAiHeader(trustScore: Int) {
    val premiumText = siriusPremiumText()
    val premiumMuted = siriusPremiumMuted()

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF3F6BFF), Color(0xFF7C4DFF))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = Color.White
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Sirius AI Analizi",
                    color = premiumText,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "Bu haber yapay zeka ile analiz edildi",
                    color = premiumMuted,
                    fontSize = 13.sp,
                    maxLines = 2
                )
            }
        }

        SiriusAiTrustBadge(score = trustScore)
    }
}

@Composable
private fun SiriusAiTrustBadge(score: Int) {
    val premiumWeakOverlay = siriusPremiumWeakOverlay()
    val text = when {
        score >= 75 -> "YÜKSEK GÜVEN"
        score >= 50 -> "ORTA GÜVEN"
        else -> "DÜŞÜK GÜVEN"
    }
    val color = siriusScoreColor(score)

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(premiumWeakOverlay)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.VerifiedUser,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(18.dp)
        )

        Spacer(Modifier.width(6.dp))

        Text(
            text = text,
            color = color,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun SiriusAiScoreBox(
    title: String,
    score: Int,
    color: Color,
    label: String,
    modifier: Modifier = Modifier
) {
    val premiumText = siriusPremiumText()
    val premiumMuted = siriusPremiumMuted()
    val premiumWeakOverlay = siriusPremiumWeakOverlay()

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(premiumWeakOverlay)
            .padding(14.dp)
    ) {
        Text(
            text = title,
            color = premiumText,
            fontSize = 12.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(Modifier.height(10.dp))

        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = score.toString(),
                color = color,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "/100",
                color = color,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(Modifier.height(12.dp))

        LinearProgressIndicator(
            progress = { score / 100f },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50)),
            color = color,
            trackColor = premiumWeakOverlay
        )

        Spacer(Modifier.height(12.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(color)
            )

            Spacer(Modifier.width(8.dp))

            Text(
                text = label,
                color = premiumMuted,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun SiriusAiNeutralSummaryCard(summary: String) {
    val premiumBase = siriusPremiumBase()
    val premiumMuted = siriusPremiumMuted()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = premiumBase),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            SiriusAiSectionTitle(
                icon = Icons.AutoMirrored.Filled.FactCheck,
                title = "Tarafsız Özet"
            )
            Text(
                text = summary,
                color = premiumMuted,
                fontSize = 14.sp,
                lineHeight = 21.sp,
                modifier = Modifier.padding(top = 10.dp)
            )
        }
    }
}

@Composable
private fun SiriusAiDetailList(
    sourceMetric: SiriusAiMetric?,
    calmMetric: SiriusAiMetric?,
    trustMetric: SiriusAiMetric?,
    sections: List<com.example.siriusaihaber.util.SiriusAiInsightSection>,
    modifier: Modifier = Modifier
) {
    val premiumBase = siriusPremiumBase()
    val premiumWeakOverlay = siriusPremiumWeakOverlay()
    val rows = buildList {
        sections.firstOrNull { it.title == "Kaynak Perspektifi" }?.let {
            add(SiriusAiAnalysisRowData(Icons.Default.Groups, it.title, it.body, sourceMetric?.levelLabel() ?: "Kontrol", siriusMetricColor(sourceMetric?.level)))
        }
        calmMetric?.let {
            add(SiriusAiAnalysisRowData(Icons.Default.Visibility, "Dil Sakinliği", it.helper, it.levelLabel(), siriusMetricColor(it.level)))
        }
        trustMetric?.let {
            add(SiriusAiAnalysisRowData(Icons.Default.VerifiedUser, "Bilgi Güven Sinyali", it.helper, it.levelLabel(), siriusMetricColor(it.level)))
        }
        sections.firstOrNull { it.title == "Çelişki Notu" }?.let {
            add(SiriusAiAnalysisRowData(Icons.Default.WarningAmber, "Çelişki Düzeyi", it.body, "Kontrol", Color(0xFFFFB020)))
        }
        sections.firstOrNull { it.title == "Tarihsel Bağlam" }?.let {
            add(SiriusAiAnalysisRowData(Icons.Default.Schedule, "Tarihsel Bağlantı", it.body, "Var", Color(0xFF6C7CFF)))
        }
        sections.firstOrNull { it.title == "Dikkat Edilmesi Gerekenler" }?.let {
            add(SiriusAiAnalysisRowData(Icons.Default.ReportProblem, it.title, it.body, "Not", Color(0xFFFFB020)))
        }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = premiumBase)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            SiriusAiSectionTitle(
                icon = Icons.Default.Insights,
                title = "Detaylı Analiz"
            )

            Spacer(Modifier.height(14.dp))

            rows.forEachIndexed { index, row ->
                SiriusAiAnalysisRow(row = row)
                if (index < rows.lastIndex) {
                    HorizontalDivider(color = premiumWeakOverlay)
                }
            }
        }
    }
}

private data class SiriusAiAnalysisRowData(
    val icon: ImageVector,
    val title: String,
    val description: String,
    val badge: String,
    val color: Color
)

@Composable
private fun SiriusAiAnalysisRow(row: SiriusAiAnalysisRowData) {
    val premiumText = siriusPremiumText()
    val premiumMuted = siriusPremiumMuted()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(row.color.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = row.icon,
                contentDescription = null,
                tint = row.color,
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = row.title,
                color = premiumText,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = row.description,
                color = premiumMuted,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(Modifier.width(10.dp))

        Text(
            text = row.badge,
            color = row.color,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(row.color.copy(alpha = 0.14f))
                .padding(horizontal = 12.dp, vertical = 7.dp)
        )
    }
}

@Composable
private fun SiriusAiSectionTitle(
    icon: ImageVector,
    title: String
) {
    val premiumText = siriusPremiumText()

    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(Color(0xFF3F6BFF).copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color(0xFF7CA7FF),
                modifier = Modifier.size(21.dp)
            )
        }

        Spacer(Modifier.width(12.dp))

        Text(
            text = title,
            color = premiumText,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

private fun siriusScoreColor(score: Int): Color {
    return when {
        score >= 75 -> Color(0xFF42D982)
        score >= 50 -> Color(0xFFFFB020)
        else -> Color(0xFFFF4D5E)
    }
}

private fun siriusScoreLabel(score: Int): String {
    return when {
        score >= 75 -> "Yüksek"
        score >= 50 -> "Orta"
        else -> "Düşük"
    }
}

private fun siriusMetricColor(level: SiriusAiMetricLevel?): Color {
    return when (level) {
        SiriusAiMetricLevel.HIGH -> Color(0xFF42D982)
        SiriusAiMetricLevel.MEDIUM -> Color(0xFFFFB020)
        SiriusAiMetricLevel.LOW -> Color(0xFFFF4D5E)
        null -> Color(0xFF6C7CFF)
    }
}

private fun SiriusAiMetric.levelLabel(): String {
    return when (level) {
        SiriusAiMetricLevel.HIGH -> "Yüksek"
        SiriusAiMetricLevel.MEDIUM -> "Orta"
        SiriusAiMetricLevel.LOW -> "Düşük"
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SourcePickerBottomSheet(
    article: Article,
    sourceLinks: List<ArticleSourceLink>,
    onDismiss: () -> Unit,
    onOpenSource: (ArticleSourceLink) -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = "Kaynak Seç",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (sourceLinks.size > 1) {
                    "${sourceLinks.size} kaynakta bağlantı bulundu"
                } else {
                    article.displaySource
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(16.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                sourceLinks.forEach { source ->
                    ListItem(
                        headlineContent = {
                            Text(
                                text = source.displayName,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        supportingContent = {
                            Text(
                                text = hostLabel(source.sourceUrl),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingContent = {
                            Surface(
                                modifier = Modifier.size(40.dp),
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Newspaper,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        },
                        trailingContent = {
                            Icon(Icons.Default.OpenInBrowser, contentDescription = null)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onOpenSource(source) }
                    )
                }
            }
        }
    }
}

private fun hostLabel(url: String?): String {
    if (url.isNullOrBlank()) return ""
    return runCatching {
        Uri.parse(url).host?.removePrefix("www.") ?: url
    }.getOrDefault(url)
}

@Composable
private fun DetailBottomBar(
    likeCount: Int,
    commentCount: Int,
    onLikeClick: () -> Unit,
    onCommentClick: () -> Unit,
    onShareClick: () -> Unit
) {
    Surface(
        tonalElevation = 8.dp,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomBarAction(
                icon = Icons.Outlined.ThumbUp,
                count = likeCount,
                onClick = onLikeClick
            )
            BottomBarAction(
                icon = Icons.AutoMirrored.Outlined.Comment,
                count = commentCount,
                onClick = onCommentClick
            )
            BottomBarAction(
                icon = Icons.Outlined.Share,
                count = null,
                onClick = onShareClick
            )
        }
    }
}

@Composable
private fun BottomBarAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    count: Int?,
    onClick: () -> Unit
) {
    TextButton(onClick = onClick) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = null)
            count?.let {
                Text(
                    text = formatCount(it),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

private fun formatCount(count: Int): String {
    return when {
        count >= 1000000 -> "${count / 1000000}M"
        count >= 1000 -> "${count / 1000}K"
        else -> count.toString()
    }
}

@Composable
fun FlowRow(
    modifier: Modifier = Modifier,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    content: @Composable () -> Unit
) {
    Layout(
        content = content,
        modifier = modifier
    ) { measurables, constraints ->
        val hGapPx = 8.dp.roundToPx()
        val vGapPx = 8.dp.roundToPx()
        
        val rows = mutableListOf<List<androidx.compose.ui.layout.Placeable>>()
        val rowWidths = mutableListOf<Int>()
        val rowHeights = mutableListOf<Int>()
        
        var row = mutableListOf<androidx.compose.ui.layout.Placeable>()
        var rowWidth = 0
        var rowHeight = 0
        
        measurables.forEach { measurable ->
            val placeable = measurable.measure(constraints)
            
            if (rowWidth + placeable.width + (if (row.isEmpty()) 0 else hGapPx) > constraints.maxWidth) {
                rows.add(row)
                rowWidths.add(rowWidth)
                rowHeights.add(rowHeight)
                row = mutableListOf()
                rowWidth = 0
                rowHeight = 0
            }
            
            row.add(placeable)
            rowWidth += placeable.width + if (row.size > 1) hGapPx else 0
            rowHeight = maxOf(rowHeight, placeable.height)
        }
        
        if (row.isNotEmpty()) {
            rows.add(row)
            rowWidths.add(rowWidth)
            rowHeights.add(rowHeight)
        }
        
        val height = rowHeights.sum() + (rows.size - 1).coerceAtLeast(0) * vGapPx
        
        layout(constraints.maxWidth, height) {
            var y = 0
            rows.forEachIndexed { rowIndex, rowPlaceables ->
                var x = when (horizontalArrangement) {
                    Arrangement.Start -> 0
                    Arrangement.End -> constraints.maxWidth - rowWidths[rowIndex]
                    Arrangement.Center -> (constraints.maxWidth - rowWidths[rowIndex]) / 2
                    else -> 0
                }
                
                rowPlaceables.forEach { placeable ->
                    placeable.placeRelative(x, y)
                    x += placeable.width + hGapPx
                }
                
                y += rowHeights[rowIndex] + vGapPx
            }
        }
    }
}
