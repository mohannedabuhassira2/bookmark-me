package com.mohannedabuhassira.bookmarkme.core.storage.di

import android.content.Context
import com.mohannedabuhassira.bookmarkme.core.storage.BookmarkDao
import com.mohannedabuhassira.bookmarkme.core.storage.BookmarkDatabase
import com.mohannedabuhassira.bookmarkme.core.storage.BookmarkRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object StorageModule {
    @Provides
    @Singleton
    fun provideBookmarkDatabase(
        @ApplicationContext context: Context
    ): BookmarkDatabase {
        return BookmarkDatabase.getDatabase(context)
    }

    @Provides
    @Singleton
    fun provideBookmarkDao(
        database: BookmarkDatabase
    ): BookmarkDao {
        return database.bookmarkDao()
    }

    @Provides
    @Singleton
    fun provideBookmarkRepository(
        dao: BookmarkDao
    ): BookmarkRepository {
        return BookmarkRepository(dao)
    }
}
