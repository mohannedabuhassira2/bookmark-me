package com.mohannedabuhassira.bookmarkme.core.network.extractor

import com.mohannedabuhassira.bookmarkme.core.common.SupportedApp
import com.mohannedabuhassira.bookmarkme.core.network.UrlMetadata
import me.saket.unfurl.UnfurlResult
import me.saket.unfurl.extension.HtmlMetadataUnfurlerExtension

interface SiteMetadataExtractor {
    val supportedApp: SupportedApp

    /**
     * User agents the HTML is fetched with, tried in order. Sites serve different metadata per
     * user agent, so a site overrides this only when another one gets it a fuller page.
     *
     * Defaults to unfurl's link-preview bots. Its Chrome user agent is left out: sites answer it
     * with their generic app page (e.g. a title of just "Reddit"), and t.co with a meta-refresh
     * page instead of a redirect.
     */
    val httpUserAgents: List<String>
        get() = HtmlMetadataUnfurlerExtension.DefaultUserAgents -
            HtmlMetadataUnfurlerExtension.ChromeMobileUserAgent

    /** Title shown when the page gives none. */
    val defaultTitle: String
        get() = "${supportedApp.displayName} Post"

    fun extract(url: String, unfurlResult: UnfurlResult?): UrlMetadata
}
