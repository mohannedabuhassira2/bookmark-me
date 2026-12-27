package com.mohannedabuhassira.bookmarkme.features.bookmark.share

import android.content.Intent
import com.mohannedabuhassira.bookmarkme.core.data.save.BookmarkHighlight

private const val EXTRA_BOOKMARK_ID = "com.mohannedabuhassira.bookmarkme.HIGHLIGHT_BOOKMARK_ID"
private const val NO_BOOKMARK = -1L

/** Asks to highlight the bookmark a "Saved" notification's intent names, if it names one. */
fun BookmarkHighlight.handle(intent: Intent) {
    val id = intent.getLongExtra(EXTRA_BOOKMARK_ID, NO_BOOKMARK)
    if (id != NO_BOOKMARK) {
        request(id)
    }
}

internal fun Intent.highlighting(bookmarkId: Long): Intent = putExtra(EXTRA_BOOKMARK_ID, bookmarkId)
