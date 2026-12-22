package com.mohannedabuhassira.bookmarkme.core.network

import com.mohannedabuhassira.bookmarkme.core.model.Site
import com.mohannedabuhassira.linkpreview.LinkPreview
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import javax.inject.Inject
import javax.inject.Singleton

interface UrlMetadataFetcher {
    suspend fun fetchMetadata(url: HttpUrl): UrlMetadata
}

@Singleton
class UrlMetadataFetcherImpl @Inject constructor(
    okHttpClient: OkHttpClient
) : UrlMetadataFetcher {
    private val linkPreview = LinkPreview(okHttpClient)

    override suspend fun fetchMetadata(url: HttpUrl): UrlMetadata {
        val metadata = linkPreview.scrape(url.toString())
        val pageUrl = metadata.url.toHttpUrlOrNull() ?: url

        return UrlMetadata(
            url = url.toString(),
            domain = Site.domainOf(pageUrl),
            siteName = metadata.publisher,
            siteNameFromDomain = siteNameOf(pageUrl) ?: pageUrl.host,
            title = metadata.title,
            // e.g. a TikTok video without a caption.
            description = metadata.description ?: metadata.author?.let { "By $it" },
            previewImageUrl = metadata.image
        )
    }

    /** "Wikipedia" for en.wikipedia.org, "Bbc" for bbc.co.uk: the name its domain is registered under. */
    private fun siteNameOf(url: HttpUrl): String? =
        url.topPrivateDomain()
            ?.substringBefore('.')
            ?.replaceFirstChar { it.titlecase() }
}
