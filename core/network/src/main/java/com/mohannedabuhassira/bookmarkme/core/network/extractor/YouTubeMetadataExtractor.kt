package com.mohannedabuhassira.bookmarkme.core.network.extractor

import com.mohannedabuhassira.bookmarkme.core.common.SupportedApp
import com.mohannedabuhassira.bookmarkme.core.network.UrlMetadata
import com.mohannedabuhassira.bookmarkme.core.network.text.toMetadataDescription
import com.mohannedabuhassira.bookmarkme.core.network.text.toMetadataTitle
import com.mohannedabuhassira.bookmarkme.core.network.unfurl.htmlTags
import me.saket.unfurl.UnfurlResult
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URI
import java.util.concurrent.TimeUnit

class YouTubeMetadataExtractor(okHttpClient: OkHttpClient) : SiteMetadataExtractor {
    override val supportedApp: SupportedApp = SupportedApp.YOUTUBE

    private val probeClient = okHttpClient.newBuilder()
        .callTimeout(PROBE_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .build()

    override fun extract(url: String, unfurlResult: UnfurlResult?): UrlMetadata {
        val video = parseVideo(url) ?: parseVideo(unfurlResult?.url?.toString())
        // metascraper-youtube reads <title>, then falls back to the generic title rules.
        val rawTitle = unfurlResult?.htmlTags?.documentTitle ?: unfurlResult?.title
        return UrlMetadata(
            url = url,
            title = rawTitle?.replaceFirst(TITLE_SUFFIX, "")?.toMetadataTitle(),
            description = unfurlResult?.description?.toMetadataDescription(),
            previewImageUrl = video?.let(::thumbnailUrl) ?: unfurlResult?.thumbnail?.toString(),
            app = supportedApp
        )
    }

    private fun thumbnailUrl(video: Video): String {
        val candidates = buildList {
            if (video.isShort) add(PORTRAIT_THUMBNAIL)
            addAll(HIGH_RES_THUMBNAILS)
        }
        val resolution = candidates.firstOrNull { isReachable(thumbnailUrl(video.id, it)) }
            ?: GUARANTEED_THUMBNAIL
        return thumbnailUrl(video.id, resolution)
    }

    private fun thumbnailUrl(videoId: String, resolution: String): String =
        "https://i.ytimg.com/vi/$videoId/$resolution"

    private fun isReachable(url: String): Boolean = runCatching {
        val request = Request.Builder().url(url).head().build()
        probeClient.newCall(request).execute().use { it.isSuccessful }
    }.getOrDefault(false)

    private fun parseVideo(url: String?): Video? {
        val uri = url?.let { runCatching { URI(it.trim()) }.getOrNull() } ?: return null
        val host = uri.host?.lowercase()?.removePrefix("www.") ?: return null
        val segments = uri.path.orEmpty().split('/').filter(String::isNotEmpty)
        val firstSegment = segments.firstOrNull()

        val video = when {
            host == SHORT_LINK_HOST -> Video(firstSegment, isShort = false)
            !supportedApp.ownsHost(host) -> return null
            firstSegment == "watch" -> Video(uri.queryParam("v"), isShort = false)
            firstSegment == "shorts" -> Video(segments.getOrNull(1), isShort = true)
            firstSegment in VIDEO_PATH_PREFIXES -> Video(segments.getOrNull(1), isShort = false)
            else -> return null
        }
        return video.takeIf { VIDEO_ID_REGEX.matches(it.id) }
    }

    private fun URI.queryParam(name: String): String? =
        query?.split('&')
            ?.firstOrNull { it.substringBefore('=') == name }
            ?.substringAfter('=', missingDelimiterValue = "")

    private class Video(id: String?, val isShort: Boolean) {
        val id: String = id.orEmpty()
    }

    private companion object {
        const val PROBE_TIMEOUT_SECONDS = 3L
        const val SHORT_LINK_HOST = "youtu.be"
        const val TITLE_SUFFIX = " - YouTube"

        const val PORTRAIT_THUMBNAIL = "oar2.jpg"
        val HIGH_RES_THUMBNAILS = listOf("maxresdefault.jpg", "sddefault.jpg")
        const val GUARANTEED_THUMBNAIL = "hqdefault.jpg"

        val VIDEO_PATH_PREFIXES = setOf("live", "embed", "v", "e")
        val VIDEO_ID_REGEX = Regex("[A-Za-z0-9_-]{11}")
    }
}
