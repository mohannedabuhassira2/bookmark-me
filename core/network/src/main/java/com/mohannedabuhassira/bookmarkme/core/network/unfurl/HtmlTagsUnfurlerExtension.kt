package com.mohannedabuhassira.bookmarkme.core.network.unfurl

import me.saket.unfurl.UnfurlResult
import me.saket.unfurl.extension.HtmlMetadataUnfurlerExtension
import me.saket.unfurl.extension.UnfurlerScope
import org.jsoup.nodes.Document
import kotlin.reflect.KClass

/**
 * Unfurl's HTML extension, unchanged except that the page's [HtmlTags] ride along as an extra.
 * Every [UnfurlResult] field is unfurl's own.
 */
class HtmlTagsUnfurlerExtension(
    httpUserAgents: List<String>
) : HtmlMetadataUnfurlerExtension(httpUserAgents) {

    private val unfurlParser = UnfurlParser()

    override fun UnfurlerScope.extractMetadata(document: Document): UnfurlResult? {
        val result = with(unfurlParser) { parse(document) } ?: return null
        // Unfurl tries the next user agent while a result has no title, description or extras,
        // so a page with neither gets no tags.
        if (result.title.isNullOrBlank() && result.description.isNullOrBlank()) return result
        return UnfurlResult(
            url = result.url,
            title = result.title,
            description = result.description,
            favicon = result.favicon,
            thumbnail = result.thumbnail,
            extras = result.extras + mapOf<KClass<*>, Any>(HtmlTags::class to HtmlTags.from(document))
        )
    }

    /**
     * Unfurl's own parser. Kotlin can't call `super` on a member extension, so this subclass
     * exposes the [extractMetadata] it inherits.
     */
    private class UnfurlParser : HtmlMetadataUnfurlerExtension(emptyList()) {
        fun UnfurlerScope.parse(document: Document): UnfurlResult? = extractMetadata(document)
    }
}
