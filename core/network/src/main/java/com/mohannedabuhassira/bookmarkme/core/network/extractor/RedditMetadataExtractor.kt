package com.mohannedabuhassira.bookmarkme.core.network.extractor

import com.mohannedabuhassira.bookmarkme.core.common.SupportedApp
import com.mohannedabuhassira.bookmarkme.core.network.UrlMetadata
import com.mohannedabuhassira.bookmarkme.core.network.text.toMetadataDescription
import com.mohannedabuhassira.bookmarkme.core.network.text.toMetadataTitle
import com.mohannedabuhassira.bookmarkme.core.network.unfurl.htmlTags
import me.saket.unfurl.UnfurlResult

/**
 * Post-processes the unfurl result with metascraper-reddit's rules
 * (metascraper-reddit/src/index.js), falling back to the generic rules like metascraper does.
 *
 * - Title: <title>, e.g. "Found at a cloth swap party – what is it? : r/whatisit".
 * - Description: <meta name="description">, e.g. "23K votes, 728 comments. Hey, this was…".
 * - Image: og:image. metascraper also routes it through Microlink's image proxy, which is left out.
 */
class RedditMetadataExtractor : SiteMetadataExtractor {
    override val supportedApp: SupportedApp = SupportedApp.REDDIT

    override fun extract(url: String, unfurlResult: UnfurlResult?): UrlMetadata {
        val tags = unfurlResult?.htmlTags
        return UrlMetadata(
            url = url,
            title = (tags?.documentTitle ?: unfurlResult?.title)?.toMetadataTitle() ?: defaultTitle,
            description = (tags?.meta("description") ?: unfurlResult?.description)?.toMetadataDescription(),
            previewImageUrl = tags?.metaUrl("og:image") ?: unfurlResult?.thumbnail?.toString(),
            app = supportedApp
        )
    }
}
