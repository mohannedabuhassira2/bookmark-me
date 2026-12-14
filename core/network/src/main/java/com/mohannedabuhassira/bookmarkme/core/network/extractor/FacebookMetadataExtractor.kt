package com.mohannedabuhassira.bookmarkme.core.network.extractor

import com.mohannedabuhassira.bookmarkme.core.common.SupportedApp
import com.mohannedabuhassira.bookmarkme.core.network.UrlMetadata
import me.saket.unfurl.UnfurlResult

class FacebookMetadataExtractor : SiteMetadataExtractor {
    override val supportedApp: SupportedApp = SupportedApp.FACEBOOK

    override fun extract(url: String, domain: String, unfurlResult: UnfurlResult?): UrlMetadata {
        val title = unfurlResult?.title?.toCleanTitle(isVideo = isVideo(unfurlResult.url.toString()))

        return UrlMetadata(
            url = url,
            title = title ?: "Facebook Post",
            description = unfurlResult?.description?.takeIf { it.isNotBlank() },
            previewImageUrl = unfurlResult?.thumbnail?.toString(),
            faviconUrl = unfurlResult?.favicon?.toString()
        )
    }

    /**
     * Cleans a Facebook og:title for videos and reels by stripping the
     * stats prefix, e.g.
     * "6.5K views · 481 reactions | caption" -> "caption".
     */
    private fun String.toCleanTitle(isVideo: Boolean): String? =
        if (isVideo) {
            replace(STATS_PREFIX, "")
        } else this

    private fun isVideo(url: String): Boolean =
        VIDEO_PATH_HINTS.any { url.contains(it) }

    private companion object {
        val VIDEO_PATH_HINTS = listOf("/reel/", "/videos/", "/watch", "fb.watch")
        val STATS_PREFIX = Regex("""^[^|]{1,40}·[^|]{1,40}\|\s*""")
    }
}
