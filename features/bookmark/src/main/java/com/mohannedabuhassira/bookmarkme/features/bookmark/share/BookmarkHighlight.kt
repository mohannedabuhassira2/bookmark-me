package com.mohannedabuhassira.bookmarkme.features.bookmark.share

import android.content.Intent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject
import javax.inject.Singleton

/**
 * The bookmark to point out when the app opens from its "Saved" notification. The notification's
 * intent names the bookmark, the activity hands the intent over, and the bookmarks screen takes it.
 */
@Singleton
class BookmarkHighlight @Inject constructor() {
    private val requested = MutableStateFlow<Long?>(null)

    internal val requests: Flow<Long> = requested.filterNotNull().onEach { requested.value = null }

    fun handle(intent: Intent) {
        val id = intent.getLongExtra(EXTRA_BOOKMARK_ID, NO_BOOKMARK)
        if (id != NO_BOOKMARK) {
            request(id)
        }
    }

    internal fun request(bookmarkId: Long) {
        requested.value = bookmarkId
    }

    internal companion object {
        private const val EXTRA_BOOKMARK_ID = "com.mohannedabuhassira.bookmarkme.HIGHLIGHT_BOOKMARK_ID"
        private const val NO_BOOKMARK = -1L

        fun Intent.highlighting(bookmarkId: Long): Intent = putExtra(EXTRA_BOOKMARK_ID, bookmarkId)
    }
}
