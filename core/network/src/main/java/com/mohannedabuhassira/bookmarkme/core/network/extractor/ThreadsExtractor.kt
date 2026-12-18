package com.mohannedabuhassira.bookmarkme.core.network.extractor

import com.mohannedabuhassira.bookmarkme.core.common.SupportedApp
import com.mohannedabuhassira.bookmarkme.core.network.UrlMetadata
import com.mohannedabuhassira.bookmarkme.core.network.UserAgents
import com.mohannedabuhassira.bookmarkme.core.network.text.toMetadataDescription
import com.mohannedabuhassira.bookmarkme.core.network.text.toMetadataTitle
import me.saket.unfurl.UnfurlResult

/**
 * metascraper has no Threads package, so this applies only its generic title, description and
 * image rules: the page's meta tags as served, e.g. "Noah Dunnagan (@noahdunnagan) on Threads".
 */
class ThreadsMetadataExtractor : SiteMetadataExtractor {
    override val supportedApp: SupportedApp = SupportedApp.THREADS

    override val httpUserAgents: List<String> = listOf(UserAgents.FACEBOOK_CRAWLER)

    override fun extract(url: String, unfurlResult: UnfurlResult?): UrlMetadata =
        UrlMetadata(
            url = url,
            title = unfurlResult?.title?.toMetadataTitle() ?: defaultTitle,
            description = unfurlResult?.description?.toMetadataDescription(),
            previewImageUrl = unfurlResult?.thumbnail?.toString(),
            app = supportedApp
        )
}
