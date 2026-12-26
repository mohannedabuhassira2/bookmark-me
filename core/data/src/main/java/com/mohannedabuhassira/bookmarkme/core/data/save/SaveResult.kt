package com.mohannedabuhassira.bookmarkme.core.data.save

import com.mohannedabuhassira.bookmarkme.core.storage.entity.BookmarkEntity

sealed interface SaveResult {
    data class Saved(val bookmark: BookmarkEntity, val siteName: String) : SaveResult
    data object NoLink : SaveResult
}
