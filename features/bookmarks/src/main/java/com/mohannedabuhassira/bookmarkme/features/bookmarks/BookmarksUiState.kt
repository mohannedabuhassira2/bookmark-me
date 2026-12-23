package com.mohannedabuhassira.bookmarkme.features.bookmarks

import com.mohannedabuhassira.bookmarkme.core.model.Site
import com.mohannedabuhassira.bookmarkme.core.storage.entity.BookmarkEntity

data class BookmarksUiState(
    val isLoading: Boolean = true,
    val totalCount: Int = 0,
    val tabs: List<SiteTab> = emptyList(),
    val selectedDomain: String? = null,
    val searchQuery: String = "",
    val bookmarks: List<BookmarkItem> = emptyList(),
    val addLink: AddLinkState = AddLinkState()
)

data class AddLinkState(
    val isOpen: Boolean = false,
    val isSaving: Boolean = false,
    /** Why the last save failed, e.g. there was no link in the text. */
    val error: String? = null,
    /** While all test links are being saved: how many are done, out of how many. */
    val testLinksProgress: Progress? = null
)

data class Progress(
    val done: Int,
    val total: Int
)

data class SiteTab(
    val site: Site,
    val count: Int
)

data class BookmarkItem(
    val bookmark: BookmarkEntity,
    val site: Site
) {
    val subtitle: String? =
        bookmark.description?.takeIf { it.isNotBlank() }
            ?: site.domain.takeIf { site.name != site.domain }

    fun matches(query: String): Boolean {
        return query.isBlank() || listOfNotNull(bookmark.title, bookmark.url, bookmark.description, site.name)
            .any { it.contains(query.trim(), ignoreCase = true) }
    }
}
