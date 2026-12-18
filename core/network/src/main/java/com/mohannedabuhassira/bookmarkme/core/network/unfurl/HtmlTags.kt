package com.mohannedabuhassira.bookmarkme.core.network.unfurl

import me.saket.unfurl.UnfurlResult
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import org.jsoup.nodes.Document

/**
 * The raw tags of a page's <head>, so extractors can read the exact tag a metascraper rule names
 * instead of the one value unfurl picks per field. Attached to [UnfurlResult] as an extra by
 * [HtmlTagsUnfurlerExtension].
 */
class HtmlTags private constructor(
    private val baseUrl: String,
    private val metaByKey: Map<String, String?>,
    private val itemPropByKey: Map<String, String?>,
    /** metascraper `$filter($, $('title'))`: the first <title> with text. */
    val documentTitle: String?
) {
    /**
     * metascraper `$meta`: content of the first `<meta>` whose name or property is [key],
     * ignoring case. Null when that tag's content is blank, like an empty string in JavaScript.
     */
    fun meta(key: String): String? = metaByKey[key.lowercase()]

    /** Like [meta], resolved against the page URL, e.g. for "//cdn…/a.jpg" or "/a.jpg". */
    fun metaUrl(key: String): String? =
        meta(key)?.let { baseUrl.toHttpUrlOrNull()?.resolve(it)?.toString() ?: it }

    /** metascraper-title's rules, as far as the <head> reaches. */
    val genericTitle: String?
        get() = meta("og:title") ?: meta("twitter:title") ?: documentTitle

    /** metascraper-description's rules, as far as the <head> reaches. */
    val genericDescription: String?
        get() = meta("og:description")
            ?: meta("twitter:description")
            ?: meta("description")
            ?: itemPropByKey["description"]

    /** metascraper-image's rules, as far as the <head> reaches. */
    val genericImage: String?
        get() = metaUrl("og:image:secure_url")
            ?: metaUrl("og:image:url")
            ?: metaUrl("og:image")
            ?: metaUrl("twitter:image:src")
            ?: metaUrl("twitter:image")
            ?: itemPropByKey["image"]?.let { baseUrl.toHttpUrlOrNull()?.resolve(it)?.toString() ?: it }

    companion object {
        fun from(document: Document): HtmlTags {
            val metaByKey = mutableMapOf<String, String?>()
            val itemPropByKey = mutableMapOf<String, String?>()
            for (element in document.select("meta")) {
                val content = element.attr("content").ifBlank { null }
                listOf(element.attr("name"), element.attr("property"))
                    .filter { it.isNotEmpty() }
                    .forEach { metaByKey.putIfAbsent(it.lowercase(), content) }
                element.attr("itemprop").takeIf { it.isNotEmpty() }
                    ?.let { itemPropByKey.putIfAbsent(it, content) }
            }
            val documentTitle = document.select("title")
                .firstNotNullOfOrNull { it.text().ifBlank { null } }

            return HtmlTags(document.baseUri(), metaByKey, itemPropByKey, documentTitle)
        }
    }
}

/** The page's raw tags, or null when the result came from unfurl's own fallback extension. */
val UnfurlResult.htmlTags: HtmlTags?
    get() = extra(HtmlTags::class)
