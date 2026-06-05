package com.example.siriusaihaber.data.local.dao

import androidx.room.*
import com.example.siriusaihaber.data.local.entities.BookmarkEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BookmarkDao {
    @Query("SELECT * FROM bookmarks ORDER BY bookmarkedAt DESC")
    fun getAllBookmarks(): Flow<List<BookmarkEntity>>

    @Query("SELECT id FROM bookmarks")
    fun getBookmarkedIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity)

    @Delete
    suspend fun deleteBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE id = :newsId")
    suspend fun deleteBookmarkById(newsId: String)

    @Query("SELECT EXISTS(SELECT 1 FROM bookmarks WHERE id = :newsId)")
    suspend fun isBookmarked(newsId: String): Boolean
}
