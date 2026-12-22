package com.mohannedabuhassira.bookmarkme.features.share

import com.mohannedabuhassira.bookmarkme.core.model.Site
import com.mohannedabuhassira.bookmarkme.core.network.UrlMetadata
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
        val link = Links.firstIn(text) ?: return@withContext SaveResult.NoLink

        val metadata = fetcher.fetchMetadata(link)
        val site = saveSite(metadata)
        val bookmark = BookmarkEntity(
            url = metadata.url,
            title = metadata.title ?: metadata.url,
            domain = metadata.domain,
            thumbnailUrl = metadata.previewImageUrl,
            description = metadata.description
        )
        val id = repository.addBookmark(bookmark)
        SaveResult.Saved(bookmark.copy(id = id), site.name)
    }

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
