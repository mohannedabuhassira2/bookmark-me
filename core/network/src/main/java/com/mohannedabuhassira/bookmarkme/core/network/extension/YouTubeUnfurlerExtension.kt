package com.mohannedabuhassira.bookmarkme.core.network.extension

import com.mohannedabuhassira.bookmarkme.core.common.SupportedApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import me.saket.unfurl.UnfurlResult
import me.saket.unfurl.extension.UnfurlerExtension
import me.saket.unfurl.extension.UnfurlerScope
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder

class YouTubeUnfurlerExtension : UnfurlerExtension {
    override suspend fun UnfurlerScope.unfurl(url: HttpUrl): UnfurlResult? = withContext(Dispatchers.IO) {
        if (SupportedApp.fromDomain(url.host) != SupportedApp.YOUTUBE) {
            return@withContext null
        }

        try {
            val encodedUrl = URLEncoder.encode(url.toString(), "UTF-8")
            val request = Request.Builder()
                .url("https://www.youtube.com/oembed?url=$encodedUrl&format=json")
                .build()

            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@use null
                }

                val json = JSONObject(response.body.string())
                val title = json.optString("title").takeIf { it.isNotBlank() }
                val author = json.optString("author_name").takeIf { it.isNotBlank() }
                val rawThumb = json.optString("thumbnail_url").takeIf { it.isNotBlank() }

                val shortsId = extractShortsId(url)
                val thumbnail = shortsId?.let { findVerticalThumbnail(it) }
                    ?: rawThumb?.toHttpUrlOrNull()

                UnfurlResult(
                    url = url,
                    title = title,
                    description = author,
                    thumbnail = thumbnail,
                    favicon = null
                )
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun extractShortsId(url: HttpUrl): String? {
        val segments = url.pathSegments
        return if (segments.firstOrNull() == "shorts") {
            segments.getOrNull(1)?.takeIf { it.isNotBlank() }
        } else {
            null
        }
    }

    private fun UnfurlerScope.findVerticalThumbnail(videoId: String): HttpUrl? {
        VERTICAL_THUMBNAIL_CANDIDATES.forEach { name ->
            val candidate = "https://i.ytimg.com/vi/$videoId/$name".toHttpUrlOrNull()
                ?: return@forEach

            val head = Request.Builder().url(candidate).head().build()
            val ok = runCatching {
                httpClient.newCall(head).execute().use { it.isSuccessful }
            }.getOrDefault(false)
            if (ok) {
                return candidate
            }
        }

        return null
    }

    private companion object {
        val VERTICAL_THUMBNAIL_CANDIDATES = listOf("oardefault.jpg", "oar2.jpg")
    }
}
