package com.mohannedabuhassira.bookmarkme.features.share

import com.mohannedabuhassira.bookmarkme.core.common.Site
import com.mohannedabuhassira.bookmarkme.core.common.UrlUtils
import com.mohannedabuhassira.bookmarkme.core.network.UrlMetadataFetcher
import com.mohannedabuhassira.bookmarkme.core.storage.BookmarkEntity
import com.mohannedabuhassira.bookmarkme.core.storage.BookmarkRepository
import com.mohannedabuhassira.bookmarkme.core.storage.SiteEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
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
    private val siteColorExtractor: SiteColorExtractor
) {
    suspend fun save(text: String): SaveResult = withContext(Dispatchers.IO) {
        val url = UrlUtils.extractUrl(text) ?: return@withContext SaveResult.NoLink

        val metadata = fetcher.fetchMetadata(url)
        val site = saveSite(metadata.domain, metadata.siteName)
        val bookmark = BookmarkEntity(
            url = url,
            title = metadata.title ?: url,
            domain = metadata.domain,
            thumbnailUrl = metadata.previewImageUrl,
            description = metadata.description
        )
        val id = repository.addBookmark(bookmark)
        SaveResult.Saved(bookmark.copy(id = id), site.name)
    }

    /**
     * Saves the site the first time one of its links is saved, with its brand color. Later saves
     * only replace a name made from the domain, or one that doesn't name the site.
     */
    private suspend fun saveSite(domain: String, publisher: String?): SiteEntity {
        val name = Site.nameOf(domain, publisher)
        val saved = repository.getSite(domain)
        if (saved != null) {
            val isNameReplaceable = saved.name == domain ||
                saved.name == Site.nameFromDomain(domain) ||
                !Site.namesSite(domain, saved.name)
            if (isNameReplaceable && saved.name != name) {
                val renamed = saved.copy(name = name)
                repository.saveSite(renamed)
                return renamed
            }
            return saved
        }

        val site = Site(domain, name, Site.DEFAULT_BRAND_COLOR_HEX)
        val entity = SiteEntity(site.domain, site.name, siteColorExtractor.brandColorHex(site))
        repository.saveSite(entity)
        return entity
    }
}
