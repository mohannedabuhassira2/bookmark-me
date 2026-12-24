package com.mohannedabuhassira.bookmarkme.core.data.save

import com.mohannedabuhassira.bookmarkme.core.data.Links
import com.mohannedabuhassira.bookmarkme.core.data.retry.PreviewRetries
import com.mohannedabuhassira.bookmarkme.core.model.Site
import com.mohannedabuhassira.bookmarkme.core.network.UrlMetadata
import com.mohannedabuhassira.bookmarkme.core.network.UrlMetadataFetcher
import com.mohannedabuhassira.bookmarkme.core.storage.entity.BookmarkEntity
import com.mohannedabuhassira.bookmarkme.core.storage.entity.SiteEntity
import com.mohannedabuhassira.bookmarkme.core.storage.repository.BookmarkRepository
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/** Saves the first link in some text as a bookmark, with its page's metadata. */
@Singleton
class BookmarkSaver @Inject internal constructor(
    private val fetcher: UrlMetadataFetcher,
    private val repository: BookmarkRepository,
    private val siteColorExtractor: SiteColorExtractor,
    private val previewRetries: PreviewRetries
) {
    suspend fun save(text: String): SaveResult {
        val link = Links.firstIn(text)
        if (link == null) {
            Timber.d("No link to save in the text")
            return SaveResult.NoLink
        }

        val metadata = fetcher.fetchMetadata(link)
        val site = saveSite(metadata)
        val bookmark = bookmarkOf(metadata)
        val id = repository.addBookmark(bookmark)
        Timber.d("Saved %s from %s", link, site.name)
        if (bookmark.needsPreview) {
            Timber.w("Couldn't read a page from %s, retrying its preview later", metadata.domain)
            previewRetries.schedule()
        }
        return SaveResult.Saved(bookmark.copy(id = id), site.name)
    }

    suspend fun retryMissingPreviews(): Boolean {
        val missing = repository.getBookmarksNeedingPreview()
        val fetched = missing.count { saved -> retryPreview(saved) }
        Timber.d("Fetched %d of %d missing previews", fetched, missing.size)
        return fetched == missing.size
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
