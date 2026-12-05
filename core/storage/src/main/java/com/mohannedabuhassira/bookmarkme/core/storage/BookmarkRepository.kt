package com.mohannedabuhassira.bookmarkme.core.storage

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Database(entities = [BookmarkEntity::class], version = 1, exportSchema = false)
abstract class BookmarkDatabase : RoomDatabase() {
    abstract fun bookmarkDao(): BookmarkDao

    companion object {
        @Volatile
        private var INSTANCE: BookmarkDatabase? = null

        fun getDatabase(context: Context): BookmarkDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BookmarkDatabase::class.java,
                    "bookmark_me_db"
                ).fallbackToDestructiveMigration(false).build()
                INSTANCE = instance
                instance
            }
        }
    }
}

class BookmarkRepository(private val dao: BookmarkDao) {
    fun getAllBookmarks(): Flow<List<BookmarkEntity>> = dao.getAllBookmarks()
    fun getFavoriteBookmarks(): Flow<List<BookmarkEntity>> = dao.getFavoriteBookmarks()
    fun searchBookmarks(query: String): Flow<List<BookmarkEntity>> = dao.searchBookmarks(query)

    suspend fun addBookmark(bookmark: BookmarkEntity): Long = dao.insertBookmark(bookmark)
    suspend fun deleteBookmark(id: Long) = dao.deleteBookmarkById(id)
    suspend fun toggleFavorite(id: Long, isFavorite: Boolean) = dao.updateFavoriteStatus(id, isFavorite)
}
