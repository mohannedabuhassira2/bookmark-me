package com.mohannedabuhassira.bookmarkme.core.network

data class UrlMetadata(
    val url: String,
    val domain: String,
    /** The site's own name, when the page gives one. */
    val siteName: String? = null,
    /** A name for when the page gives none: "Wikipedia" for en.wikipedia.org. */
    val siteNameFromDomain: String,
    val title: String? = null,
    val description: String? = null,
    val previewImageUrl: String? = null
)
