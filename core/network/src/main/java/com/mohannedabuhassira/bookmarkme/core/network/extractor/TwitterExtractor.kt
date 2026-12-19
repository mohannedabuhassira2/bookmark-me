package com.mohannedabuhassira.bookmarkme.core.network.extractor

import com.mohannedabuhassira.bookmarkme.core.common.SupportedApp
import com.mohannedabuhassira.bookmarkme.core.network.UrlMetadata
import com.mohannedabuhassira.bookmarkme.core.network.text.toMetadataDescription
import com.mohannedabuhassira.bookmarkme.core.network.text.toMetadataTitle
import com.mohannedabuhassira.bookmarkme.core.network.unfurl.htmlTags
import me.saket.unfurl.UnfurlResult
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

/** Post-processes the unfurl result with metascraper-x's rules (metascraper-x/src/index.js). */
class TwitterMetadataExtractor : SiteMetadataExtractor {
    override val supportedApp: SupportedApp = SupportedApp.TWITTER

    override fun extract(url: String, unfurlResult: UnfurlResult?): UrlMetadata {
        // X serves the same og: and twitter: title and description, so unfurl's stand in for
        // metascraper-x's og:title and og:description. Its og:image differs on profiles (the
        // avatar, where twitter:image is the banner), so that one is read from the tags.
        val pageTitle = unfurlResult?.title
        val username = profileUsername(url) ?: profileUsername(unfurlResult?.url?.toString())
        val title = username?.let { toProfileTitle(it, pageTitle?.toAuthorName()) } ?: pageTitle
        val description = unfurlResult?.description ?: pageTitle?.toPostText()
        val image = unfurlResult?.thumbnail?.toString()

        return UrlMetadata(
            url = url,
            site = site(url),
            title = title?.toMetadataTitle() ?: defaultTitle,
            description = description?.toMetadataDescription(),
            previewImageUrl = image
        )
    }

    /**
     * metascraper-x `getProfileUsername`: the first path segment, e.g.
     * "https://x.com/verge/status/957…" -> "verge". Null for X's own routes and legal pages.
     */
    private fun profileUsername(url: String?): String? {
        val httpUrl = url?.trim()?.toHttpUrlOrNull() ?: return null
        // t.co paths are link codes, not usernames.
        if (!supportedApp.ownsHost(httpUrl.host) || httpUrl.host == SHORT_LINK_HOST) return null

        val username = httpUrl.pathSegments.getOrNull(0) ?: return null
        val page = httpUrl.pathSegments.getOrNull(1)
        if (!USERNAME_REGEX.matches(username)) return null
        if (username.lowercase() in RESERVED_ROUTES) return null
        if (page?.lowercase() in LEGAL_PAGES) return null
        return username
    }

    /** metascraper-x title rule: "Kiko Beats (@kikobeats) on X", or "@kikobeats on X". */
    private fun toProfileTitle(username: String, authorName: String?): String =
        authorName?.let { "$it (@$username) on X" } ?: "@$username on X"

    /**
     * metascraper-x `getAuthorName`, e.g. "The Verge (@verge) on X" -> "The Verge".
     * An empty name counts as missing, as it is falsy in JavaScript.
     */
    private fun String.toAuthorName(): String? =
        substringBefore(" on X:")
            .substringBefore(" (@")
            .trim()
            .takeIf { it.isNotEmpty() }

    /**
     * metascraper-x description fallback, used when the page has no description: the quoted post
     * from a title like `Name on X: "text https://t.co/a https://t.co/b" / X`. When the text holds
     * more than one URL and ends with the last one (the attached media), that URL is dropped.
     */
    private fun String.toPostText(): String? {
        if (!contains(POST_TEXT_START)) return null
        var text = substringAfter(POST_TEXT_START)
            .substringBefore(POST_TEXT_START)
            .substringBefore(POST_TEXT_END)

        val urls = URL_REGEX.findAll(text).map { it.value }.toList()
        if (urls.size > 1) {
            val lastUrl = urls.last()
            if (text.endsWith(lastUrl)) text = text.replaceFirst(lastUrl, "").trim()
        }
        return text.ifEmpty { null }
    }

    /** metascraper-x image rule: swaps a 200x200 avatar for its 400x400 variant. */
    private fun String.toLargeProfileImage(): String =
        if (endsWith(SMALL_AVATAR_SUFFIX)) replaceFirst(SMALL_AVATAR_SUFFIX, LARGE_AVATAR_SUFFIX) else this

    private companion object {
        const val SHORT_LINK_HOST = "t.co"

        val USERNAME_REGEX = Regex("[A-Za-z0-9_]{1,15}")
        val RESERVED_ROUTES = setOf(
            "about", "account", "compose", "explore", "hashtag", "help", "home", "i",
            "intent", "login", "logout", "messages", "notifications", "privacy", "search",
            "settings", "share", "signup", "subscription", "tos"
        )
        val LEGAL_PAGES = setOf("privacy", "tos")

        const val POST_TEXT_START = " on X: \""
        const val POST_TEXT_END = "\" / X"

        // Simplified stand-in for metascraper's getUrls: X writes links in post text as full URLs.
        val URL_REGEX = Regex("""(?:https?://|www\.)\S+""", RegexOption.IGNORE_CASE)

        const val SMALL_AVATAR_SUFFIX = "_200x200.jpg"
        const val LARGE_AVATAR_SUFFIX = "_400x400.jpg"
    }
}
