package com.mohannedabuhassira.bookmarkme.core.common

import java.net.URI

object UrlUtils {
    private val URL_REGEX = Regex(
        "(https?://[a-zA-Z0-9\\-._~:/?#\\[\\]@!$&'()*+,;=%]+)",
        RegexOption.IGNORE_CASE
    )

    fun extractUrl(text: String?): String? {
        if (text.isNullOrBlank()) return null
        return URL_REGEX.find(text)?.value?.trim()
    }

    fun extractDomain(url: String): String {
        return try {
            val uri = URI(url)
            val host = uri.host ?: return url
            if (host.startsWith("www.")) host.substring(4) else host
        } catch (_: Exception) {
            url
        }
    }
}
