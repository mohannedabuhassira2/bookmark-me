package com.mohannedabuhassira.bookmarkme.core.network

import com.mohannedabuhassira.bookmarkme.core.common.Site
import com.mohannedabuhassira.bookmarkme.core.common.UrlUtils
import com.mohannedabuhassira.metascraperlite.MetascraperLite
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import javax.inject.Inject
import javax.inject.Singleton

interface UrlMetadataFetcher {
    suspend fun fetchMetadata(url: String): UrlMetadata
}

@Singleton
class UrlMetadataFetcherImpl @Inject constructor(
    okHttpClient: OkHttpClient
) : UrlMetadataFetcher {
    private val metascraper = MetascraperLite(okHttpClient)

    override suspend fun fetchMetadata(url: String): UrlMetadata {
        val metadata = metascraper.scrape(url)
        val host = metadata.url.toHttpUrlOrNull()?.host ?: UrlUtils.extractDomain(url)

        return UrlMetadata(
            url = url,
            domain = Site.domainOf(host),
            siteName = metadata.publisher,
            title = metadata.title,
            // e.g. a TikTok video without a caption.
            description = metadata.description ?: metadata.author?.let { "By $it" },
            previewImageUrl = metadata.image
        )
    }
}
