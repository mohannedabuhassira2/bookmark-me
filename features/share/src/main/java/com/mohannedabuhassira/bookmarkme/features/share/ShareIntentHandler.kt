package com.mohannedabuhassira.bookmarkme.features.share

import android.content.Intent
import com.mohannedabuhassira.bookmarkme.core.common.SupportedApp
import com.mohannedabuhassira.bookmarkme.core.common.UrlUtils
import com.mohannedabuhassira.bookmarkme.core.network.UrlMetadataFetcher
import com.mohannedabuhassira.bookmarkme.core.storage.BookmarkEntity
import com.mohannedabuhassira.bookmarkme.core.storage.BookmarkRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

sealed class ShareResult {
    data class Success(val bookmark: BookmarkEntity) : ShareResult()
    data class UnsupportedDomain(val domain: String) : ShareResult()
    data object NoUrlFound : ShareResult()
    data object InvalidIntent : ShareResult()
}

@Singleton
class ShareIntentHandler @Inject constructor(
    private val fetcher: UrlMetadataFetcher,
    private val repository: BookmarkRepository
) {
    fun handleSharedIntent(
        intent: Intent?,
        scope: CoroutineScope,
        onResult: (ShareResult) -> Unit
    ) {
        if (intent == null || intent.action != Intent.ACTION_SEND || intent.type != "text/plain") {
            onResult(ShareResult.InvalidIntent)
            return
        }

        val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT)
        val extractedUrl = UrlUtils.extractUrl(sharedText)

        if (extractedUrl == null) {
            onResult(ShareResult.NoUrlFound)
            return
        }

        val domain = UrlUtils.extractDomain(extractedUrl)
        if (!SupportedApp.isSupportedDomain(domain)) {
            onResult(ShareResult.UnsupportedDomain(domain))
            return
        }

        scope.launch(Dispatchers.IO) {
            val metadata = fetcher.fetchMetadata(extractedUrl)
            val finalTitle = metadata.title ?: extractedUrl

            val bookmark = BookmarkEntity(
                url = extractedUrl,
                title = finalTitle,
                domain = domain,
                thumbnailUrl = metadata.previewImageUrl,
                faviconUrl = metadata.faviconUrl,
                description = metadata.description
            )

            val id = repository.addBookmark(bookmark)
            val savedBookmark = bookmark.copy(id = id)

            withContext(Dispatchers.Main) {
                onResult(ShareResult.Success(savedBookmark))
            }
        }
    }

    fun handleUrlText(
        text: String,
        scope: CoroutineScope,
        onResult: (ShareResult) -> Unit
    ) {
        val syntheticIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        handleSharedIntent(syntheticIntent, scope, onResult)
    }
}
