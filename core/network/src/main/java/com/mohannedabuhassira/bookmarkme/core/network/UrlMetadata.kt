package com.mohannedabuhassira.bookmarkme.core.network

data class UrlMetadata(
    val url: String,
    val title: String? = null,
    val description: String? = null,
    val previewImageUrl: String? = null,
    val faviconUrl: String? = null
)
