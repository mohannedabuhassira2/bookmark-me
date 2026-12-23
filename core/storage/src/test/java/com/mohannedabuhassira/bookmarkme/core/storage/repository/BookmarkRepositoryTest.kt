package com.mohannedabuhassira.bookmarkme.core.storage.repository

import com.mohannedabuhassira.bookmarkme.core.storage.dao.BookmarkDao
import com.mohannedabuhassira.bookmarkme.core.storage.entity.BookmarkEntity
import com.mohannedabuhassira.bookmarkme.core.storage.entity.SiteEntity
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.impl.annotations.MockK
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Before
import org.junit.Test

class BookmarkRepositoryTest {
    @MockK(relaxUnitFun = true)
    private lateinit var dao: BookmarkDao

    private lateinit var sut: BookmarkRepository

    @Before
    fun setUp() {
        MockKAnnotations.init(this)
        sut = BookmarkRepository(dao)
    }

    @Test
    fun `the bookmarks and sites are the ones saved`() {
        // given
        val bookmarks = flowOf(listOf(BOOKMARK))
        val sites = flowOf(listOf(SITE))
        every { dao.getAllBookmarks() } returns bookmarks
        every { dao.getAllSites() } returns sites

        // when
        val gotBookmarks = sut.getAllBookmarks()
        val gotSites = sut.getAllSites()

        // then
        assertSame(bookmarks, gotBookmarks)
        assertSame(sites, gotSites)
    }

    @Test
    fun `the bookmarks needing a preview and a site are looked up as saved`() = runTest {
        // given
        coEvery { dao.getBookmarksNeedingPreview() } returns listOf(BOOKMARK)
        coEvery { dao.getSite(DOMAIN) } returns SITE

        // when
        val needingPreview = sut.getBookmarksNeedingPreview()
        val site = sut.getSite(DOMAIN)

        // then
        assertEquals(listOf(BOOKMARK) to SITE, needingPreview to site)
    }

    @Test
    fun `an added bookmark gets the id it was saved under`() = runTest {
        // given
        coEvery { dao.insertBookmark(BOOKMARK) } returns 7

        // when
        val id = sut.addBookmark(BOOKMARK)

        // then
        assertEquals(7L, id)
    }

    @Test
    fun `bookmarks and sites are saved and updated`() = runTest {
        // when
        sut.updateBookmark(BOOKMARK)
        sut.saveSite(SITE)

        // then
        coVerify { dao.updateBookmark(BOOKMARK) }
        coVerify { dao.insertSite(SITE) }
    }

    @Test
    fun `deleting tells how many bookmarks were deleted`() = runTest {
        // given
        coEvery { dao.deleteBookmarkById(7) } returns 1
        coEvery { dao.deleteBookmarksByUrl(listOf(URL)) } returns 0

        // when
        val byId = sut.deleteBookmark(7)
        val byUrl = sut.deleteBookmarks(listOf(URL))

        // then
        assertEquals(1 to 0, byId to byUrl)
    }

    private companion object {
        const val DOMAIN = "example.com"
        const val URL = "https://example.com/robots"
        val BOOKMARK = BookmarkEntity(url = URL, title = "Robots", domain = DOMAIN)
        val SITE = SiteEntity(DOMAIN, "Example", 0L)
    }
}
