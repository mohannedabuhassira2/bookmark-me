package com.mohannedabuhassira.bookmarkme.core.storage.dao

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.mohannedabuhassira.bookmarkme.core.storage.database.BookmarkDatabase
import com.mohannedabuhassira.bookmarkme.core.storage.entity.BookmarkEntity
import com.mohannedabuhassira.bookmarkme.core.storage.entity.SiteEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class BookmarkDaoTest {
    private lateinit var database: BookmarkDatabase
    private lateinit var sut: BookmarkDao

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), BookmarkDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        sut = database.bookmarkDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `bookmarks come newest first, then by the last added`() = runTest {
        // given
        sut.insertBookmark(bookmark(url = OLD, createdAt = 1))
        sut.insertBookmark(bookmark(url = NEW, createdAt = 2))
        sut.insertBookmark(bookmark(url = NEW_TOO, createdAt = 2))

        // when
        val bookmarks = sut.getAllBookmarks().first()

        // then
        assertEquals(listOf(NEW_TOO, NEW, OLD), bookmarks.map { it.url })
    }

    @Test
    fun `only bookmarks without a preview are retried`() = runTest {
        // given
        sut.insertBookmark(bookmark(url = OLD))
        sut.insertBookmark(bookmark(url = NEW, needsPreview = true))

        // when
        val bookmarks = sut.getBookmarksNeedingPreview()

        // then
        assertEquals(listOf(NEW), bookmarks.map { it.url })
    }

    @Test
    fun `an updated bookmark keeps its id`() = runTest {
        // given
        val id = sut.insertBookmark(bookmark(url = OLD, needsPreview = true))

        // when
        sut.updateBookmark(bookmark(url = OLD).copy(id = id, title = "Robots"))

        // then
        assertEquals(listOf(id to "Robots"), sut.getAllBookmarks().first().map { it.id to it.title })
    }

    @Test
    fun `bookmarks are deleted by id and by url`() = runTest {
        // given
        val id = sut.insertBookmark(bookmark(url = OLD))
        sut.insertBookmark(bookmark(url = NEW))
        sut.insertBookmark(bookmark(url = NEW_TOO))

        // when
        val byId = sut.deleteBookmarkById(id)
        val byUrl = sut.deleteBookmarksByUrl(listOf(NEW, NEW_TOO))

        // then
        assertEquals(1 to 2, byId to byUrl)
        assertEquals(emptyList<BookmarkEntity>(), sut.getAllBookmarks().first())
    }

    @Test
    fun `a site saved again replaces the one saved before`() = runTest {
        // given
        sut.insertSite(SiteEntity(DOMAIN, "example", 0L))

        // when
        sut.insertSite(SiteEntity(DOMAIN, "Example", 1L))

        // then
        assertEquals(listOf(SiteEntity(DOMAIN, "Example", 1L)), sut.getAllSites().first())
    }

    @Test
    fun `a site is found by its domain`() = runTest {
        // given
        sut.insertSite(SiteEntity(DOMAIN, "Example", 1L))

        // when
        val found = sut.getSite(DOMAIN)
        val missing = sut.getSite("other.com")

        // then
        assertEquals(SiteEntity(DOMAIN, "Example", 1L) to null, found to missing)
    }

    @Test
    fun `the bookmarks are given again when one is added or updated`() = runTest {
        // given
        val emissions = Channel<List<String>>(Channel.UNLIMITED)
        val collecting = launch(Dispatchers.Default) {
            sut.getAllBookmarks().collect { bookmarks -> emissions.send(bookmarks.map { it.title }) }
        }
        assertEquals(emptyList<String>(), emissions.receive())

        // when
        val id = sut.insertBookmark(bookmark(url = OLD))
        val added = emissions.receive()
        sut.updateBookmark(bookmark(url = OLD).copy(id = id, title = "Robots"))
        val updated = emissions.receive()

        // then
        assertEquals(listOf(OLD) to listOf("Robots"), added to updated)
        collecting.cancel()
    }

    @Test
    fun `the sites are given again when one is saved`() = runTest {
        // given
        val emissions = Channel<List<String>>(Channel.UNLIMITED)
        val collecting = launch(Dispatchers.Default) {
            sut.getAllSites().collect { sites -> emissions.send(sites.map { it.name }) }
        }
        assertEquals(emptyList<String>(), emissions.receive())

        // when
        sut.insertSite(SiteEntity(DOMAIN, "Example", 0L))

        // then
        assertEquals(listOf("Example"), emissions.receive())
        collecting.cancel()
    }

    private fun bookmark(url: String, createdAt: Long = 0, needsPreview: Boolean = false) =
        BookmarkEntity(url = url, title = url, domain = DOMAIN, createdAt = createdAt, needsPreview = needsPreview)

    private companion object {
        const val DOMAIN = "example.com"
        const val OLD = "https://example.com/old"
        const val NEW = "https://example.com/new"
        const val NEW_TOO = "https://example.com/new-too"
    }
}
