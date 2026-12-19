package com.mohannedabuhassira.bookmarkme.core.common

/**
 * The site a bookmark comes from.
 *
 * @param domain the host without "www." or "m.", e.g. "youtube.com". Bookmarks are grouped by it.
 * @param name the site's own name, e.g. "The Verge", or the domain when the site gives none.
 * @param brandColorHex an ARGB color picked from the site's favicon when it was first saved.
 */
data class Site(
    val domain: String,
    val name: String,
    val brandColorHex: Long
) {
    val faviconUrl: String
        get() = Favicons.url(domain)

    companion object {
        const val DEFAULT_BRAND_COLOR_HEX = 0xFF78909CL

        /** For a domain with nothing saved about it yet. */
        fun unknown(domain: String): Site = Site(domain, domain, DEFAULT_BRAND_COLOR_HEX)

        /** "www.youtube.com" and "m.youtube.com" both become "youtube.com". */
        fun domainOf(host: String): String =
            host.lowercase()
                .removePrefix("www.")
                .removePrefix("m.")
    }
}
