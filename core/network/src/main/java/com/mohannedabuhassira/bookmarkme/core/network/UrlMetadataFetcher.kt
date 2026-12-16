package com.mohannedabuhassira.bookmarkme.core.network

import com.mohannedabuhassira.bookmarkme.core.common.SupportedApp
import com.mohannedabuhassira.bookmarkme.core.common.UrlUtils
import com.mohannedabuhassira.bookmarkme.core.network.extension.YouTubeUnfurlerExtension
import com.mohannedabuhassira.bookmarkme.core.network.extractor.FacebookMetadataExtractor
import com.mohannedabuhassira.bookmarkme.core.network.extractor.InstagramMetadataExtractor
import com.mohannedabuhassira.bookmarkme.core.network.extractor.RedditMetadataExtractor
import com.mohannedabuhassira.bookmarkme.core.network.extractor.SiteMetadataExtractor
import com.mohannedabuhassira.bookmarkme.core.network.extractor.ThreadsMetadataExtractor
import com.mohannedabuhassira.bookmarkme.core.network.extractor.YouTubeMetadataExtractor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import me.saket.unfurl.UnfurlResult
import me.saket.unfurl.Unfurler
import me.saket.unfurl.extension.HtmlMetadataUnfurlerExtension
import okhttp3.OkHttpClient
import javax.inject.Inject
import javax.inject.Singleton

interface UrlMetadataFetcher {
    suspend fun fetchMetadata(url: String): UrlMetadata

    companion object {
        const val CRAWLER_USER_AGENT = "facebookexternalhit/1.1 (+http://www.facebook.com/externalhit_uatext.php)"
    }
}

@Singleton
class UrlMetadataFetcherImpl @Inject constructor(
    okHttpClient: OkHttpClient,
) : UrlMetadataFetcher {
    private val unfurler = Unfurler(
        httpClient = okHttpClient,
        extensions = listOf(
            YouTubeUnfurlerExtension(),
            HtmlMetadataUnfurlerExtension(
                httpUserAgents = listOf(UrlMetadataFetcher.CRAWLER_USER_AGENT)
            )
        )
    )

    private val extractors: Map<SupportedApp, SiteMetadataExtractor> = mapOf(
        SupportedApp.YOUTUBE to YouTubeMetadataExtractor(),
        SupportedApp.FACEBOOK to FacebookMetadataExtractor(),
        SupportedApp.INSTAGRAM to InstagramMetadataExtractor(),
        SupportedApp.REDDIT to RedditMetadataExtractor(),
        SupportedApp.THREADS to ThreadsMetadataExtractor()
    )

    override suspend fun fetchMetadata(url: String): UrlMetadata = withContext(Dispatchers.IO) {
        val domain = UrlUtils.extractDomain(url)

        val result: UnfurlResult? = try {
            unfurler.unfurl(url)
        } catch (_: Exception) {
            null
        }

        val app = requireNotNull(SupportedApp.fromDomain(domain))
        val extractor = requireNotNull(extractors[app])

        return@withContext extractor.extract(
            url = url,
            domain = domain,
            unfurlResult = result
        )
    }
}
