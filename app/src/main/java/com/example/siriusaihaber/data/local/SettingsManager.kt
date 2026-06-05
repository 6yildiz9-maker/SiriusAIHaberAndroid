package com.example.siriusaihaber.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsManager(private val context: Context) {

    private val dataStore = context.dataStore

    companion object {
        val DARK_MODE_KEY = booleanPreferencesKey("dark_mode")
        val NOTIFICATIONS_KEY = booleanPreferencesKey("notifications")
        val AUTO_PLAY_KEY = booleanPreferencesKey("auto_play")
        val RECENT_SEARCHES_KEY = stringPreferencesKey("recent_searches")
        val READ_ARTICLES_KEY = stringPreferencesKey("read_articles")
        val SHARED_COUNT_KEY = intPreferencesKey("shared_count")
        val SEEN_NOTIFICATION_IDS_KEY = stringPreferencesKey("seen_notification_ids")
        val NOTIFICATION_INTERVAL_MINUTES_KEY = intPreferencesKey("notification_interval_minutes")
        val NOTIFICATION_SOURCE_KEY = stringPreferencesKey("notification_source")
        val NOTIFICATION_CATEGORY_KEY = stringPreferencesKey("notification_category")
        val LAST_NOTIFICATION_SENT_AT_KEY = androidx.datastore.preferences.core.longPreferencesKey("last_notification_sent_at")

        const val ALL_SOURCES = "Tüm kaynaklar"
        const val ALL_CATEGORIES = "Tüm kategoriler"
    }

    val recentSearchesFlow: Flow<List<String>> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            val searchesString = preferences[RECENT_SEARCHES_KEY] ?: ""
            if (searchesString.isEmpty()) emptyList() else searchesString.split(",")
        }

    suspend fun saveRecentSearches(searches: List<String>) {
        dataStore.edit { preferences ->
            preferences[RECENT_SEARCHES_KEY] = searches.joinToString(",")
        }
    }

    val readArticleIdsFlow: Flow<Set<String>> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            val idsString = preferences[READ_ARTICLES_KEY] ?: ""
            if (idsString.isEmpty()) emptySet() else idsString.split(",").toSet()
        }

    val sharedCountFlow: Flow<Int> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[SHARED_COUNT_KEY] ?: 0
        }

    val seenNotificationIdsFlow: Flow<Set<String>> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            val idsString = preferences[SEEN_NOTIFICATION_IDS_KEY] ?: ""
            if (idsString.isEmpty()) emptySet() else idsString.split(",").toSet()
        }

    val notificationIntervalMinutesFlow: Flow<Int> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[NOTIFICATION_INTERVAL_MINUTES_KEY] ?: 180
        }

    val notificationSourceFlow: Flow<String> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[NOTIFICATION_SOURCE_KEY] ?: ALL_SOURCES
        }

    val notificationCategoryFlow: Flow<String> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[NOTIFICATION_CATEGORY_KEY] ?: ALL_CATEGORIES
        }

    val lastNotificationSentAtFlow: Flow<Long> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[LAST_NOTIFICATION_SENT_AT_KEY] ?: 0L
        }

    suspend fun markArticleRead(id: String) {
        dataStore.edit { preferences ->
            val current = preferences[READ_ARTICLES_KEY]
                ?.takeIf { it.isNotBlank() }
                ?.split(",")
                ?.toMutableSet()
                ?: mutableSetOf()
            current.add(id)
            preferences[READ_ARTICLES_KEY] = current.joinToString(",")
        }
    }

    suspend fun incrementSharedCount() {
        dataStore.edit { preferences ->
            preferences[SHARED_COUNT_KEY] = (preferences[SHARED_COUNT_KEY] ?: 0) + 1
        }
    }

    suspend fun markNotificationsSeen(ids: Collection<String>) {
        if (ids.isEmpty()) return

        dataStore.edit { preferences ->
            val current = preferences[SEEN_NOTIFICATION_IDS_KEY]
                ?.takeIf { it.isNotBlank() }
                ?.split(",")
                ?.toMutableSet()
                ?: mutableSetOf()
            current.addAll(ids)
            preferences[SEEN_NOTIFICATION_IDS_KEY] = current.take(200).joinToString(",")
        }
    }

    suspend fun setNotificationIntervalMinutes(minutes: Int) {
        dataStore.edit { preferences ->
            preferences[NOTIFICATION_INTERVAL_MINUTES_KEY] = minutes
        }
    }

    suspend fun setNotificationSource(source: String) {
        dataStore.edit { preferences ->
            preferences[NOTIFICATION_SOURCE_KEY] = source
        }
    }

    suspend fun setNotificationCategory(category: String) {
        dataStore.edit { preferences ->
            preferences[NOTIFICATION_CATEGORY_KEY] = category
        }
    }

    suspend fun setLastNotificationSentAt(timestamp: Long) {
        dataStore.edit { preferences ->
            preferences[LAST_NOTIFICATION_SENT_AT_KEY] = timestamp
        }
    }

    val darkModeFlow: Flow<Boolean> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[DARK_MODE_KEY] ?: false
        }

    val notificationsFlow: Flow<Boolean> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[NOTIFICATIONS_KEY] ?: true
        }

    val autoPlayFlow: Flow<Boolean> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[AUTO_PLAY_KEY] ?: true
        }

    suspend fun setDarkMode(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[DARK_MODE_KEY] = enabled
        }
    }

    suspend fun setNotifications(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[NOTIFICATIONS_KEY] = enabled
        }
    }

    suspend fun setAutoPlay(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[AUTO_PLAY_KEY] = enabled
        }
    }
}
