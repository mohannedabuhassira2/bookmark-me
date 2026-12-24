package com.mohannedabuhassira.bookmarkme.core.network

import com.mohannedabuhassira.bookmarkme.core.model.Site
import com.mohannedabuhassira.linkpreview.LinkPreview
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

interface UrlMetadataFetcher {
    suspend fun fetchMetadata(url: HttpUrl): UrlMetadata
}

@Singleton
internal class UrlMetadataFetcherImpl @Inject constructor(
    okHttpClient: OkHttpClient
) : UrlMetadataFetcher {
    private val linkPreview = LinkPreview(
        httpClient = okHttpClient,
        logger = { message, error -> Timber.tag("LinkPreview").d(error, message) }
    )

    override suspend fun fetchMetadata(url: HttpUrl): UrlMetadata {
        val metadata = linkPreview.scrape(url.toString())
        val pageUrl = metadata.url.toHttpUrlOrNull() ?: url

        return UrlMetadata(
            url = url.toString(),
            domain = Site.domainOf(pageUrl),
            siteName = metadata.publisher,
            siteNameFromDomain = siteNameOf(pageUrl) ?: pageUrl.host,
            title = metadata.title,
            description = metadata.description,
            previewImageUrl = metadata.image
        )
    }

    /** "Wikipedia" for en.wikipedia.org, "Bbc" for bbc.co.uk: the name its domain is registered under. */
    private fun siteNameOf(url: HttpUrl): String? =
        url.topPrivateDomain()
            ?.substringBefore('.')
            ?.replaceFirstChar { it.titlecase() }
}
