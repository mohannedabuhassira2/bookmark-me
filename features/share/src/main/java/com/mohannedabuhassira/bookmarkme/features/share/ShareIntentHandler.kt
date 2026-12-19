package com.mohannedabuhassira.bookmarkme.features.share

import android.content.Intent
import com.mohannedabuhassira.bookmarkme.core.common.Site
import com.mohannedabuhassira.bookmarkme.core.common.UrlUtils
import com.mohannedabuhassira.bookmarkme.core.network.UrlMetadataFetcher
import com.mohannedabuhassira.bookmarkme.core.storage.BookmarkEntity
import com.mohannedabuhassira.bookmarkme.core.storage.BookmarkRepository
import com.mohannedabuhassira.bookmarkme.core.storage.SiteEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

sealed class ShareResult {
    data class Success(val bookmark: BookmarkEntity) : ShareResult()
    data object NoUrlFound : ShareResult()
    data object InvalidIntent : ShareResult()
}

@Singleton
class ShareIntentHandler @Inject constructor(
    private val fetcher: UrlMetadataFetcher,
    private val repository: BookmarkRepository,
    private val siteColorExtractor: SiteColorExtractor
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

        scope.launch(Dispatchers.IO) {
            val metadata = fetcher.fetchMetadata(extractedUrl)
            val finalTitle = metadata.title ?: extractedUrl
            saveSite(metadata.domain, metadata.siteName)

            val bookmark = BookmarkEntity(
                url = extractedUrl,
                title = finalTitle,
                domain = metadata.domain,
                thumbnailUrl = metadata.previewImageUrl,
                description = metadata.description
            )

            val id = repository.addBookmark(bookmark)
            val savedBookmark = bookmark.copy(id = id)

            withContext(Dispatchers.Main) {
                onResult(ShareResult.Success(savedBookmark))
            }
        }
    }

    /**
     * Saves the site the first time one of its links is saved, with its brand color. Later saves
     * only fill in the name, when the first page didn't give one.
     */
    private suspend fun saveSite(domain: String, name: String?) {
        val saved = repository.getSite(domain)
        if (saved != null) {
            if (saved.name == domain && name != null) {
                repository.saveSite(saved.copy(name = name))
            }
            return
        }

        val site = Site(domain, name ?: domain, Site.DEFAULT_BRAND_COLOR_HEX)
        val brandColorHex = siteColorExtractor.brandColorHex(site)
        repository.saveSite(SiteEntity(site.domain, site.name, brandColorHex))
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
