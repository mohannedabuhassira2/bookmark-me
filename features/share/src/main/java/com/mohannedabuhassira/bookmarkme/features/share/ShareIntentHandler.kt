package com.mohannedabuhassira.bookmarkme.features.share

import android.content.Intent
import com.mohannedabuhassira.bookmarkme.core.common.UrlUtils
import com.mohannedabuhassira.bookmarkme.core.storage.BookmarkEntity
import com.mohannedabuhassira.bookmarkme.core.storage.BookmarkRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed class ShareResult {
    data class Success(val bookmark: BookmarkEntity) : ShareResult()
    data object NoUrlFound : ShareResult()
    data object InvalidIntent : ShareResult()
}

object ShareIntentHandler {

    fun handleSharedIntent(
        intent: Intent?,
        repository: BookmarkRepository,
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

        scope.launch(Dispatchers.IO) {
            val domain = UrlUtils.extractDomain(extractedUrl)

            val bookmark = BookmarkEntity(
                url = extractedUrl,
                title = extractedUrl,
                domain = domain
            )

            val id = repository.addBookmark(bookmark)
            val savedBookmark = bookmark.copy(id = id)

            withContext(Dispatchers.Main) {
                onResult(ShareResult.Success(savedBookmark))
            }
        }
    }
}
