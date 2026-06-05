package com.example.siriusaihaber.util

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.siriusaihaber.data.local.SettingsManager
import com.example.siriusaihaber.data.local.AppDatabase
import com.example.siriusaihaber.data.local.entities.NotificationHistoryEntity
import com.example.siriusaihaber.data.models.NewsCategoryNormalizer
import com.example.siriusaihaber.data.remote.SupabaseService
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

class NewsNotificationWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val settings = SettingsManager(applicationContext)
        val notificationsEnabled = settings.notificationsFlow.first()
        if (!notificationsEnabled) return Result.success()

        val notificationHelper = NotificationHelper(applicationContext)
        if (!notificationHelper.canPostNotifications()) return Result.success()

        val intervalMinutes = settings.notificationIntervalMinutesFlow.first()
        val lastSentAt = settings.lastNotificationSentAtFlow.first()
        val now = System.currentTimeMillis()
        val cooldownMillis = TimeUnit.MINUTES.toMillis(intervalMinutes.toLong())
        if (lastSentAt > 0 && now - lastSentAt < cooldownMillis) return Result.success()

        val selectedSource = settings.notificationSourceFlow.first()
        val selectedCategory = settings.notificationCategoryFlow.first()
        val seenIds = settings.seenNotificationIdsFlow.first()
        val sourceFilter = selectedSource.takeUnless { it == SettingsManager.ALL_SOURCES }
        val service = SupabaseService()

        val articlesResult = if (selectedCategory == SettingsManager.ALL_CATEGORIES) {
            service.getAllArticles(page = 0, pageSize = 20, source = sourceFilter)
        } else {
            service.getArticlesByCategory(
                category = selectedCategory,
                page = 0,
                pageSize = 20,
                source = sourceFilter
            )
        }

        val candidates = articlesResult.getOrNull()
            ?.map { it.copy(category = NewsCategoryNormalizer.normalize(it.category)) }
            ?.filter { article ->
                article.id?.toString()?.let { it !in seenIds } == true
            }
            .orEmpty()

        val article = candidates.firstOrNull()
            ?: return Result.success()
        val notificationArticles = candidates.take(3)
        val categorySummary = notificationArticles
            .groupingBy { it.category ?: NewsCategoryNormalizer.GENERAL }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .joinToString(", ") { (category, count) -> "$category: $count" }
        val notificationTitle = if (notificationArticles.size >= 3) {
            selectedCategory
                .takeUnless { it == SettingsManager.ALL_CATEGORIES }
                ?.let { "$it gündeminde ${notificationArticles.size} gelişme" }
                ?: "Gündemde ${notificationArticles.size} yeni haber"
        } else {
            article.title ?: "Sirius Haber"
        }
        val notificationMessage = if (notificationArticles.size >= 3) {
            val headlinePreview = notificationArticles.joinToString(" • ") { it.title ?: it.displaySource }
            "$categorySummary • $headlinePreview"
        } else {
            article.displaySummary.ifBlank { "${article.displaySource} • ${article.timeAgo}" }
        }

        val sent = notificationHelper.showNotification(
            title = notificationTitle,
            message = notificationMessage,
            articleId = article.id?.toString(),
            sourceUrl = article.readableSourceLinks.firstOrNull()?.sourceUrl
        )

        if (sent) {
            val sentIds = notificationArticles.mapNotNull { it.id?.toString() }
            if (sentIds.isNotEmpty()) {
                settings.markNotificationsSeen(sentIds)
            }
            val historyDao = AppDatabase.getDatabase(applicationContext).notificationHistoryDao()
            notificationArticles.forEach { sentArticle ->
                sentArticle.id?.toString()?.let { id ->
                    historyDao.upsert(
                        NotificationHistoryEntity(
                            articleId = id,
                            title = sentArticle.title ?: "Sirius Haber",
                            source = sentArticle.displaySource,
                            category = sentArticle.category ?: NewsCategoryNormalizer.GENERAL,
                            createdAt = sentArticle.createdAt
                        )
                    )
                }
            }
            settings.setLastNotificationSentAt(now)
        }

        return Result.success()
    }

    companion object {
        private const val WORK_NAME = "sirius_news_notifications"

        fun schedule(context: Context, intervalMinutes: Int) {
            val repeatMinutes = intervalMinutes.coerceAtLeast(15).toLong()
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
            val request = PeriodicWorkRequestBuilder<NewsNotificationWorker>(
                repeatMinutes,
                TimeUnit.MINUTES
            )
                .setConstraints(constraints)
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                request
            )
        }

        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        }
    }
}
