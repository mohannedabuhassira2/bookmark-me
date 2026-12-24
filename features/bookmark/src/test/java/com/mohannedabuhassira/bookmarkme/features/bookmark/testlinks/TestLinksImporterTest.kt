package com.mohannedabuhassira.bookmarkme.features.bookmark.testlinks

import com.mohannedabuhassira.bookmarkme.core.data.save.BookmarkSaver
import com.mohannedabuhassira.bookmarkme.core.data.save.SaveResult
import com.mohannedabuhassira.bookmarkme.core.storage.repository.BookmarkRepository
import com.mohannedabuhassira.bookmarkme.features.bookmark.bookmark
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class TestLinksImporterTest {
    @MockK
    private lateinit var repository: BookmarkRepository

    @MockK
    private lateinit var bookmarkSaver: BookmarkSaver

    private lateinit var sut: TestLinksImporter

    @Before
    fun setUp() {
        MockKAnnotations.init(this)
        sut = TestLinksImporter(repository, bookmarkSaver)
    }

    @Test
    fun `test links already saved aren't saved again`() = runTest {
        // given
        val saved = ALL_URLS.take(2)
        every { repository.getAllBookmarks() } returns flowOf(saved.mapIndexed { index, url -> bookmark(index.toLong(), url = url) })

        // when
        val unsaved = sut.unsaved()

        // then
        assertEquals(ALL_URLS.drop(2), unsaved)
    }

    @Test
    fun `saving counts the links saved and reports each one done`() = runTest {
        // given
        val urls = listOf("https://a.com", "https://b.com", "no link")
        val onSaved = mockk<() -> Unit>(relaxed = true)
        coEvery { bookmarkSaver.save(any()) } returns SaveResult.Saved(bookmark(1), "Example")
        coEvery { bookmarkSaver.save("no link") } returns SaveResult.NoLink

        // when
        val saved = sut.save(urls, onSaved)

        // then
        assertEquals(2, saved)
        verify(exactly = 3) { onSaved() }
    }

    @Test
    fun `removing deletes every test link`() = runTest {
        // given
        coEvery { repository.deleteBookmarks(ALL_URLS) } returns 4

        // when
        val removed = sut.removeAll()

        // then
        assertEquals(4, removed)
    }

    private companion object {
        val ALL_URLS = TEST_LINKS.flatMap { [_, links] -> links.map { [_, url] -> url } }
    }
}
