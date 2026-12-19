package com.mohannedabuhassira.bookmarkme.core.network.text

/**
 * Text normalisation matching metascraper's `title` and `description` helpers
 * (metascraper-helpers/src/text.js). Every extractor runs its site-specific cleanup first,
 * then passes the result through these, the same way metascraper validates each rule's value.
 */

/** Whitespace as JavaScript's `\s` defines it, so results match metascraper on any regex engine. */
internal object Whitespace {
    const val CLASS_BODY =
        " \\t\\n\\x0B\\f\\r\\u00A0\\u1680\\u2000-\\u200A\\u2028\\u2029\\u202F\\u205F\\u3000\\uFEFF"

    private val TRIM_CHARS = Regex("^[$CLASS_BODY]+|[$CLASS_BODY]+\\z")
    private val RUN = Regex("[$CLASS_BODY]{2,}")

    /** Port of `condense-whitespace`: trims, then collapses runs of two or more into one space. */
    fun condense(input: String): String = input.replace(TRIM_CHARS, "").replace(RUN, " ")
}

private val LOCATION_PREFIX =
    Regex("^[A-Z${Whitespace.CLASS_BODY}]+[${Whitespace.CLASS_BODY}][-—–][${Whitespace.CLASS_BODY}]")
private val TRAILING_DOTS = Regex("[${Whitespace.CLASS_BODY}]?\\.\\.\\.?\\z")
private const val ELLIPSIS = "…"

/** metascraper `title()`: condensed whitespace and typographic quotes. Null when empty. */
fun String.toMetadataTitle(): String? = titleize(this).ifEmpty { null }

/**
 * metascraper `description()`: drops a leading dateline such as "LONDON - ", condenses
 * whitespace, applies typographic quotes and turns a trailing "..." into "…". Null when empty.
 */
fun String.toMetadataDescription(): String? =
    titleize(replaceFirst(LOCATION_PREFIX, ""))
        .replace(TRAILING_DOTS, ELLIPSIS)
        .ifEmpty { null }

/** A site name, as metascraper `publisher()` cleans it: condensed whitespace. Null when empty. */
fun String.toMetadataSiteName(): String? = Whitespace.condense(this).ifEmpty { null }

private fun titleize(input: String): String = SmartQuotes.apply(Whitespace.condense(input))
