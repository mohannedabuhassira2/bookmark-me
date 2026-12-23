package com.mohannedabuhassira.bookmarkme.core.data.save

import com.mohannedabuhassira.bookmarkme.core.storage.entity.BookmarkEntity

sealed interface SaveResult {
    data class Saved(val bookmark: BookmarkEntity, val siteName: String) : SaveResult
    data object NoLink : SaveResult
}

/** What to tell the user after a save. */
val SaveResult.message: String
    get() = when (this) {
        is SaveResult.Saved -> "Saved a link from $siteName"
        SaveResult.NoLink -> "No link found to save"
    }
