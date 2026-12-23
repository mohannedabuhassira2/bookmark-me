package com.mohannedabuhassira.bookmarkme.core.storage.di

import android.content.Context
import androidx.room.Room
import com.mohannedabuhassira.bookmarkme.core.storage.dao.BookmarkDao
import com.mohannedabuhassira.bookmarkme.core.storage.database.BookmarkDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object StorageModule {
    @Provides
    @Singleton
    fun provideBookmarkDatabase(@ApplicationContext context: Context): BookmarkDatabase =
        Room.databaseBuilder(context, BookmarkDatabase::class.java, BookmarkDatabase.NAME)
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()

    @Provides
    fun provideBookmarkDao(database: BookmarkDatabase): BookmarkDao = database.bookmarkDao()
}
