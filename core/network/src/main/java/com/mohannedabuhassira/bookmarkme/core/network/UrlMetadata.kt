package com.mohannedabuhassira.bookmarkme.core.network

data class UrlMetadata(
    val url: String,
    val domain: String,
    val siteName: String? = null,
    val siteNameFromDomain: String,
    val title: String? = null,
    val description: String? = null,
    val previewImageUrl: String? = null
)
