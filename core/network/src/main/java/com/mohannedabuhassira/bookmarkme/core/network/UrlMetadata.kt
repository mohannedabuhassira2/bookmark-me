package com.mohannedabuhassira.bookmarkme.core.network

import com.mohannedabuhassira.bookmarkme.core.common.Site

data class UrlMetadata(
    val url: String,
    val site: Site,
    val title: String? = null,
    val description: String? = null,
    val previewImageUrl: String? = null
)
