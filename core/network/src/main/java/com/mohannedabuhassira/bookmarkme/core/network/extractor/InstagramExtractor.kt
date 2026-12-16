package com.mohannedabuhassira.bookmarkme.core.network.extractor

import com.mohannedabuhassira.bookmarkme.core.common.SupportedApp
import com.mohannedabuhassira.bookmarkme.core.network.UrlMetadata
import me.saket.unfurl.UnfurlResult

class InstagramMetadataExtractor : SiteMetadataExtractor {
    override val supportedApp: SupportedApp = SupportedApp.INSTAGRAM

    override fun extract(url: String, domain: String, unfurlResult: UnfurlResult?): UrlMetadata {
        val rawTitle = unfurlResult?.title
        val rawDescription = unfurlResult?.description

        val cleanTitle = rawTitle?.toCleanTitle() ?: rawTitle
        val cleanDescription = rawDescription?.toCleanDescription() ?: rawDescription

        return UrlMetadata(
            url = url,
            title = cleanTitle ?: "Instagram Post",
            description = cleanDescription?.takeIf { it.isNotBlank() },
            previewImageUrl = unfurlResult?.thumbnail?.toString(),
            app = supportedApp
        )
    }

    /**
     * Cleans an Instagram og:title by stripping trailing " • Instagram..." suffixes.
     * e.g. "WE THE URBAN (@wetheurban) • Instagram reel" -> "WE THE URBAN (@wetheurban)"
     */
    private fun String.toCleanTitle(): String =
        replace(TITLE_SUFFIX_REGEX, "").trim()

    /**
     * Cleans an Instagram og:description by extracting the caption from quotes if present,
     * e.g. '70K likes, 671 comments - nba on Dec 12: "caption"' -> "caption".
     * If no quote caption is found, returns the original string as it is.
     */
    private fun String.toCleanDescription(): String =
        CAPTION_REGEX.find(this)?.groupValues?.getOrNull(1)?.trim() ?: this

    private companion object {
        val TITLE_SUFFIX_REGEX = Regex("""\s*•\s*Instagram.*$""", RegexOption.IGNORE_CASE)
        val CAPTION_REGEX = Regex(""".*?:\s*"(.+?)"?\.?\s*$""", RegexOption.DOT_MATCHES_ALL)
    }
}
