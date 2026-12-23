package com.mohannedabuhassira.bookmarkme.core.storage.repository

import com.mohannedabuhassira.bookmarkme.core.storage.dao.BookmarkDao
import com.mohannedabuhassira.bookmarkme.core.storage.entity.BookmarkEntity
import com.mohannedabuhassira.bookmarkme.core.storage.entity.SiteEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BookmarkRepository @Inject internal constructor(private val dao: BookmarkDao) {
    fun getAllBookmarks(): Flow<List<BookmarkEntity>> = dao.getAllBookmarks()
    suspend fun getBookmarksNeedingPreview(): List<BookmarkEntity> = dao.getBookmarksNeedingPreview()
    suspend fun addBookmark(bookmark: BookmarkEntity): Long = dao.insertBookmark(bookmark)
    suspend fun updateBookmark(bookmark: BookmarkEntity) = dao.updateBookmark(bookmark)
    suspend fun deleteBookmark(id: Long): Int = dao.deleteBookmarkById(id)
    suspend fun deleteBookmarks(urls: List<String>): Int = dao.deleteBookmarksByUrl(urls)

    fun getAllSites(): Flow<List<SiteEntity>> = dao.getAllSites()
    suspend fun getSite(domain: String): SiteEntity? = dao.getSite(domain)
    suspend fun saveSite(site: SiteEntity) = dao.insertSite(site)
}
