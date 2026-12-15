package com.mohannedabuhassira.bookmarkme.core.network.extractor

import com.mohannedabuhassira.bookmarkme.core.common.SupportedApp
import com.mohannedabuhassira.bookmarkme.core.network.UrlMetadata
import me.saket.unfurl.UnfurlResult
import okhttp3.HttpUrl

class FacebookMetadataExtractor : SiteMetadataExtractor {
    override val supportedApp: SupportedApp = SupportedApp.FACEBOOK

    override fun extract(url: String, domain: String, unfurlResult: UnfurlResult?): UrlMetadata {
        val title = unfurlResult?.title?.toCleanTitle(isVideo = isVideo(unfurlResult.url))

        return UrlMetadata(
            url = url,
            title = title ?: "Facebook Post",
            description = unfurlResult?.description?.takeIf { it.isNotBlank() },
            previewImageUrl = unfurlResult?.thumbnail?.toString(),
            app = supportedApp
        )
    }

    /**
     * Cleans a Facebook og:title. For videos and reels it strips the stats prefix,
     * e.g. "6.5K views · 481 reactions | caption" -> "caption".
     * Returns null if nothing usable is left.
     */
    private fun String.toCleanTitle(isVideo: Boolean): String? =
        (if (isVideo) replace(STATS_PREFIX, "") else this)
            .trim()
            .takeIf { it.isNotBlank() }

    private fun isVideo(url: HttpUrl): Boolean =
        url.host == "fb.watch" ||
            url.encodedPath.startsWith("/watch") ||
            VIDEO_PATH_HINTS.any { url.encodedPath.contains(it) }

    private companion object {
        val VIDEO_PATH_HINTS = listOf("/reel/", "/videos/", "/share/v/", "/share/r/")
        val STATS_PREFIX = Regex("""^[^|]{1,40}·[^|]{1,40}\|\s*""")
    }
}
