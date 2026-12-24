package com.mohannedabuhassira.bookmarkme.features.bookmarks

import androidx.compose.runtime.snapshots.Snapshot
import com.mohannedabuhassira.bookmarkme.core.data.save.BookmarkSaver
import com.mohannedabuhassira.bookmarkme.core.data.save.SaveResult
import com.mohannedabuhassira.bookmarkme.core.storage.repository.BookmarkRepository
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.impl.annotations.MockK
import kotlinx.coroutines.CompletableDeferred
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
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BookmarksViewModelTest {
    @MockK
    private lateinit var repository: BookmarkRepository

    @MockK
    private lateinit var bookmarkSaver: BookmarkSaver

    @MockK
    private lateinit var testLinks: TestLinksImporter

    private lateinit var sut: BookmarksViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        MockKAnnotations.init(this)
        every { repository.getAllBookmarks() } returns flowOf(listOf(bookmark(1, VERGE, "Robots"), bookmark(2, YOUTUBE, "Gaming")))
        every { repository.getAllSites() } returns flowOf(listOf(VERGE.toEntity(), YOUTUBE.toEntity()))
        sut = BookmarksViewModel(repository, bookmarkSaver, testLinks)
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
    fun `a saved link closes the sheet and says where it's from`() = runTest {
        // given
        sut.setAddLinkOpen(true)
        coEvery { bookmarkSaver.save("https://theverge.com") } returns SaveResult.Saved(bookmark(3), "The Verge")

        // when
        sut.addLink("https://theverge.com")

        // then
        assertEquals("Saved a link from The Verge", sut.messages.first())
        assertEquals(AddLinkState(), sut.uiState.first { !it.isLoading }.addLink)
    }

    @Test
    fun `text without a link keeps the sheet open with an error`() = runTest {
        // given
        sut.setAddLinkOpen(true)
        coEvery { bookmarkSaver.save("no link") } returns SaveResult.NoLink

        // when
        sut.addLink("no link")

        // then
        val addLink = sut.uiState.first { it.addLink.error != null }.addLink
        assertEquals(AddLinkState(isOpen = true, error = "No link found to save"), addLink)
    }

    @Test
    fun `blank text isn't saved`() = runTest {
        // when
        sut.addLink("  ")

        // then
        coVerify(exactly = 0) { bookmarkSaver.save(any()) }
    }

    @Test
    fun `adding all test links counts each one and says how many were saved`() = runTest {
        // given
        val urls = listOf("https://a.com", "https://b.com", "https://c.com")
        coEvery { testLinks.unsaved() } returns urls
        coEvery { testLinks.save(urls, any()) } answers {
            repeat(urls.size) { secondArg<() -> Unit>().invoke() }
            2
        }

        // when
        sut.addAllTestLinks()

        // then
        assertEquals("Added 2 of 3 test links", sut.messages.first())
        assertNull(sut.uiState.first { !it.isLoading }.addLink.testLinksProgress)
    }

    @Test
    fun `test links already being added aren't added again, and closing the sheet keeps their progress`() = runTest {
        // given
        val urls = listOf("https://a.com", "https://b.com")
        val saving = CompletableDeferred<Int>()
        coEvery { testLinks.unsaved() } returns urls
        coEvery { testLinks.save(urls, any()) } coAnswers { saving.await() }
        sut.addAllTestLinks()

        // when
        sut.addAllTestLinks()
        sut.setAddLinkOpen(false)

        // then
        coVerify(exactly = 1) { testLinks.unsaved() }
        val addLink = sut.uiState.first { it.addLink.testLinksProgress != null }.addLink
        assertEquals(AddLinkState(isOpen = false, testLinksProgress = Progress(0, 2)), addLink)
        saving.complete(2)
    }

    @Test
    fun `removing the test links says how many were removed`() = runTest {
        // given
        coEvery { testLinks.removeAll() } returns 1

        // when
        sut.removeAllTestLinks()

        // then
        assertEquals("Removed 1 test link", sut.messages.first())
    }
}
