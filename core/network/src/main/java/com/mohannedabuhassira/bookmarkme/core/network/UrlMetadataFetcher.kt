package com.mohannedabuhassira.bookmarkme.core.network

import com.mohannedabuhassira.bookmarkme.core.common.SupportedApp
import com.mohannedabuhassira.bookmarkme.core.common.UrlUtils
import com.mohannedabuhassira.bookmarkme.core.network.extractor.FacebookMetadataExtractor
import com.mohannedabuhassira.bookmarkme.core.network.extractor.GenericMetadataExtractor
import com.mohannedabuhassira.bookmarkme.core.network.extractor.InstagramMetadataExtractor
import com.mohannedabuhassira.bookmarkme.core.network.extractor.RedditMetadataExtractor
import com.mohannedabuhassira.bookmarkme.core.network.extractor.SiteMetadataExtractor
import com.mohannedabuhassira.bookmarkme.core.network.extractor.ThreadsMetadataExtractor
import com.mohannedabuhassira.bookmarkme.core.network.extractor.TikTokMetadataExtractor
import com.mohannedabuhassira.bookmarkme.core.network.extractor.TwitterMetadataExtractor
import com.mohannedabuhassira.bookmarkme.core.network.extractor.YouTubeMetadataExtractor
import com.mohannedabuhassira.bookmarkme.core.network.unfurl.HtmlTagsUnfurlerExtension
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import me.saket.unfurl.Unfurler
import okhttp3.OkHttpClient
import javax.inject.Inject
import javax.inject.Singleton

interface UrlMetadataFetcher {
    suspend fun fetchMetadata(url: String): UrlMetadata
}

@Singleton
class UrlMetadataFetcherImpl @Inject constructor(
    okHttpClient: OkHttpClient,
) : UrlMetadataFetcher {
    private val extractors: Map<SupportedApp, SiteMetadataExtractor> = mapOf(
        SupportedApp.YOUTUBE to YouTubeMetadataExtractor(okHttpClient),
        SupportedApp.FACEBOOK to FacebookMetadataExtractor(),
        SupportedApp.INSTAGRAM to InstagramMetadataExtractor(),
        SupportedApp.REDDIT to RedditMetadataExtractor(),
        SupportedApp.THREADS to ThreadsMetadataExtractor(),
        SupportedApp.TWITTER to TwitterMetadataExtractor(),
        SupportedApp.TIKTOK to TikTokMetadataExtractor()
    )

    private val genericExtractor = GenericMetadataExtractor()

    private val unfurlers: Map<SupportedApp, Unfurler> = extractors.mapValues { (_, extractor) ->
        unfurler(okHttpClient, extractor.httpUserAgents)
    }

    private val genericUnfurler: Unfurler = unfurler(okHttpClient, genericExtractor.httpUserAgents)

    override suspend fun fetchMetadata(url: String): UrlMetadata = withContext(Dispatchers.IO) {
        val app = SupportedApp.fromDomain(UrlUtils.extractDomain(url))
        val unfurler = app?.let { unfurlers.getValue(it) } ?: genericUnfurler

        val result = try {
            unfurler.unfurl(url)
        } catch (_: Exception) {
            null
        }

        return@withContext when (app) {
            null -> genericExtractor.extract(url = url, unfurlResult = result)
            else -> extractors.getValue(app).extract(url = url, unfurlResult = result)
        }
    }

    private fun unfurler(okHttpClient: OkHttpClient, httpUserAgents: List<String>) = Unfurler(
        httpClient = okHttpClient,
        extensions = listOf(HtmlTagsUnfurlerExtension(httpUserAgents))
    )
}
