package com.mohannedabuhassira.bookmarkme.core.network

import com.mohannedabuhassira.bookmarkme.core.common.SupportedApp

data class UrlMetadata(
    val url: String,
    val title: String? = null,
    val description: String? = null,
    val previewImageUrl: String? = null,
    val app: SupportedApp
)
