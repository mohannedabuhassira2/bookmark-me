package com.mohannedabuhassira.bookmarkme.core.network

import com.mohannedabuhassira.bookmarkme.core.common.Site
import com.mohannedabuhassira.bookmarkme.core.common.SupportedApp
import com.mohannedabuhassira.bookmarkme.core.common.UrlUtils
import com.mohannedabuhassira.metascraperlite.Metadata
import com.mohannedabuhassira.metascraperlite.MetascraperLite
import com.mohannedabuhassira.metascraperlite.UserAgents
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import javax.inject.Inject
import javax.inject.Singleton

interface UrlMetadataFetcher {
    suspend fun fetchMetadata(url: String): UrlMetadata
}

/**
 * Reads a link with metascraper-lite and adds what's specific to this app: the user agents each
 * app needs, a title when the page gives none, and the [Site] a bookmark belongs to.
 */
@Singleton
class UrlMetadataFetcherImpl @Inject constructor(
    okHttpClient: OkHttpClient,
) : UrlMetadataFetcher {
    private val metascraper = MetascraperLite(okHttpClient)

    override suspend fun fetchMetadata(url: String): UrlMetadata {
        val app = SupportedApp.fromDomain(UrlUtils.extractDomain(url))
        val metadata = metascraper.scrape(url, userAgents(app))

        if (app == null) {
            val host = metadata.url.toHttpUrlOrNull()?.host ?: UrlUtils.extractDomain(url)
            return UrlMetadata(
                url = url,
                site = Site.Other(domain = host.lowercase().removePrefix("www."), siteName = metadata.publisher),
                title = metadata.title,
                description = metadata.description,
                previewImageUrl = metadata.image
            )
        }

        return UrlMetadata(
            url = url,
            site = Site.App(app, UrlUtils.extractDomain(url).lowercase()),
            title = metadata.title ?: defaultTitle(app),
            description = metadata.description ?: postSummary(app, url, metadata),
            previewImageUrl = metadata.image
        )
    }

    /** Meta's sites serve their fullest metadata and images only to Facebook's crawler. */
    private fun userAgents(app: SupportedApp?): List<String> = when (app) {
        SupportedApp.FACEBOOK, SupportedApp.INSTAGRAM, SupportedApp.THREADS -> listOf(UserAgents.FACEBOOK_CRAWLER)
        else -> UserAgents.LINK_PREVIEW_BOTS
    }

    /** Shown when the page gives no title, e.g. "Reddit Post". YouTube falls back to the link. */
    private fun defaultTitle(app: SupportedApp): String? =
        if (app == SupportedApp.YOUTUBE) null else "${app.displayName} Post"

    /**
     * For a TikTok post without a caption: "Video by Tems", or "Photos by Tems" for a photo post,
     * with "@user" from the link when the page names no author.
     */
    private fun postSummary(app: SupportedApp, url: String, metadata: Metadata): String? {
        if (app != SupportedApp.TIKTOK) return null
        val urls = listOfNotNull(url.trim().toHttpUrlOrNull(), metadata.url.toHttpUrlOrNull())
        val author = metadata.author
            ?: urls.firstNotNullOfOrNull { link -> link.pathSegments.firstOrNull { it.startsWith("@") } }
                ?.takeIf { it.length > 1 }
            ?: return null
        val type = urls.firstNotNullOfOrNull { link ->
            link.pathSegments.firstNotNullOfOrNull { TIKTOK_POST_TYPES[it] }
        } ?: return null
        return "$type by $author"
    }

    private companion object {
        val TIKTOK_POST_TYPES = mapOf("video" to "Video", "photo" to "Photos")
    }
}
