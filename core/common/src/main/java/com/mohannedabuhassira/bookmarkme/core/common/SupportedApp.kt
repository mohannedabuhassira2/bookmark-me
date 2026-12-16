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
        domains = listOf("youtube.com", "youtu.be"),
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
    );

    val faviconUrl: String
        get() = "https://www.google.com/s2/favicons?domain=${domains.first()}&sz=128"

    companion object {
        fun fromDomain(domain: String): SupportedApp? {
            val cleanHost = domain.lowercase().removePrefix("www.")
            return entries.firstOrNull { app ->
                app.domains.any { d -> cleanHost == d || cleanHost.endsWith(".$d") }
            }
        }

        fun isSupportedDomain(domain: String): Boolean {
            return fromDomain(domain) != null
        }
    }
}
