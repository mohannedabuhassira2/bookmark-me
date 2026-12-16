package com.mohannedabuhassira.bookmarkme.core.network.extractor

import com.mohannedabuhassira.bookmarkme.core.common.SupportedApp
import com.mohannedabuhassira.bookmarkme.core.network.UrlMetadata
import me.saket.unfurl.UnfurlResult

class ThreadsMetadataExtractor : SiteMetadataExtractor {
    override val supportedApp: SupportedApp = SupportedApp.THREADS

    override fun extract(url: String, domain: String, unfurlResult: UnfurlResult?): UrlMetadata {
        val rawTitle = unfurlResult?.title
        val cleanTitle = rawTitle?.toCleanTitle() ?: rawTitle

        return UrlMetadata(
            url = url,
            title = cleanTitle ?: "Threads Post",
            description = unfurlResult?.description?.takeIf { it.isNotBlank() },
            previewImageUrl = unfurlResult?.thumbnail?.toString(),
            app = supportedApp
        )
    }

    /**
     * Cleans a Threads og:title by stripping trailing " on Threads" or " • Threads" suffixes.
     * e.g. "RAWAN ALI (@imrawanali) on Threads" -> "RAWAN ALI (@imrawanali)"
     */
    private fun String.toCleanTitle(): String =
        replace(TITLE_SUFFIX_REGEX, "").trim()

    private companion object {
        val TITLE_SUFFIX_REGEX = Regex("""\s*(?:•|on)\s*Threads\s*$""", RegexOption.IGNORE_CASE)
    }
}
