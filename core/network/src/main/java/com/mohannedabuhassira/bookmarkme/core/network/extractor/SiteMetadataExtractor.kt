package com.mohannedabuhassira.bookmarkme.core.network.extractor

import com.mohannedabuhassira.bookmarkme.core.common.Site
import com.mohannedabuhassira.bookmarkme.core.common.SupportedApp
import com.mohannedabuhassira.bookmarkme.core.common.UrlUtils
import com.mohannedabuhassira.bookmarkme.core.network.UrlMetadata
import com.mohannedabuhassira.bookmarkme.core.network.UserAgents
import me.saket.unfurl.UnfurlResult

interface SiteMetadataExtractor {
    val supportedApp: SupportedApp

    /**
     * User agents the HTML is fetched with, tried in order. Sites serve different metadata per
     * user agent, so a site overrides this only when another one gets it a fuller page.
     */
    val httpUserAgents: List<String>
        get() = UserAgents.LINK_PREVIEW_BOTS

    /** Title shown when the page gives none. */
    val defaultTitle: String
        get() = "${supportedApp.displayName} Post"

    fun extract(url: String, unfurlResult: UnfurlResult?): UrlMetadata

    /** The [Site] for a [url] this extractor handles. */
    fun site(url: String): Site.App = Site.App(supportedApp, UrlUtils.extractDomain(url).lowercase())
}
