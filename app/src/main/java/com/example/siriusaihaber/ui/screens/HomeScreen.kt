package com.example.siriusaihaber.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import com.example.siriusaihaber.R
import com.example.siriusaihaber.data.local.SettingsManager
import com.example.siriusaihaber.ui.components.*
import com.example.siriusaihaber.ui.viewmodel.HaberViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HaberViewModel,
    onNewsClick: (String) -> Unit,
    onSearchClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    val listState = rememberLazyListState()

    val articles by viewModel.articles.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val selectedSourceHome by viewModel.selectedSourceHome.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val isOnline by viewModel.isOnline.collectAsState()
    val error by viewModel.error.collectAsState()
    val notificationsEnabled by viewModel.notificationsEnabled.collectAsState()
    val notificationHistory by viewModel.notificationHistory.collectAsState()
    val unreadNotificationCount by viewModel.unreadNotificationCount.collectAsState()
    val notificationSource by viewModel.notificationSource.collectAsState()
    val notificationCategory by viewModel.notificationCategory.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var showNotificationsSheet by remember { mutableStateOf(false) }
    val premiumBase = siriusPremiumBase()
    val premiumHigh = siriusPremiumHigh()
    val premiumText = siriusPremiumText()
    val premiumMuted = siriusPremiumMuted()
    val premiumWeakOverlay = siriusPremiumWeakOverlay()

    // Sonsuz Kaydırma Mantığı
    val shouldLoadMore = remember {
        derivedStateOf {
            val lastVisibleItem = listState.layoutInfo.visibleItemsInfo.lastOrNull()
            lastVisibleItem?.index != null && lastVisibleItem.index >= articles.size - 3
        }
    }

    LaunchedEffect(shouldLoadMore.value) {
        if (shouldLoadMore.value && !isLoading && articles.isNotEmpty()) {
            viewModel.loadArticles()
        }
    }

    // Hata mesajı takibi
    LaunchedEffect(error) {
        error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    val heroArticle = articles.firstOrNull()
    val remainingArticles = if (articles.isNotEmpty()) articles.drop(1) else emptyList()
    val previewNotificationItems = remember(articles, notificationSource, notificationCategory) {
        articles.filter { article ->
            val sourceMatches = notificationSource == SettingsManager.ALL_SOURCES ||
                article.displaySource == notificationSource
            val categoryMatches = notificationCategory == SettingsManager.ALL_CATEGORIES ||
                article.category == notificationCategory
            sourceMatches && categoryMatches
        }.take(5)
    }

    LaunchedEffect(showNotificationsSheet, notificationHistory) {
        if (showNotificationsSheet) {
            viewModel.markNotificationsSeen(notificationHistory.map { it.articleId })
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SiriusLogoMark(size = 38.dp)
                        Column {
                            Text(
                                text = "Sirius AI Haber",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = premiumText,
                                maxLines = 1
                            )
                            Text(
                                text = if (isOnline) "Akıllı haber akışı" else "Çevrimdışı mod",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isOnline) {
                                    premiumMuted
                                } else {
                                    Color(0xFFFFB020)
                                },
                                maxLines = 1
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onSearchClick) {
                        Icon(Icons.Default.Search, contentDescription = stringResource(R.string.search_description))
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.refreshHaberler() }) {
                        Icon(Icons.Default.Refresh, contentDescription = stringResource(R.string.refresh))
                    }
                    IconButton(onClick = { showNotificationsSheet = true }) {
                        BadgedBox(
                            badge = {
                                if (notificationsEnabled && unreadNotificationCount > 0) {
                                    Badge { Text(unreadNotificationCount.toString()) }
                                }
                            }
                        ) {
                            Icon(Icons.Default.Notifications, contentDescription = stringResource(R.string.notifications_description))
                        }
                    }
                    IconButton(onClick = onSettingsClick) {
                        Icon(Icons.Default.Settings, contentDescription = stringResource(R.string.settings_description))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = premiumBase,
                    scrolledContainerColor = premiumBase,
                    titleContentColor = premiumText,
                    navigationIconContentColor = premiumText,
                    actionIconContentColor = premiumText
                )
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                state = listState,
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                // 1. Kategori Sekmeleri
                item {
                    CategoryTabs(
                        categories = categories,
                        selectedCategory = selectedCategory,
                        onCategorySelected = { viewModel.selectCategory(it) }
                    )
                }

                if (!isOnline) {
                    item {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CloudOff,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onErrorContainer
                                )
                                Text(
                                    text = "İnternet bağlantısı yok. Kayıtlı haberler gösteriliyor.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    }
                }

                // Kaynak Filtreleri (Chips)
                item {
                    val sources by viewModel.sources.collectAsState()
                    
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp, bottom = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp)
                    ) {
                        items(sources) { source ->
                            FilterChip(
                                selected = selectedSourceHome == source,
                                onClick = { viewModel.selectSourceHome(source) },
                                label = { 
                                    Text(
                                        source,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = if (selectedSourceHome == source) FontWeight.Bold else FontWeight.Medium
                                        )
                                    ) 
                                },
                                shape = RoundedCornerShape(8.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = premiumBase,
                                    selectedLabelColor = premiumText,
                                    containerColor = premiumHigh,
                                    labelColor = premiumMuted
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selectedSourceHome == source,
                                    borderColor = Color.Transparent,
                                    selectedBorderColor = premiumWeakOverlay
                                )
                            )
                        }
                    }
                }

                // 2. Öne Çıkan Haber
                heroArticle?.let { article ->
                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                        HeroNewsCard(
                            article = article,
                            onClick = { onNewsClick(article.id?.toString() ?: "") },
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }

                // 3. Son Dakika Başlığı
                if (remainingArticles.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(32.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Text(
                                text = stringResource(R.string.breaking_news),
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.ExtraBold
                                )
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }

                // 4. Haber Listesi
                itemsIndexed(
                    items = remainingArticles,
                    key = { _, article -> article.id ?: article.sourceUrl ?: article.hashCode() }
                ) { index, article ->
                    CompactNewsCard(
                        article = article,
                        onClick = { onNewsClick(article.id?.toString() ?: "") },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                    if ((index + 1) % 5 == 0) {
                        AdMobNativeAd(
                            adUnitId = AdUnits.CONTENT_NATIVE,
                            slotKey = "home_feed_native_$index",
                            fallbackText = "Sirius AI Haber'i ücretsiz tutan sponsor alanı hazırlanıyor.",
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                        )
                    }
                }

                // Boş Durum ve Yeniden Dene Butonu
                if (articles.isEmpty() && !isLoading) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillParentMaxSize()
                                .padding(paddingValues = PaddingValues(bottom = 100.dp, top = 64.dp)),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = stringResource(R.string.no_news_found),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = { viewModel.refreshHaberler() },
                                shape = MaterialTheme.shapes.medium
                            ) {
                                Text("Haberleri Yükle")
                            }
                        }
                    }
                }
            }

            // Yükleme Göstergesi
            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }
    }

    if (showNotificationsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showNotificationsSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Bildirimler",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    AssistChip(
                        onClick = { viewModel.updateNotifications(!notificationsEnabled) },
                        label = { Text(if (notificationsEnabled) "Açık" else "Kapalı") },
                        leadingIcon = {
                            SiriusLogoMark(size = 18.dp)
                        }
                    )
                }

                val filterSummary = listOf(notificationSource, notificationCategory)
                    .filterNot { it == SettingsManager.ALL_SOURCES || it == SettingsManager.ALL_CATEGORIES }
                    .joinToString(" • ")
                    .ifBlank { "Tüm kaynaklar ve kategoriler" }

                Text(
                    text = filterSummary,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (!notificationsEnabled) {
                    Text(
                        text = "Bildirimler kapalı. Açtığında seçtiğin kaynak ve kategoriye göre haberleri burada göreceksin.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else if (notificationHistory.isEmpty() && previewNotificationItems.isEmpty()) {
                    Text(
                        text = "Henüz bildirim geçmişi yok. Seçtiğin ayarlara uygun haber geldiğinde burada görünecek.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    notificationHistory.forEach { notification ->
                        ListItem(
                            headlineContent = {
                                Text(
                                    text = notification.title,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            supportingContent = {
                                Text(
                                    text = "${notification.source} • ${notification.category}",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            leadingContent = {
                                SiriusLogoMark(size = 34.dp)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showNotificationsSheet = false
                                    onNewsClick(notification.articleId)
                                }
                        )
                    }
                    if (notificationHistory.isEmpty()) {
                        previewNotificationItems.forEach { article ->
                            ListItem(
                                headlineContent = {
                                    Text(
                                        text = article.title ?: "Başlıksız haber",
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                supportingContent = {
                                    Text(
                                        text = "${article.displaySource} • ${article.timeAgo}",
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                leadingContent = { SiriusLogoMark(size = 34.dp) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        article.id?.let {
                                            viewModel.addNotificationHistory(article)
                                            showNotificationsSheet = false
                                            onNewsClick(it.toString())
                                        }
                                    }
                            )
                        }
                    }
                }

                OutlinedButton(
                    onClick = {
                        showNotificationsSheet = false
                        onSettingsClick()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Icon(Icons.Default.Settings, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Bildirim Ayarları")
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}
