package com.example.siriusaihaber.data.repository

import android.util.Log
import com.example.siriusaihaber.data.models.Article
import com.example.siriusaihaber.data.remote.SupabaseService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

class HaberRepository {

    private val supabaseService = SupabaseService()

    init {
        Log.d(TAG, "🚀 Supabase Service başlatıldı")
    }

    /**
     * Supabase SDK kullanarak haberleri çeken akış.
     */
    fun getArticlesFlow(): Flow<List<Article>> = flow {
        try {
            Log.d(TAG, "📡 Supabase'den veriler isteniyor...")

            val result = supabaseService.getAllArticles()

            if (result.isSuccess) {
                val articles = result.getOrNull() ?: emptyList()
                Log.d(TAG, "✅ Veri başarıyla çekildi. Haber sayısı: ${articles.size}")
                emit(articles)
            } else {
                val error = result.exceptionOrNull()
                Log.e(TAG, "❌ Supabase Hatası", error)
                emit(emptyList())
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ API Bağlantı Hatası", e)
            if (e.message?.contains("Unable to resolve host") == true) {
                Log.e(TAG, "🌐 İnternet bağlantısı yok veya DNS sorunu var!")
            }
            emit(emptyList())
        }
    }.flowOn(Dispatchers.IO)

    companion object {
        private const val TAG = "SIRIUS_LOG"
    }
}
