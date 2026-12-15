package com.mohannedabuhassira.bookmarkme.core.network.extractor

import com.mohannedabuhassira.bookmarkme.core.common.SupportedApp
import com.mohannedabuhassira.bookmarkme.core.network.UrlMetadata
import me.saket.unfurl.UnfurlResult

class InstagramMetadataExtractor : SiteMetadataExtractor {
    override val supportedApp: SupportedApp = SupportedApp.INSTAGRAM

    override fun extract(url: String, domain: String, unfurlResult: UnfurlResult?): UrlMetadata {
        val title = unfurlResult?.title?.toCleanTitle()
        val description = unfurlResult?.description?.toCleanDescription()

        return UrlMetadata(
            url = url,
            title = title ?: "Instagram Post",
            description = description,
            previewImageUrl = unfurlResult?.thumbnail?.toString(),
            app = supportedApp
        )
    }

    /**
     * Cleans an Instagram og:title by stripping trailing " • Instagram..." suffixes.
     * e.g. "WE THE URBAN (@wetheurban) • Instagram reel" -> "WE THE URBAN (@wetheurban)"
     */
    private fun String.toCleanTitle(): String? =
        replace(TITLE_SUFFIX_REGEX, "")
            .trim()
            .takeIf { it.isNotBlank() }

    /**
     * Cleans an Instagram og:description by extracting the caption from quotes if present,
     * e.g. '70K likes, 671 comments - nba on Dec 12: "caption"' -> "caption".
     * The closing quote is optional, since long captions may be truncated without one.
     * Returns null if no caption is present (to avoid showing raw likes/comments stats).
     */
    private fun String.toCleanDescription(): String? =
        CAPTION_REGEX.find(this)
            ?.groupValues
            ?.get(1)
            ?.trim()
            ?.takeIf { it.isNotBlank() }

    private companion object {
        val TITLE_SUFFIX_REGEX = Regex("""\s*•\s*Instagram.*$""", RegexOption.IGNORE_CASE)
        val CAPTION_REGEX = Regex(""".*?:\s*"(.+?)"?\.?\s*$""", RegexOption.DOT_MATCHES_ALL)
    }
}
