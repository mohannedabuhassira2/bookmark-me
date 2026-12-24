package com.mohannedabuhassira.bookmarkme.features.bookmarks

import com.mohannedabuhassira.bookmarkme.core.model.Site
import com.mohannedabuhassira.bookmarkme.core.storage.entity.BookmarkEntity
import com.mohannedabuhassira.bookmarkme.core.storage.entity.SiteEntity

internal data class BookmarksUiState(
    val isLoading: Boolean = true,
    val totalCount: Int = 0,
    val tabs: List<SiteTab> = emptyList(),
    val selectedDomain: String? = null,
    val searchQuery: String = "",
    val bookmarks: List<BookmarkItem> = emptyList(),
    val addLink: AddLinkState = AddLinkState()
)

internal data class AddLinkState(
    val isOpen: Boolean = false,
    val isSaving: Boolean = false,
    val error: String? = null,
    val testLinksProgress: Progress? = null
)

internal data class Progress(
    val done: Int,
    val total: Int
)

internal data class SiteTab(
    val site: Site,
    val count: Int
)

internal data class BookmarkItem(
    val bookmark: BookmarkEntity,
    val site: Site
) {
    val subtitle: String? =
        bookmark.description?.takeIf { it.isNotBlank() }
            ?: site.domain.takeIf { site.name != site.domain }
}

internal fun buildBookmarksUiState(
    bookmarks: List<BookmarkEntity>,
    sites: List<SiteEntity>,
    query: String,
    selectedDomain: String?,
    addLink: AddLinkState
): BookmarksUiState {
    val sitesByDomain = sites.associate { it.domain to it.toSite() }
    val tabs = buildTabs(bookmarks, sitesByDomain)
    val selected = selectedDomain?.takeIf { domain -> tabs.any { it.site.domain == domain } }
    val trimmedQuery = query.trim()

    return BookmarksUiState(
        isLoading = false,
        totalCount = bookmarks.size,
        tabs = tabs,
        selectedDomain = selected,
        searchQuery = query,
        bookmarks = bookmarks
            .filter { selected == null || it.domain == selected }
            .map { BookmarkItem(it, sitesByDomain.siteOf(it.domain)) }
            .filter { it.matches(trimmedQuery) },
        addLink = addLink
    )
}

private fun buildTabs(bookmarks: List<BookmarkEntity>, sitesByDomain: Map<String, Site>): List<SiteTab> =
    bookmarks
        .groupingBy { it.domain }
        .eachCount()
        .entries
        .sortedByDescending { it.value }
        .map { (domain, count) -> SiteTab(sitesByDomain.siteOf(domain), count) }

private fun BookmarkItem.matches(trimmedQuery: String): Boolean =
    trimmedQuery.isEmpty() || listOfNotNull(bookmark.title, bookmark.url, bookmark.description, site.name)
        .any { it.contains(trimmedQuery, ignoreCase = true) }

private fun Map<String, Site>.siteOf(domain: String): Site =
    this[domain] ?: Site(domain, domain, Site.DEFAULT_BRAND_COLOR_HEX)
