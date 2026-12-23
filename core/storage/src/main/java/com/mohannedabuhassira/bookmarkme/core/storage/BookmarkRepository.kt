package com.mohannedabuhassira.bookmarkme.core.storage

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Database(entities = [BookmarkEntity::class, SiteEntity::class], version = 13, exportSchema = false)
abstract class BookmarkDatabase : RoomDatabase() {
    abstract fun bookmarkDao(): BookmarkDao

    companion object {
        /** Bookmarks saved without a preview have their URL as their title. */
        private val MIGRATION_12_13 = object : Migration(12, 13) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE bookmarks ADD COLUMN needsPreview INTEGER NOT NULL DEFAULT 0")
                db.execSQL("UPDATE bookmarks SET needsPreview = 1 WHERE title = url")
            }
        }

        @Volatile
        private var INSTANCE: BookmarkDatabase? = null

        fun getDatabase(context: Context): BookmarkDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BookmarkDatabase::class.java,
                    "bookmark_me_db"
                )
                    .addMigrations(MIGRATION_12_13)
                    .fallbackToDestructiveMigration(true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

class BookmarkRepository(private val dao: BookmarkDao) {
    fun getAllBookmarks(): Flow<List<BookmarkEntity>> = dao.getAllBookmarks()
    fun searchBookmarks(query: String): Flow<List<BookmarkEntity>> = dao.searchBookmarks(query)

    suspend fun getBookmarksNeedingPreview(): List<BookmarkEntity> = dao.getBookmarksNeedingPreview()
    suspend fun addBookmark(bookmark: BookmarkEntity): Long = dao.insertBookmark(bookmark)
    suspend fun updateBookmark(bookmark: BookmarkEntity) = dao.updateBookmark(bookmark)
    suspend fun deleteBookmark(id: Long) = dao.deleteBookmarkById(id)
    suspend fun deleteBookmarks(urls: List<String>): Int = dao.deleteBookmarksByUrl(urls)

    fun getAllSites(): Flow<List<SiteEntity>> = dao.getAllSites()
    suspend fun getSite(domain: String): SiteEntity? = dao.getSite(domain)
    suspend fun saveSite(site: SiteEntity) = dao.insertSite(site)
}
