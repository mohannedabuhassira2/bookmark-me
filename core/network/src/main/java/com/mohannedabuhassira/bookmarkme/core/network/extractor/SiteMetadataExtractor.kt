package com.mohannedabuhassira.bookmarkme.core.network.extractor

import com.mohannedabuhassira.bookmarkme.core.common.SupportedApp
import com.mohannedabuhassira.bookmarkme.core.network.UrlMetadata
import me.saket.unfurl.UnfurlResult

interface SiteMetadataExtractor {
    val supportedApp: SupportedApp

    fun extract(
        url: String,
        domain: String,
        unfurlResult: UnfurlResult?
    ): UrlMetadata
}
