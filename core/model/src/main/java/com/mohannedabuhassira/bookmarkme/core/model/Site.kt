package com.mohannedabuhassira.bookmarkme.core.model

import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

/**
 * The site a bookmark comes from.
 *
 * @param domain the host without "www.", e.g. "youtube.com". Bookmarks are grouped by it.
 * @param name the site's own name, e.g. "The Verge", or one made from the domain when the site gives none.
 * @param brandColorHex an ARGB color picked from the site's favicon when it was first saved.
 */
data class Site(
    val domain: String,
    val name: String,
    val brandColorHex: Long
) {
    init {
        require("https://$domain".toHttpUrlOrNull()?.host == domain) { "Not a domain: $domain" }
    }

    /**
     * From Google's favicon service. It always answers with a PNG, so it renders without checking
     * the site's own icon links first.
     */
    val faviconUrl: HttpUrl
        get() = HttpUrl.Builder()
            .scheme("https")
            .host("www.google.com")
            .addPathSegments("s2/favicons")
            .addQueryParameter("domain", domain)
            .addQueryParameter("sz", "128")
            .build()

    companion object {
        const val DEFAULT_BRAND_COLOR_HEX = 0xFF78909CL

        /** The site of [url] before anything is saved about it, named after its domain. */
        fun unknown(url: HttpUrl): Site {
            val domain = domainOf(url)
            return Site(domain, domain, DEFAULT_BRAND_COLOR_HEX)
        }

        fun domainOf(url: HttpUrl): String =
            url.host.removePrefix("www.")
    }
}
