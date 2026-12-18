package com.mohannedabuhassira.bookmarkme.core.network.extractor

import com.mohannedabuhassira.bookmarkme.core.common.SupportedApp
import com.mohannedabuhassira.bookmarkme.core.network.UrlMetadata
import com.mohannedabuhassira.bookmarkme.core.network.UserAgents
import com.mohannedabuhassira.bookmarkme.core.network.text.toMetadataDescription
import com.mohannedabuhassira.bookmarkme.core.network.text.toMetadataTitle
import com.mohannedabuhassira.bookmarkme.core.network.unfurl.htmlTags
import me.saket.unfurl.UnfurlResult

/**
 * Post-processes the unfurl result with metascraper-instagram's rules
 * (metascraper-instagram/src/index.js).
 *
 * - Title: twitter:title, e.g. "WE THE URBAN (@wetheurban) • Instagram reel". Unfurl already
 *   prefers it, then falls back to og:title and <title> like metascraper's generic title rules.
 * - Description: og:description as served, e.g. "86K likes, 653 comments - wetheurban on
 *   December 3, 2026: "caption"". metascraper-instagram has no description rule of its own.
 * - Image: og:image. metascraper first tries a larger `image_versions2` candidate from the page
 *   body, but unfurl only reads <head> and Instagram doesn't embed it for crawlers.
 */
class InstagramMetadataExtractor : SiteMetadataExtractor {
    override val supportedApp: SupportedApp = SupportedApp.INSTAGRAM

    override val httpUserAgents: List<String> = listOf(UserAgents.FACEBOOK_CRAWLER)

    override fun extract(url: String, unfurlResult: UnfurlResult?): UrlMetadata =
        UrlMetadata(
            url = url,
            title = (unfurlResult?.htmlTags?.meta("twitter:title") ?: unfurlResult?.title)
                ?.toMetadataTitle() ?: defaultTitle,
            description = unfurlResult?.description?.toMetadataDescription(),
            previewImageUrl = unfurlResult?.thumbnail?.toString(),
            app = supportedApp
        )
}
