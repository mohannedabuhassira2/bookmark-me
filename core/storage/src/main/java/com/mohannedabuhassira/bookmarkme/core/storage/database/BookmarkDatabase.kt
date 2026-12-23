package com.mohannedabuhassira.bookmarkme.core.storage.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.mohannedabuhassira.bookmarkme.core.storage.dao.BookmarkDao
import com.mohannedabuhassira.bookmarkme.core.storage.entity.BookmarkEntity
import com.mohannedabuhassira.bookmarkme.core.storage.entity.SiteEntity

@Database(entities = [BookmarkEntity::class, SiteEntity::class], version = 13, exportSchema = false)
internal abstract class BookmarkDatabase : RoomDatabase() {
    abstract fun bookmarkDao(): BookmarkDao

    companion object {
        const val NAME = "bookmark_me_db"
    }
}
