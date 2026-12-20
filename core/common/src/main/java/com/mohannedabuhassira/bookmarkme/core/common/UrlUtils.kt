package com.mohannedabuhassira.bookmarkme.core.common

import java.net.URI

object UrlUtils {
    private val URL_REGEX = Regex(
        "(https?://[a-zA-Z0-9\\-._~:/?#\\[\\]@!$&'()*+,;=%]+)",
        RegexOption.IGNORE_CASE
    )

    fun extractUrl(text: String?): String? {
        if (text.isNullOrBlank()) return null
        return URL_REGEX.find(text)?.value
    }

    /** The host of [url], or [url] itself when it has none. */
    fun hostOf(url: String): String =
        try {
            URI(url).host ?: url
        } catch (_: Exception) {
            url
        }
}
