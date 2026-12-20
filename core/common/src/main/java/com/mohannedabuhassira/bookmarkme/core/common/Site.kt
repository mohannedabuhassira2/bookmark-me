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
    /**
     * From Google's favicon service. It always answers with a PNG, so it renders without checking
     * the site's own icon links first.
     */
    val faviconUrl: String
        get() = "https://www.google.com/s2/favicons?domain=$domain&sz=128"

    companion object {
        const val DEFAULT_BRAND_COLOR_HEX = 0xFF78909CL

        /** For a domain with nothing saved about it yet. */
        fun unknown(domain: String): Site = Site(domain, domain, DEFAULT_BRAND_COLOR_HEX)

        /** "www.youtube.com" and "m.youtube.com" both become "youtube.com". */
        fun domainOf(host: String): String =
            host.lowercase()
                .removePrefix("www.")
                .removePrefix("m.")

        /**
         * A name for the site at [domain]: [publisher] when it names the site, else one made from
         * the domain. A page's publisher doesn't always name its site: on a Facebook post it's
         * read from the title, which gives the post's text.
         */
        fun nameOf(domain: String, publisher: String?): String =
            publisher?.takeIf { namesSite(domain, it) } ?: nameFromDomain(domain)

        /** Whether [name] names the site at [domain]: "The Verge" does for theverge.com. */
        fun namesSite(domain: String, name: String): Boolean {
            val label = mainLabel(domain)
            val letters = name.lowercase().filter { it.isLetterOrDigit() }
            if (label.length < MIN_LABEL_TO_CONTAIN) {
                return letters == label
            }

            return label in letters
        }

        /** "facebook.com" becomes "Facebook", "en.wikipedia.org" becomes "Wikipedia". */
        fun nameFromDomain(domain: String): String =
            mainLabel(domain).replaceFirstChar { it.titlecase() }

        /** The label naming the site: "android" in developer.android.com, "bbc" in bbc.co.uk. */
        private fun mainLabel(domain: String): String {
            val labels = domain.lowercase().split('.')
            if (labels.size < 2) {
                return labels.first()
            }

            val secondLevel = labels[labels.size - 2]
            val isCountrySecondLevel = labels.size > 2 && secondLevel.length <= 3 && labels.last().length == 2
            return if (isCountrySecondLevel) labels[labels.size - 3] else secondLevel
        }

        /** Shorter labels, like the "x" of x.com, must match a name whole rather than be found in it. */
        private const val MIN_LABEL_TO_CONTAIN = 3
    }
}
