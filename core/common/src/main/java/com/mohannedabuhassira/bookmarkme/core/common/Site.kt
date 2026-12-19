package com.mohannedabuhassira.bookmarkme.core.common

/** Where a link comes from: one of the [SupportedApp]s, or any other site. */
sealed interface Site {
    /** The host, without "www.", e.g. "m.youtube.com" or "theverge.com". */
    val domain: String

    /** Groups bookmarks for the filter chips: an app's key, or one shared key for other sites. */
    val key: String

    val name: String
    val faviconUrl: String
    val brandColorHex: Long

    data class App(val app: SupportedApp, override val domain: String) : Site {
        override val key: String get() = app.appKey
        override val name: String get() = app.displayName
        override val faviconUrl: String get() = app.faviconUrl
        override val brandColorHex: Long get() = app.brandColorHex
    }

    /** [siteName] is the page's publisher, e.g. "The Verge", when it gives one. */
    data class Other(override val domain: String, val siteName: String? = null) : Site {
        override val key: String get() = KEY
        override val name: String get() = siteName ?: domain
        override val faviconUrl: String get() = Favicons.url(domain)
        override val brandColorHex: Long get() = BRAND_COLOR_HEX

        companion object {
            const val KEY = "other"
            const val BRAND_COLOR_HEX = 0xFF78909CL
        }
    }

    companion object {
        fun from(domain: String, siteName: String? = null): Site {
            val cleanDomain = domain.lowercase().removePrefix("www.")
            return SupportedApp.fromDomain(cleanDomain)?.let { App(it, cleanDomain) }
                ?: Other(cleanDomain, siteName?.takeIf { it.isNotBlank() })
        }
    }
}
