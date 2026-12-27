package com.mohannedabuhassira.bookmarkme.core.data.save

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject
import javax.inject.Singleton

/**
 * The bookmark to point out on the bookmarks screen: one just saved from the add screen, or one
 * whose "Saved" notification opened the app. Each request is taken once.
 */
@Singleton
class BookmarkHighlight @Inject constructor() {
    private val requested = MutableStateFlow<Long?>(null)

    val requests: Flow<Long> = requested.filterNotNull().onEach { requested.value = null }

    fun request(bookmarkId: Long) {
        requested.value = bookmarkId
    }
}
