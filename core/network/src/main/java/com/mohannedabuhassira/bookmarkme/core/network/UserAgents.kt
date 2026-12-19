package com.mohannedabuhassira.bookmarkme.core.network

import me.saket.unfurl.extension.HtmlMetadataUnfurlerExtension

object UserAgents {
    /** Facebook's link-preview crawler. Meta's sites serve their fullest metadata and images to it. */
    const val FACEBOOK_CRAWLER = "facebookexternalhit/1.1 (+http://www.facebook.com/externalhit_uatext.php)"

    /**
     * Unfurl's link-preview bots, tried in order. Its Chrome user agent is left out: sites answer
     * it with their generic app page (e.g. a title of just "Reddit"), and t.co with a
     * meta-refresh page instead of a redirect.
     */
    val LINK_PREVIEW_BOTS: List<String> = HtmlMetadataUnfurlerExtension.DefaultUserAgents -
        HtmlMetadataUnfurlerExtension.ChromeMobileUserAgent
}
