package com.mohannedabuhassira.bookmarkme.core.network.extractor

import com.mohannedabuhassira.bookmarkme.core.common.SupportedApp
import com.mohannedabuhassira.bookmarkme.core.network.UrlMetadata
import me.saket.unfurl.UnfurlResult

class RedditMetadataExtractor : SiteMetadataExtractor {
    override val supportedApp: SupportedApp = SupportedApp.REDDIT

    override fun extract(url: String, domain: String, unfurlResult: UnfurlResult?): UrlMetadata {
        val rawTitle = unfurlResult?.title
        val cleanTitle = rawTitle?.toCleanTitle() ?: rawTitle
        val description = rawTitle?.toSource() ?: unfurlResult?.description

        return UrlMetadata(
            url = url,
            title = cleanTitle ?: "Reddit Post",
            description = description?.takeIf { it.isNotBlank() },
            previewImageUrl = unfurlResult?.thumbnail?.toString(),
            app = supportedApp
        )
    }

    /**
     * Strips Reddit's "From ... on Reddit" prefix from the og:title if present.
     * e.g. "From the ProgrammerHumor community on Reddit: thisWillNeverNotBeFunny" -> "thisWillNeverNotBeFunny"
     */
    private fun String.toCleanTitle(): String? =
        replace(TITLE_PREFIX_REGEX, "")
            .trim()
            .takeIf { it.isNotBlank() }

    /**
     * Extracts where the post lives from the og:title.
     * e.g. "From the germany community on Reddit" -> "r/germany"
     *      "From HeroWarsDominionEra's profile on Reddit: ..." -> "u/HeroWarsDominionEra"
     */
    private fun String.toSource(): String? {
        val (community, user) = TITLE_PREFIX_REGEX.find(this)?.destructured ?: return null
        return when {
            community.isNotEmpty() -> "r/$community"
            user.isNotEmpty() -> "u/$user"
            else -> null
        }
    }

    private companion object {
        val TITLE_PREFIX_REGEX =
            Regex("""^From (?:the (.+?) community|(.+?)['’]s profile) on Reddit:?\s*""")
    }
}
