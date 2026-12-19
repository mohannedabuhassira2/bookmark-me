package com.mohannedabuhassira.bookmarkme.core.network.extractor

import com.mohannedabuhassira.bookmarkme.core.common.Site
import com.mohannedabuhassira.bookmarkme.core.common.UrlUtils
import com.mohannedabuhassira.bookmarkme.core.network.UrlMetadata
import com.mohannedabuhassira.bookmarkme.core.network.UserAgents
import com.mohannedabuhassira.bookmarkme.core.network.text.toMetadataDescription
import com.mohannedabuhassira.bookmarkme.core.network.text.toMetadataSiteName
import com.mohannedabuhassira.bookmarkme.core.network.text.toMetadataTitle
import com.mohannedabuhassira.bookmarkme.core.network.unfurl.htmlTags
import me.saket.unfurl.UnfurlResult

/**
 * Metadata for a site without its own extractor, with metascraper's generic rules: what it does
 * for any site without a dedicated package.
 *
 * - Title, description and image: unfurl's.
 * - Site name: metascraper-publisher, e.g. "The Verge" from og:site_name.
 * - Domain: the page's host after redirects, so a shortened link shows the site it lands on, and
 *   [Site.Other] gets that site's favicon.
 */
class GenericMetadataExtractor {
    val httpUserAgents: List<String> = UserAgents.LINK_PREVIEW_BOTS

    fun extract(url: String, unfurlResult: UnfurlResult?): UrlMetadata {
        val host = unfurlResult?.url?.host ?: UrlUtils.extractDomain(url)
        return UrlMetadata(
            url = url,
            site = Site.Other(
                domain = host.lowercase().removePrefix("www."),
                siteName = unfurlResult?.htmlTags?.siteName?.toMetadataSiteName()
            ),
            title = unfurlResult?.title?.toMetadataTitle(),
            description = unfurlResult?.description?.toMetadataDescription(),
            previewImageUrl = unfurlResult?.thumbnail?.toString(),
        )
    }
}
