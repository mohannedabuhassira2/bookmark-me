package com.mohannedabuhassira.bookmarkme.features.bookmarks

import com.mohannedabuhassira.bookmarkme.core.model.Site
import com.mohannedabuhassira.bookmarkme.core.storage.entity.BookmarkEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class BookmarksUiStateTest {
    @Test
    fun `there's a tab per site, most bookmarked first`() {
        // given
        val bookmarks = listOf(bookmark(1, YOUTUBE), bookmark(2, VERGE), bookmark(3, VERGE))

        // when
        val state = build(bookmarks)

        // then
        assertFalse(state.isLoading)
        assertEquals(3, state.totalCount)
        assertEquals(listOf(SiteTab(VERGE, 2), SiteTab(YOUTUBE, 1)), state.tabs)
    }

    @Test
    fun `a selected site shows only its bookmarks`() {
        // given
        val bookmarks = listOf(bookmark(1, YOUTUBE), bookmark(2, VERGE))

        // when
        val state = build(bookmarks, selectedDomain = YOUTUBE.domain)

        // then
        assertEquals(YOUTUBE.domain, state.selectedDomain)
        assertEquals(listOf(1L), state.bookmarks.map { it.bookmark.id })
    }

    @Test
    fun `a selected site with no bookmarks left counts as no selection`() {
        // given
        val bookmarks = listOf(bookmark(1, VERGE))

        // when
        val state = build(bookmarks, selectedDomain = YOUTUBE.domain)

        // then
        assertNull(state.selectedDomain)
        assertEquals(listOf(1L), state.bookmarks.map { it.bookmark.id })
    }

    @Test
    fun `search matches the title, url, description and site name, ignoring case and spaces`() {
        // given
        val bookmarks = listOf(
            bookmark(1, title = "Humanoid Robots"),
            bookmark(2, url = "https://theverge.com/robots-week"),
            bookmark(3, description = "All about ROBOTS"),
            bookmark(4, Site("robots.com", "Robots Inc", 0L)),
            bookmark(5, title = "Gaming")
        )

        // when
        val state = build(bookmarks, query = "  robots ")

        // then
        assertEquals(listOf(1L, 2L, 3L, 4L), state.bookmarks.map { it.bookmark.id })
        assertEquals("  robots ", state.searchQuery)
    }

    @Test
    fun `a site with nothing saved about it is named after its domain`() {
        // given
        val bookmarks = listOf(bookmark(1, VERGE))

        // when
        val state = build(bookmarks, sites = emptyList())

        // then
        assertEquals(Site(VERGE.domain, VERGE.domain, Site.DEFAULT_BRAND_COLOR_HEX), state.bookmarks.single().site)
    }

    @Test
    fun `the subtitle is the description, or the domain when the site has a name of its own`() {
        // given
        val unnamed = Site("example.com", "example.com", 0L)

        // when
        val subtitles = listOf(
            item(1, VERGE, description = "A description"),
            item(2, VERGE, description = " "),
            item(3, unnamed)
        ).map { it.subtitle }

        // then
        assertEquals(listOf("A description", VERGE.domain, null), subtitles)
    }

    private fun build(
        bookmarks: List<BookmarkEntity>,
        sites: List<Site> = listOf(VERGE, YOUTUBE, Site("robots.com", "Robots Inc", 0L)),
        query: String = "",
        selectedDomain: String? = null
    ) = buildBookmarksUiState(bookmarks, sites.map { it.toEntity() }, query, selectedDomain, AddLinkState())
}
