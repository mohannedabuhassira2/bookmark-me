package com.mohannedabuhassira.bookmarkme.core.network.extractor

import com.mohannedabuhassira.bookmarkme.core.common.SupportedApp
import com.mohannedabuhassira.bookmarkme.core.network.UrlMetadata
import com.mohannedabuhassira.bookmarkme.core.network.text.toMetadataDescription
import com.mohannedabuhassira.bookmarkme.core.network.text.toMetadataTitle
import com.mohannedabuhassira.bookmarkme.core.network.unfurl.htmlTags
import me.saket.unfurl.UnfurlResult
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import java.text.DateFormat
import java.util.Date

/**
 * Post-processes the unfurl result with metascraper-tiktok's rules
 * (metascraper-tiktok/src/index.js).
 *
 * metascraper reads the author, caption and cover from the page's rehydration JSON, but TikTok
 * only serves it to browsers, near the end of a ~300 KB page. Bots get a ~7 KB page whose
 * `<head>` is all unfurl reads, so this uses metascraper's og:title fallback instead:
 *
 * - Title: "Scout, Suki & Stella (@scout2015) on TikTok", with the author taken from og:title
 *   and the username from the URL. Besides the formats metascraper strips ("Name (@user) on
 *   TikTok", "… | TikTok"), video pages served to bots use "Watch the full video now! TikTok ·
 *   Name", so the author is also read after " TikTok · ".
 * - Description: og:description through the generic rules. Profiles have one, but posts
 *   don't, so a post gets "Video posted on Apr 5, 2026" instead, dated by metascraper's date
 *   rule: a post ID's top 32 bits are its creation time in seconds.
 * - Image: og:image through the generic rules: the profile avatar, or for a post a square share
 *   card with the vertical video in the middle, which the app crops.
 */
class TikTokMetadataExtractor : SiteMetadataExtractor {
    override val supportedApp: SupportedApp = SupportedApp.TIKTOK

    override fun extract(url: String, unfurlResult: UnfurlResult?): UrlMetadata {
        val ogTitle = unfurlResult?.htmlTags?.meta("og:title")
        val authorName = ogTitle?.toAuthorName()
        val urls = listOfNotNull(url.trim().toHttpUrlOrNull(), unfurlResult?.url)
        val username = urls.firstNotNullOfOrNull { it.handle() }
        val title = when {
            authorName != null && username != null -> "$authorName (@$username) on TikTok"
            else -> authorName
        }

        return UrlMetadata(
            url = url,
            title = (title ?: unfurlResult?.title)?.toMetadataTitle() ?: defaultTitle,
            description = unfurlResult?.description?.toMetadataDescription()
                ?: urls.firstNotNullOfOrNull { it.postSummary() },
            previewImageUrl = unfurlResult?.thumbnail?.toString(),
            app = supportedApp
        )
    }

    private fun String.toAuthorName(): String? =
        substringAfter(SHARE_TITLE_SEPARATOR)
            .substringBefore(" on TikTok")
            .substringBefore(" (@")
            .substringBefore(" | TikTok")
            .trim()
            .ifEmpty { null }

    /** The "@user" path segment, e.g. "scout2015" in tiktok.com/@scout2015/video/… */
    private fun HttpUrl.handle(): String? =
        pathSegments
            .firstOrNull { it.startsWith("@") }
            ?.removePrefix("@")
            ?.ifEmpty { null }

    /** "Video posted on Apr 5, 2026" for tiktok.com/@user/video/<id>, or "Photos …" for /photo/. */
    private fun HttpUrl.postSummary(): String? {
        val typeIndex = pathSegments.indexOfFirst { it in POST_TYPES }
        if (typeIndex < 0) return null
        val postId = pathSegments.getOrNull(typeIndex + 1)?.toLongOrNull() ?: return null
        val postedAt = Date((postId ushr 32) * 1000)
        val type = POST_TYPES.getValue(pathSegments[typeIndex])
        return "$type posted on ${DateFormat.getDateInstance(DateFormat.MEDIUM).format(postedAt)}"
    }

    private companion object {
        const val SHARE_TITLE_SEPARATOR = " TikTok · "

        val POST_TYPES = mapOf("video" to "Video", "photo" to "Photos")
    }
}
