package com.mohannedabuhassira.bookmarkme.core.network.extractor

import com.mohannedabuhassira.bookmarkme.core.common.SupportedApp
import com.mohannedabuhassira.bookmarkme.core.network.UrlMetadata
import me.saket.unfurl.UnfurlResult

class YouTubeMetadataExtractor : SiteMetadataExtractor {
    override val supportedApp: SupportedApp = SupportedApp.YOUTUBE

    override fun extract(
        url: String,
        domain: String,
        unfurlResult: UnfurlResult?
    ): UrlMetadata {
        return UrlMetadata(
            url = url,
            title = unfurlResult?.title?.takeIf { it.isNotBlank() },
            description = unfurlResult?.description?.takeIf { it.isNotBlank() },
            previewImageUrl = unfurlResult?.thumbnail?.toString(),
            faviconUrl = unfurlResult?.favicon?.toString()
        )
    }
}
