package com.mohannedabuhassira.bookmarkme.features.share

import com.mohannedabuhassira.bookmarkme.core.model.Site
import com.mohannedabuhassira.bookmarkme.core.network.UrlMetadata
import com.mohannedabuhassira.bookmarkme.core.network.UrlMetadataFetcher
import com.mohannedabuhassira.bookmarkme.core.storage.entity.BookmarkEntity
import com.mohannedabuhassira.bookmarkme.core.storage.entity.SiteEntity
import com.mohannedabuhassira.bookmarkme.core.storage.repository.BookmarkRepository
import com.mohannedabuhassira.bookmarkme.features.share.retry.PreviewRetries
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import javax.inject.Inject
import javax.inject.Singleton

sealed interface SaveResult {
    data class Saved(val bookmark: BookmarkEntity, val siteName: String) : SaveResult
    data object NoLink : SaveResult
}

/** What to tell the user after a save. */
val SaveResult.message: String
    get() = when (this) {
        is SaveResult.Saved -> "Saved a link from $siteName"
        SaveResult.NoLink -> "No link found to save"
    }

/** Saves the first link in some text as a bookmark, with its page's metadata. */
@Singleton
class BookmarkSaver @Inject constructor(
    private val fetcher: UrlMetadataFetcher,
    private val repository: BookmarkRepository,
    private val siteColorExtractor: SiteColorExtractor,
    private val previewRetries: PreviewRetries
) {
    suspend fun save(text: String): SaveResult = withContext(Dispatchers.IO) {
        val link = Links.firstIn(text) ?: return@withContext SaveResult.NoLink

        val metadata = fetcher.fetchMetadata(link)
        val site = saveSite(metadata)
        val bookmark = bookmarkOf(metadata)
        val id = repository.addBookmark(bookmark)
        if (bookmark.needsPreview) {
            previewRetries.schedule()
        }
        SaveResult.Saved(bookmark.copy(id = id), site.name)
    }

    /** Fetches the previews that couldn't be fetched when saved. True when none is missing any more. */
    suspend fun retryMissingPreviews(): Boolean = withContext(Dispatchers.IO) {
        repository.getBookmarksNeedingPreview()
            .map { saved -> retryPreview(saved) }
            .all { it }
    }

    private suspend fun retryPreview(saved: BookmarkEntity): Boolean {
        val link = saved.url.toHttpUrlOrNull() ?: return true
        val metadata = fetcher.fetchMetadata(link)
        val bookmark = bookmarkOf(metadata)
        if (bookmark.needsPreview) {
            return false
        }

        saveSite(metadata)
        repository.updateBookmark(bookmark.copy(id = saved.id, createdAt = saved.createdAt))
        return true
    }

    /** A page without a title wasn't fetched, as every page the fetcher gets has one. */
    private fun bookmarkOf(metadata: UrlMetadata) = BookmarkEntity(
        url = metadata.url,
        title = metadata.title ?: metadata.url,
        domain = metadata.domain,
        thumbnailUrl = metadata.previewImageUrl,
        description = metadata.description,
        needsPreview = metadata.title == null
    )

    /**
     * Saves the site the first time one of its links is saved, with its brand color. Later saves
     * rename it when the page gives the site's name.
     */
    private suspend fun saveSite(metadata: UrlMetadata): SiteEntity {
        val saved = repository.getSite(metadata.domain)
        val name = metadata.siteName ?: saved?.name ?: metadata.siteNameFromDomain
        if (saved != null) {
            if (saved.name == name) {
                return saved
            }

            val renamed = saved.copy(name = name)
            repository.saveSite(renamed)
            return renamed
        }

        val site = Site(metadata.domain, name, Site.DEFAULT_BRAND_COLOR_HEX)
        val entity = SiteEntity(site.domain, site.name, siteColorExtractor.brandColorHex(site))
        repository.saveSite(entity)
        return entity
    }
}
