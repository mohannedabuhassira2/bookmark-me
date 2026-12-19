package com.mohannedabuhassira.bookmarkme.core.network.unfurl

import com.mohannedabuhassira.bookmarkme.core.network.text.Whitespace
import me.saket.unfurl.UnfurlResult
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrl
import org.jsoup.nodes.Document

/**
 * The <head> tags that unfurl reads but doesn't keep, attached to its [UnfurlResult] by
 * [HtmlTagsUnfurlerExtension], for metascraper rules that name a specific tag. Each tag an
 * extractor needs is a property; add one here rather than reading tags by name elsewhere.
 */
class HtmlTags private constructor(
    private val pageUrl: HttpUrl,
    /** Every `<meta>` with a name or property, in page order. */
    private val metaElements: List<MetaElement>,
    /**
     * metascraper `$filter($, $('title'))`: the first <title> with text. Unfurl uses it only when
     * there's no twitter: or og: title; on Reddit those say "From the … community on Reddit: …".
     */
    val documentTitle: String?
) {
    /**
     * `<meta property="og:image">`, as an absolute URL. Unfurl prefers twitter:image, which on X
     * profiles is the banner rather than the avatar.
     */
    val ogImage: String? get() = metaUrl(OG_IMAGE)

    /**
     * `<meta name="description">`. Unfurl prefers og:description, which on Reddit is "Posted by …"
     * rather than the vote and comment summary.
     */
    val description: String? get() = meta(DESCRIPTION)

    /**
     * The site's name, e.g. "The Verge", by metascraper-publisher's rules as far as the <head>
     * reaches. JSON-LD and the logo/brand elements it also tries are skipped.
     */
    val siteName: String?
        get() = meta(OG_SITE_NAME)
            ?: metaContaining(name = APPLICATION_NAME)
            ?: metaContaining(name = APP_TITLE)
            ?: metaContaining(property = APP_NAME)
            ?: meta(PUBLISHER)
            ?: TWITTER_APP_NAMES.firstNotNullOfOrNull(::meta)
            ?: documentTitle?.let(::publisherFromTitle)

    /**
     * metascraper `$meta`: content of the first `<meta>` whose name or property is [key],
     * ignoring case. Null when that tag's content is blank, like an empty string in JavaScript.
     */
    private fun meta(key: String): String? {
        val lowerKey = key.lowercase()
        return metaElements.firstOrNull { it.name == lowerKey || it.property == lowerKey }?.content
    }

    /** Like [meta], resolved against the page URL, e.g. for "//cdn…/a.jpg" or "/a.jpg". */
    private fun metaUrl(key: String): String? =
        meta(key)?.let { pageUrl.resolve(it)?.toString() ?: it }

    /**
     * metascraper `$('meta[name*="…" i]').attr('content')`: content of the first `<meta>` whose
     * name (or property) contains the given text, ignoring case.
     */
    private fun metaContaining(name: String? = null, property: String? = null): String? =
        metaElements.firstOrNull { element ->
            name != null && name in element.name || property != null && property in element.property
        }?.content

    /**
     * metascraper-publisher's `getFromTitle`: the part after the last "-" or "|" separator, e.g.
     * "Verge" in "Some headline - The Verge".
     */
    private fun publisherFromTitle(title: String): String? {
        var result = TITLE_SEPARATOR.find(title)?.groupValues?.get(1) ?: return null
        while (true) {
            result = TITLE_SEPARATOR.find(result)?.groupValues?.get(1) ?: return result
        }
    }

    private class MetaElement(val name: String, val property: String, val content: String?)

    companion object {
        private const val OG_IMAGE = "og:image"
        private const val OG_SITE_NAME = "og:site_name"
        private const val DESCRIPTION = "description"
        private const val PUBLISHER = "publisher"
        private const val APPLICATION_NAME = "application-name"
        private const val APP_TITLE = "app-title"
        private const val APP_NAME = "app_name"
        private val TWITTER_APP_NAMES = listOf(
            "twitter:app:name:iphone",
            "twitter:app:name:ipad",
            "twitter:app:name:googleplay",
        )

        /** metascraper-publisher `REGEX_TITLE`: `/^.*?[-|]\s+(.*)$/`. */
        private val TITLE_SEPARATOR =
            Regex("^.*?[-|][${Whitespace.CLASS_BODY}]+(.*)\\z")

        fun from(document: Document): HtmlTags {
            val metaElements = document.select("meta")
                .map { element ->
                    MetaElement(
                        name = element.attr("name").lowercase(),
                        property = element.attr("property").lowercase(),
                        content = element.attr("content").ifBlank { null }
                    )
                }
                .filter { it.name.isNotEmpty() || it.property.isNotEmpty() }
            val documentTitle = document.select("title")
                .firstNotNullOfOrNull { it.text().ifBlank { null } }

            return HtmlTags(document.baseUri().toHttpUrl(), metaElements, documentTitle)
        }
    }
}

/** The page's extra tags, or null when unfurl got no page with a title or description. */
val UnfurlResult.htmlTags: HtmlTags?
    get() = extra(HtmlTags::class)
