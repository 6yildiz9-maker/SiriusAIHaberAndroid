package com.example.siriusaihaber.data.local

import androidx.room.TypeConverter
import com.example.siriusaihaber.data.models.ArticleSourceLink
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.Date

class Converters {
    @TypeConverter
    fun fromTimestamp(value: Long?): Date? {
        return value?.let { Date(it) }
    }

    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? {
        return date?.time
    }

    @TypeConverter
    fun fromStringList(value: String?): List<String> {
        if (value == null) return emptyList()
        return try {
            Json.decodeFromString<List<String>>(value)
        } catch (e: Exception) {
            emptyList()
        }
    }

    @TypeConverter
    fun fromListString(list: List<String>): String {
        return Json.encodeToString(list)
    }

    @TypeConverter
    fun fromSourceLinks(value: String?): List<ArticleSourceLink> {
        if (value == null) return emptyList()
        return try {
            Json.decodeFromString<List<ArticleSourceLink>>(value)
        } catch (e: Exception) {
            emptyList()
        }
    }

    @TypeConverter
    fun sourceLinksToString(list: List<ArticleSourceLink>): String {
        return Json.encodeToString(list)
    }
}
