package com.mohannedabuhassira.bookmarkme.core.common

enum class SupportedApp(
    val appKey: String,
    val displayName: String,
    val domains: List<String>,
    val brandColorHex: Long
) {
    YOUTUBE(
        appKey = "youtube",
        displayName = "YouTube",
        domains = listOf("youtube.com", "youtu.be", "youtube-nocookie.com", "youtubekids.com"),
        brandColorHex = 0xFFFF0000L
    ),
    FACEBOOK(
        appKey = "facebook",
        displayName = "Facebook",
        domains = listOf("facebook.com", "fb.watch", "fb.me", "fb.com"),
        brandColorHex = 0xFF1877F2L
    ),
    INSTAGRAM(
        appKey = "instagram",
        displayName = "Instagram",
        domains = listOf("instagram.com"),
        brandColorHex = 0xFFE4405FL
    ),
    REDDIT(
        appKey = "reddit",
        displayName = "Reddit",
        domains = listOf("reddit.com", "redd.it"),
        brandColorHex = 0xFFFF4500L
    ),
    THREADS(
        appKey = "threads",
        displayName = "Threads",
        domains = listOf("threads.net", "threads.com"),
        brandColorHex = 0xFF181818L
    ),
    TWITTER(
        appKey = "twitter",
        displayName = "X (Twitter)",
        domains = listOf("x.com", "twitter.com", "t.co"),
        brandColorHex = 0xFF000000L
    ),
    TIKTOK(
        appKey = "tiktok",
        displayName = "TikTok",
        domains = listOf("tiktok.com"),
        brandColorHex = 0xFFFE2C55
    );

    val faviconUrl: String
        get() = "https://www.google.com/s2/favicons?domain=${domains.first()}&sz=128"

    /** Whether [host] is one of this app's domains or a subdomain of one, e.g. "m.youtube.com". */
    fun ownsHost(host: String): Boolean {
        val cleanHost = host.lowercase().removePrefix("www.")
        return domains.any { cleanHost == it || cleanHost.endsWith(".$it") }
    }

    companion object {
        fun fromDomain(domain: String): SupportedApp? =
            entries.firstOrNull { it.ownsHost(domain) }

        fun isSupportedDomain(domain: String): Boolean {
            return fromDomain(domain) != null
        }
    }
}
