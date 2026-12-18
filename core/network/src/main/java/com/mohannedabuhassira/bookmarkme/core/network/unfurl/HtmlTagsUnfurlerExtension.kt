package com.mohannedabuhassira.bookmarkme.core.network.unfurl

import me.saket.unfurl.UnfurlResult
import me.saket.unfurl.extension.HtmlMetadataUnfurlerExtension
import me.saket.unfurl.extension.UnfurlerScope
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import org.jsoup.nodes.Document
import kotlin.reflect.KClass

/**
 * Unfurl's HTML extension with metascraper's tag order. Fetching, user agents and <head>-only
 * parsing stay unfurl's; only the parsing step is replaced:
 *
 * - title, description and thumbnail follow metascraper's generic rules (og:* before twitter:*),
 *   where unfurl reads twitter:* first.
 * - The page's raw [HtmlTags] ride along as an extra, for site rules that name a specific tag.
 */
class HtmlTagsUnfurlerExtension(
    httpUserAgents: List<String>
) : HtmlMetadataUnfurlerExtension(httpUserAgents) {

    override fun UnfurlerScope.extractMetadata(document: Document): UnfurlResult {
        val tags = HtmlTags.from(document)
        val title = tags.genericTitle
        val description = tags.genericDescription
        // Unfurl tries the next user agent only while a result has no title, description or
        // extras, so the tags are left off a page that has neither.
        val hasText = !title.isNullOrBlank() || !description.isNullOrBlank()
        return UnfurlResult(
            url = document.baseUri().toHttpUrl(),
            title = title,
            description = description,
            favicon = null,
            thumbnail = tags.genericImage?.toHttpUrlOrNull(),
            extras = if (hasText) mapOf<KClass<*>, Any>(HtmlTags::class to tags) else emptyMap()
        )
    }
}
