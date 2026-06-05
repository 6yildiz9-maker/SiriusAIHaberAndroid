package com.example.siriusaihaber.ui.viewmodel

import android.app.Application
import android.app.Activity
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.siriusaihaber.data.billing.BillingManager
import com.example.siriusaihaber.data.billing.SupportPackage
import com.example.siriusaihaber.data.local.AppDatabase
import com.example.siriusaihaber.data.local.SettingsManager
import com.example.siriusaihaber.data.local.dao.BookmarkDao
import com.example.siriusaihaber.data.local.entities.CachedArticleEntity
import com.example.siriusaihaber.data.local.entities.BookmarkEntity
import com.example.siriusaihaber.data.local.entities.NotificationHistoryEntity
import com.example.siriusaihaber.data.models.Article
import com.example.siriusaihaber.data.models.NewsCategoryNormalizer
import com.example.siriusaihaber.data.remote.SupabaseService
import com.example.siriusaihaber.util.ConnectivityManagerNetworkMonitor
import com.example.siriusaihaber.util.NewsNotificationWorker
import com.example.siriusaihaber.util.OpenGraphImageResolver
import com.example.siriusaihaber.util.SearchTopicSuggester
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Date
import kotlin.random.Random

class HaberViewModel(application: Application) : AndroidViewModel(application) {

    private val supabaseService = SupabaseService()
    private val bookmarkDao: BookmarkDao = AppDatabase.getDatabase(application).bookmarkDao()
    private val cachedArticleDao = AppDatabase.getDatabase(application).cachedArticleDao()
    private val notificationHistoryDao = AppDatabase.getDatabase(application).notificationHistoryDao()
    private val settingsManager = SettingsManager(application)
    private val billingManager = BillingManager(application, viewModelScope)
    private val networkMonitor = ConnectivityManagerNetworkMonitor(application)

    // Tüm haberler
    private val _articles = MutableStateFlow<List<Article>>(emptyList())
    val articles: StateFlow<List<Article>> = _articles.asStateFlow()

    // Alias for compatibility with legacy code
    val haberler: StateFlow<List<Article>> = _articles.asStateFlow()

    // Filtrelenmiş haberler (Arama sonuçları için)
    private val _searchResults = MutableStateFlow<List<Article>>(emptyList())
    val searchResults: StateFlow<List<Article>> = _searchResults.asStateFlow()

    private val _categoryArticles = MutableStateFlow<List<Article>>(emptyList())
    val categoryArticles: StateFlow<List<Article>> = _categoryArticles.asStateFlow()

    private val _isCategoryLoading = MutableStateFlow(false)
    val isCategoryLoading: StateFlow<Boolean> = _isCategoryLoading.asStateFlow()

    // Kategoriler
    private val _categories = MutableStateFlow<List<String>>(emptyList())
    val categories: StateFlow<List<String>> = _categories.asStateFlow()

    private val _categoryCounts = MutableStateFlow<Map<String, Int>>(emptyMap())
    val categoryCounts: StateFlow<Map<String, Int>> = _categoryCounts.asStateFlow()

    // Kaynaklar
    private val _sources = MutableStateFlow<List<String>>(listOf("Hepsi"))
    val sources: StateFlow<List<String>> = _sources.asStateFlow()

    // Seçili kategori
    private val _selectedCategory = MutableStateFlow(NewsCategoryNormalizer.ALL)
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    // Seçili kaynaklar (Ev ve Arama için ayrı)
    private val _selectedSourceHome = MutableStateFlow("Hepsi")
    val selectedSourceHome: StateFlow<String> = _selectedSourceHome.asStateFlow()

    private val _selectedSourceSearch = MutableStateFlow("Hepsi")
    val selectedSourceSearch: StateFlow<String> = _selectedSourceSearch.asStateFlow()

    // Arama geçmişi
    val recentSearches: StateFlow<List<String>> = settingsManager.recentSearchesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val readArticleIds: StateFlow<Set<String>> = settingsManager.readArticleIdsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val sharedCount: StateFlow<Int> = settingsManager.sharedCountFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val seenNotificationIds: StateFlow<Set<String>> = settingsManager.seenNotificationIdsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val notificationHistory: StateFlow<List<NotificationHistoryEntity>> = notificationHistoryDao.getLatest()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val unreadNotificationCount: StateFlow<Int> = notificationHistoryDao.unreadCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val notificationIntervalMinutes: StateFlow<Int> = settingsManager.notificationIntervalMinutesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 180)

    val notificationSource: StateFlow<String> = settingsManager.notificationSourceFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SettingsManager.ALL_SOURCES)

    val notificationCategory: StateFlow<String> = settingsManager.notificationCategoryFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SettingsManager.ALL_CATEGORIES)

    val billingUiState = billingManager.uiState
    val supportPackages = billingManager.supportPackages

    val isOnline: StateFlow<Boolean> = networkMonitor.isOnline
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    // Arama sorgusu
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Yükleniyor durumu
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // Hata durumu
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    // Ayarlar State
    val isDarkMode: StateFlow<Boolean> = settingsManager.darkModeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val notificationsEnabled: StateFlow<Boolean> = settingsManager.notificationsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val autoPlayEnabled: StateFlow<Boolean> = settingsManager.autoPlayFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    // Önbellek Boyutu
    private val _cacheSize = MutableStateFlow("0 MB")
    val cacheSize: StateFlow<String> = _cacheSize.asStateFlow()

    // Seçili haber detayı
    private val _selectedArticle = MutableStateFlow<Article?>(null)
    val selectedArticle: StateFlow<Article?> = _selectedArticle.asStateFlow()

    // İlgili haberler
    private val _relatedArticles = MutableStateFlow<List<Article>>(emptyList())
    val relatedArticles: StateFlow<List<Article>> = _relatedArticles.asStateFlow()

    // Sayfalandırma Ayarları
    private var currentOffset = 0
    private var isLastPage = false
    private val PAGE_SIZE = 20
    private val INITIAL_FEED_POOL_SIZE = 60
    private val MAX_CACHED_ARTICLES = 100
    private var refreshGeneration = 0

    // Yer imi haberleri (Room'dan)
    val bookmarkedNews: StateFlow<List<Article>> = bookmarkDao.getAllBookmarks()
        .map { entities ->
            entities.map { it.toArticle() }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarkedIds: StateFlow<Set<String>> = bookmarkDao.getBookmarkedIds()
        .map { it.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    init {
        loadArticles(reset = true)
        loadCategories()
        loadSources()
        updateCacheSize()
        viewModelScope.launch {
            syncNotificationWorker()
        }
    }

    fun updateCacheSize() {
        viewModelScope.launch {
            val sizeBytes = getDirSize(getApplication<Application>().cacheDir)
            _cacheSize.value = formatFileSize(sizeBytes)
        }
    }

    private fun getDirSize(dir: java.io.File): Long {
        var size: Long = 0
        dir.listFiles()?.forEach { file ->
            size += if (file.isDirectory) getDirSize(file) else file.length()
        }
        return size
    }

    private fun formatFileSize(size: Long): String {
        if (size <= 0) return "0 MB"
        val mb = size.toDouble() / (1024 * 1024)
        return if (mb < 1) "0.1 MB" else "${mb.toInt()} MB"
    }

    fun loadArticles(reset: Boolean = false) {
        if (_isLoading.value || (isLastPage && !reset)) return

        if (reset) {
            currentOffset = 0
            isLastPage = false
            refreshGeneration++
        }

        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            try {
                val currentSource = if (_selectedSourceHome.value == "Hepsi") null else _selectedSourceHome.value
                val requestSize = if (reset) INITIAL_FEED_POOL_SIZE else PAGE_SIZE

                val result = if (_selectedCategory.value == NewsCategoryNormalizer.ALL) {
                    supabaseService.getAllArticles(pageSize = requestSize, source = currentSource, offset = currentOffset)
                } else {
                    supabaseService.getArticlesByCategory(category = _selectedCategory.value, pageSize = requestSize, source = currentSource, offset = currentOffset)
                }

                result.onSuccess { newArticles ->
                    if (newArticles.isEmpty()) {
                        isLastPage = true
                    } else {
                        val sanitizedArticles = enrichMissingImages(sanitizeArticles(newArticles))

                        if (reset) {
                            _articles.value = diversifyInitialFeed(sanitizedArticles)
                        } else {
                            val existingIds = _articles.value.mapNotNull { it.id }.toSet()
                            _articles.value = _articles.value + sanitizedArticles.filter { article ->
                                article.id == null || article.id !in existingIds
                            }
                        }
                        cacheArticles(sanitizedArticles)
                        updateCategoryCounts()
                        
                        currentOffset += newArticles.size
                        if (newArticles.size < requestSize) isLastPage = true
                    }
                }.onFailure { error ->
                    _error.value = error.message ?: "Haberler yüklenirken hata oluştu"
                    if (reset) loadCachedArticles()
                }
                if (reset && _articles.value.isEmpty()) {
                    updateCategoryCounts()
                }
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun diversifyInitialFeed(articles: List<Article>): List<Article> {
        if (articles.size <= 1) return articles

        val readIds = readArticleIds.value
        val unread = articles.filter { article -> article.id?.toString() !in readIds }
        val read = articles.filter { article -> article.id?.toString() in readIds }
        val freshPool = unread.take(30)
        val highlightCount = minOf(PAGE_SIZE, freshPool.size)
        val highlighted = freshPool
            .shuffled(Random(System.currentTimeMillis() + refreshGeneration))
            .take(highlightCount)
        val highlightedIds = highlighted.mapNotNull { it.id }.toSet()
        val rest = unread.filter { article -> article.id == null || article.id !in highlightedIds }

        return (highlighted + rest + read)
            .distinctBy { it.id ?: it.sourceUrl ?: it.title ?: it.hashCode() }
    }

    private fun sanitizeArticles(articles: List<Article>): List<Article> {
        return articles
            .filter(::hasPublishableSummary)
            .map { article ->
                article.copy(category = NewsCategoryNormalizer.normalize(article.category))
            }
    }

    private fun hasPublishableSummary(article: Article): Boolean {
        val text = "${article.summaryShort.orEmpty()} ${article.summaryDetail.orEmpty()}".trim()
        if (text.length < 35) return false
        val normalized = text.lowercase()
        if ("ana içeriğe atla" in normalized || "takip et" in normalized) return false
        if ("&ndash;" in normalized || "&#" in normalized) return false
        if (Regex("""\.{3,}|…{2,}""").containsMatchIn(text)) return false
        return true
    }

    private suspend fun enrichMissingImages(
        articles: List<Article>,
        limit: Int = 10
    ): List<Article> = coroutineScope {
        if (articles.isEmpty()) return@coroutineScope articles

        val missingImageKeys = articles
            .filter { article -> article.imageUrl.isNullOrBlank() && !article.sourceUrl.isNullOrBlank() }
            .take(limit)
            .map { article -> article.id ?: article.sourceUrl ?: article.title }
            .toSet()

        if (missingImageKeys.isEmpty()) return@coroutineScope articles

        articles.map { article ->
            async {
                val key = article.id ?: article.sourceUrl ?: article.title
                if (key in missingImageKeys) {
                    val resolvedImage = OpenGraphImageResolver.resolve(article)
                    if (!resolvedImage.isNullOrBlank()) {
                        article.copy(imageUrl = resolvedImage)
                    } else {
                        article
                    }
                } else {
                    article
                }
            }
        }.awaitAll()
    }

    private suspend fun cacheArticles(articles: List<Article>) {
        cachedArticleDao.upsertAll(articles.map { CachedArticleEntity.fromArticle(it) })
        cachedArticleDao.deleteOlderThan(System.currentTimeMillis() - 1000L * 60 * 60 * 24 * 7)
        cachedArticleDao.deleteExcess(MAX_CACHED_ARTICLES)
    }

    private suspend fun loadCachedArticles() {
        val cached = cachedArticleDao.getLatest().map { it.toArticle() }
        if (cached.isNotEmpty()) {
            _articles.value = sanitizeArticles(cached)
            updateCategoryCounts()
            _error.value = "Bağlantı kurulamadı, kayıtlı haberler gösteriliyor"
        }
    }

    fun loadCategories() {
        viewModelScope.launch {
            supabaseService.getCategories()
                .onSuccess { categories ->
                    _categories.value = NewsCategoryNormalizer.cleanList(categories)
                }
                .onFailure {
                    _categories.value = listOf(NewsCategoryNormalizer.ALL) + NewsCategoryNormalizer.defaults
                }
        }
    }

    fun loadSources() {
        viewModelScope.launch {
            supabaseService.getSources()
                .onSuccess { sources ->
                    _sources.value = sources
                }
        }
    }

    private fun updateCategoryCounts() {
        _categoryCounts.value = _articles.value
            .groupingBy { NewsCategoryNormalizer.normalize(it.category) }
            .eachCount()
    }

    fun selectCategory(category: String) {
        if (_selectedCategory.value == category) return
        _selectedCategory.value = category
        loadArticles(reset = true)
    }

    fun loadCategoryArticles(category: String) {
        viewModelScope.launch {
            _isCategoryLoading.value = true
            _error.value = null

            val result = if (category == NewsCategoryNormalizer.ALL) {
                supabaseService.getAllArticles(pageSize = 50, offset = 0)
            } else {
                supabaseService.getArticlesByCategory(category = category, pageSize = 50, offset = 0)
            }

            result
                .onSuccess { _categoryArticles.value = enrichMissingImages(sanitizeArticles(it)) }
                .onFailure { _error.value = it.message ?: "Kategori haberleri yüklenirken hata oluştu" }

            _isCategoryLoading.value = false
        }
    }

    fun selectSourceHome(source: String) {
        if (_selectedSourceHome.value == source) return
        _selectedSourceHome.value = source
        loadArticles(reset = true)
    }

    fun selectSourceSearch(source: String) {
        if (_selectedSourceSearch.value == source) return
        _selectedSourceSearch.value = source
        if (_searchQuery.value.isNotEmpty()) {
            searchArticles(_searchQuery.value)
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun searchArticles(query: String) {
        _searchQuery.value = query
        if (query.isBlank()) {
            _searchResults.value = emptyList()
            return
        }

        // Arama geçmişine ekle
        addToRecentSearches(query)

        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            val currentSource = if (_selectedSourceSearch.value == "Hepsi") null else _selectedSourceSearch.value
            
            supabaseService.searchArticles(query, page = 0, pageSize = 50, source = currentSource)
                .onSuccess { articles ->
                    val remoteResults = enrichMissingImages(sanitizeArticles(articles))
                    val localSemanticResults = SearchTopicSuggester.semanticFilter(_articles.value, query)
                    _searchResults.value = (remoteResults + localSemanticResults)
                        .distinctBy { it.id ?: it.title ?: it.sourceUrl }
                        .take(50)
                }
                .onFailure { error ->
                    val localSemanticResults = SearchTopicSuggester.semanticFilter(_articles.value, query)
                    if (localSemanticResults.isNotEmpty()) {
                        _searchResults.value = localSemanticResults
                        _error.value = "Bağlantı kurulamadı, akıllı yerel arama sonuçları gösteriliyor"
                    } else {
                        _error.value = "Arama sırasında bir hata oluştu: ${error.localizedMessage}"
                    }
                }
            _isLoading.value = false
        }
    }

    fun selectArticle(article: Article) {
        val sanitized = sanitizeArticles(listOf(article)).firstOrNull() ?: return
        _selectedArticle.value = sanitized
        sanitized.id?.let { markArticleRead(it.toString()) }
        sanitized.clusterId?.let { clusterId ->
            loadRelatedArticles(clusterId, sanitized.id ?: 0)
        }
        val articleId = sanitized.id
        if (articleId != null && sanitized.summaryDetail.isNullOrBlank()) {
            loadArticleDetails(articleId)
        }
    }

    fun selectArticleById(id: Long) {
        val localArticle = listOf(
            _articles.value,
            _searchResults.value,
            _relatedArticles.value,
            bookmarkedNews.value
        ).asSequence()
            .flatMap { it.asSequence() }
            .firstOrNull { it.id == id }

        if (localArticle != null && !localArticle.summaryDetail.isNullOrBlank()) {
            selectArticle(localArticle)
            return
        }

        localArticle?.let {
            val sanitized = sanitizeArticles(listOf(it)).firstOrNull() ?: return@let
            _selectedArticle.value = sanitized
            sanitized.id?.let { id -> markArticleRead(id.toString()) }
            sanitized.clusterId?.let { clusterId -> loadRelatedArticles(clusterId, sanitized.id ?: 0) }
        }

        loadArticleDetails(id)
    }

    private fun loadArticleDetails(id: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            supabaseService.getArticleById(id)
                .onSuccess { detailed ->
                    val sanitized = enrichMissingImages(sanitizeArticles(listOf(detailed)), limit = 1).firstOrNull()
                        ?: return@onSuccess
                    _selectedArticle.value = sanitized
                    sanitized.id?.let { markArticleRead(it.toString()) }
                    sanitized.clusterId?.let { clusterId -> loadRelatedArticles(clusterId, sanitized.id ?: 0) }
                }
                .onFailure { _error.value = "Haber detayı yüklenemedi: ${it.localizedMessage}" }
            _isLoading.value = false
        }
    }

    private fun loadRelatedArticles(clusterId: String, excludeId: Long) {
        viewModelScope.launch {
            supabaseService.getRelatedArticles(clusterId, excludeId)
                .onSuccess { articles ->
                    _relatedArticles.value = enrichMissingImages(sanitizeArticles(articles), limit = 3)
                }
        }
    }

    fun clearSelectedArticle() {
        _selectedArticle.value = null
        _relatedArticles.value = emptyList()
    }

    fun toggleBookmark(article: Article) {
        viewModelScope.launch {
            val id = article.id?.toString() ?: return@launch
            val isBookmarked = bookmarkedIds.value.contains(id)
            if (isBookmarked) {
                bookmarkDao.deleteBookmarkById(id)
            } else {
                bookmarkDao.insertBookmark(article.toBookmarkEntity())
            }
        }
    }

    fun recordShare() {
        viewModelScope.launch {
            settingsManager.incrementSharedCount()
        }
    }

    private fun markArticleRead(id: String) {
        viewModelScope.launch {
            settingsManager.markArticleRead(id)
        }
    }

    private fun Article.toBookmarkEntity(): BookmarkEntity {
        return BookmarkEntity(
            id = id?.toString() ?: "",
            title = title ?: "",
            summary = summaryShort ?: "",
            content = summaryDetail ?: "",
            imageUrl = imageUrl ?: "",
            source = sourceName ?: "",
            author = "",
            categoryId = "",
            categoryName = category ?: "",
            categoryIcon = "",
            categoryColor = "",
            publishedAt = Date(),
            readTime = 0,
            tags = emptyList(),
            viewCount = 0
        )
    }

    private fun BookmarkEntity.toArticle(): Article {
        return Article(
            sequenceId = id.toLongOrNull(),
            title = title,
            category = categoryName,
            imageUrl = imageUrl,
            sourceName = source,
            summaryShort = summary,
            summaryDetail = content,
            clusterId = null
        )
    }

    fun refreshHaberler() {
        loadArticles(reset = true)
        loadSources()
    }

    fun clearCache(context: android.content.Context) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                val previousCacheSize = getDirSize(context.cacheDir)
                // Belleği sıfırla
                _articles.value = emptyList()
                _searchResults.value = emptyList()
                currentOffset = 0
                isLastPage = false
                
                // Fiziksel önbelleği temizle
                try {
                    context.cacheDir.deleteRecursively()
                } catch (e: Exception) {
                    e.printStackTrace()
                }

                // Verileri tazele (Suspend fonksiyonlar olduğu için sırayla çalışır)
                loadArticles(reset = true)
                loadSources()
                loadCategories()
                
                updateCacheSize()
                android.widget.Toast.makeText(
                    context,
                    "Önbellek temizlendi, yaklaşık ${formatFileSize(previousCacheSize)} alan kazanıldı",
                    android.widget.Toast.LENGTH_SHORT
                ).show()
            } catch (e: Exception) {
                _error.value = "Temizleme sırasında hata: ${e.localizedMessage}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            settingsManager.setDarkMode(enabled)
        }
    }

    fun updateNotifications(enabled: Boolean) {
        viewModelScope.launch {
            settingsManager.setNotifications(enabled)
            syncNotificationWorker(enabled = enabled)
        }
    }

    fun updateNotificationInterval(minutes: Int) {
        viewModelScope.launch {
            settingsManager.setNotificationIntervalMinutes(minutes)
            syncNotificationWorker(intervalMinutes = minutes)
        }
    }

    fun updateNotificationSource(source: String) {
        viewModelScope.launch {
            settingsManager.setNotificationSource(source)
            syncNotificationWorker()
        }
    }

    fun updateNotificationCategory(category: String) {
        viewModelScope.launch {
            settingsManager.setNotificationCategory(category)
            syncNotificationWorker()
        }
    }

    fun markNotificationsSeen(ids: Collection<String>) {
        viewModelScope.launch {
            settingsManager.markNotificationsSeen(ids)
            notificationHistoryDao.markRead(ids)
        }
    }

    fun addNotificationHistory(article: Article) {
        viewModelScope.launch {
            val id = article.id?.toString() ?: return@launch
            notificationHistoryDao.upsert(
                NotificationHistoryEntity(
                    articleId = id,
                    title = article.title ?: "Sirius Haber",
                    source = article.displaySource,
                    category = article.category ?: NewsCategoryNormalizer.GENERAL,
                    createdAt = article.createdAt
                )
            )
            notificationHistoryDao.deleteOlderThan(System.currentTimeMillis() - 1000L * 60 * 60 * 24 * 30)
        }
    }

    fun updateAutoPlay(enabled: Boolean) {
        viewModelScope.launch {
            settingsManager.setAutoPlay(enabled)
        }
    }

    private suspend fun syncNotificationWorker(
        enabled: Boolean = notificationsEnabled.value,
        intervalMinutes: Int = notificationIntervalMinutes.value
    ) {
        val context = getApplication<Application>()
        if (enabled) {
            NewsNotificationWorker.schedule(context, intervalMinutes)
        } else {
            NewsNotificationWorker.cancel(context)
        }
    }

    fun clearError() {
        _error.value = null
    }

    fun refreshSupportPackages() {
        billingManager.refreshProducts()
    }

    fun buySupportPackage(activity: Activity, supportPackage: SupportPackage) {
        billingManager.launchPurchase(activity, supportPackage)
    }

    override fun onCleared() {
        billingManager.destroy()
        super.onCleared()
    }

    private fun addToRecentSearches(query: String) {
        viewModelScope.launch {
            val current = recentSearches.value.toMutableList()
            current.remove(query)
            current.add(0, query)
            val updated = current.take(10)
            settingsManager.saveRecentSearches(updated)
        }
    }

    fun removeFromRecentSearches(query: String) {
        viewModelScope.launch {
            val updated = recentSearches.value.filter { it != query }
            settingsManager.saveRecentSearches(updated)
        }
    }
}
