package com.mohannedabuhassira.bookmarkme.core.network.extractor

import com.mohannedabuhassira.bookmarkme.core.common.SupportedApp
import com.mohannedabuhassira.bookmarkme.core.network.UrlMetadata
import me.saket.unfurl.UnfurlResult

class FacebookMetadataExtractor : SiteMetadataExtractor {
    override val supportedApp: SupportedApp = SupportedApp.FACEBOOK

    override fun extract(url: String, domain: String, unfurlResult: UnfurlResult?): UrlMetadata {
        val rawTitle = unfurlResult?.title
        val cleanTitle = rawTitle?.toCleanTitle() ?: rawTitle

        return UrlMetadata(
            url = url,
            title = cleanTitle ?: "Facebook Post",
            description = unfurlResult?.description?.takeIf { it.isNotBlank() },
            previewImageUrl = unfurlResult?.thumbnail?.toString(),
            app = supportedApp
        )
    }

    /**
     * Cleans a Facebook og:title by stripping the stats prefix if present,
     * e.g. "6.5K views · 481 reactions | caption" -> "caption".
     */
    private fun String.toCleanTitle(): String =
        replace(STATS_PREFIX, "").trim()

    private companion object {
        val STATS_PREFIX = Regex("""^[^|]{1,40}·[^|]{1,40}\|\s*""")
    }
}
