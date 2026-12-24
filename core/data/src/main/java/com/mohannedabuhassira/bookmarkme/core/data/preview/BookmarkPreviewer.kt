package com.mohannedabuhassira.bookmarkme.core.data.preview

import com.mohannedabuhassira.bookmarkme.core.model.Site
import com.mohannedabuhassira.bookmarkme.core.network.UrlMetadataFetcher
import com.mohannedabuhassira.bookmarkme.core.storage.repository.BookmarkRepository
import okhttp3.HttpUrl
import javax.inject.Inject

/** A page as it would be saved, without saving it. */
data class BookmarkPreview(
    val site: Site,
    val title: String?,
    val description: String?,
    val imageUrl: String?
) {
    /** A page without a title wasn't fetched. It can still be saved, and its preview fetched later. */
    val isLoaded: Boolean
        get() = title != null
}

/** Reads a page for its preview. Saving it right after reuses the read page. */
class BookmarkPreviewer @Inject internal constructor(
    private val fetcher: UrlMetadataFetcher,
    private val repository: BookmarkRepository
) {
    suspend fun preview(link: HttpUrl): BookmarkPreview {
        val metadata = fetcher.fetchMetadata(link)
        val saved = repository.getSite(metadata.domain)
        val site = Site(
            domain = metadata.domain,
            name = metadata.siteName ?: saved?.name ?: metadata.siteNameFromDomain,
            brandColorHex = saved?.brandColorHex ?: Site.DEFAULT_BRAND_COLOR_HEX
        )

        return BookmarkPreview(
            site = site,
            title = metadata.title,
            description = metadata.description,
            imageUrl = metadata.previewImageUrl
        )
    }
}
