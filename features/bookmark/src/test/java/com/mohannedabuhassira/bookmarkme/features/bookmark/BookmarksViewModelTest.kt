package com.mohannedabuhassira.bookmarkme.features.bookmark

import androidx.compose.runtime.snapshots.Snapshot
import com.mohannedabuhassira.bookmarkme.core.storage.repository.BookmarkRepository
import com.mohannedabuhassira.bookmarkme.features.bookmark.share.BookmarkHighlight
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.impl.annotations.MockK
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BookmarksViewModelTest {
    @MockK
    private lateinit var repository: BookmarkRepository

    private val bookmarkHighlight = BookmarkHighlight()

    private lateinit var sut: BookmarksViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        MockKAnnotations.init(this)
        every { repository.getAllBookmarks() } returns flowOf(listOf(bookmark(1, VERGE, "Robots"), bookmark(2, YOUTUBE, "Gaming")))
        every { repository.getAllSites() } returns flowOf(listOf(VERGE.toEntity(), YOUTUBE.toEntity()))
        sut = BookmarksViewModel(repository, bookmarkHighlight)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `the state has the saved bookmarks and a tab per site`() = runTest {
        // when
        val state = sut.uiState.first { !it.isLoading }

        // then
        assertEquals(listOf(1L, 2L), state.bookmarks.map { it.bookmark.id })
        assertEquals(listOf(VERGE, YOUTUBE), state.tabs.map { it.site })
    }

    @Test
    fun `selecting the selected site again shows all bookmarks`() = runTest {
        // given
        sut.selectSite(YOUTUBE.domain)
        sut.uiState.first { it.selectedDomain == YOUTUBE.domain }

        // when
        sut.selectSite(YOUTUBE.domain)

        // then
        val state = sut.uiState.first { !it.isLoading && it.selectedDomain == null }
        assertEquals(2, state.bookmarks.size)
    }

    @Test
    fun `searching filters the bookmarks`() = runTest {
        // when
        sut.updateSearchQuery("robots")
        Snapshot.sendApplyNotifications()

        // then
        assertEquals("robots", sut.searchQuery)
        val state = sut.uiState.first { it.searchQuery == "robots" }
        assertEquals(listOf(1L), state.bookmarks.map { it.bookmark.id })
    }

    @Test
    fun `deleting a bookmark deletes it from the repository`() = runTest {
        // given
        coEvery { repository.deleteBookmark(1) } returns 1

        // when
        sut.deleteBookmark(1)

        // then
        coVerify { repository.deleteBookmark(1) }
    }

    @Test
    fun `asking to add sends an add request`() = runTest {
        // when
        sut.requestAdd()

        // then
        sut.addRequests.first()
    }

    @Test
    fun `a highlighted bookmark shows among all bookmarks`() = runTest {
        // given
        sut.selectSite(YOUTUBE.domain)
        sut.updateSearchQuery("gaming")

        // when
        bookmarkHighlight.request(1)
        Snapshot.sendApplyNotifications()

        // then
        val state = sut.uiState.first { it.highlightedId == 1L && it.searchQuery.isEmpty() }
        assertEquals(null, state.selectedDomain)
        assertEquals(listOf(1L, 2L), state.bookmarks.map { it.bookmark.id })
    }

    @Test
    fun `ending the highlight clears it`() = runTest {
        // given
        bookmarkHighlight.request(1)
        sut.uiState.first { it.highlightedId == 1L }

        // when
        sut.endHighlight()

        // then
        sut.uiState.first { !it.isLoading && it.highlightedId == null }
    }
}
