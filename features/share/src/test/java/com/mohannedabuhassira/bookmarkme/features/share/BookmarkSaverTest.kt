package com.mohannedabuhassira.bookmarkme.features.share

import com.mohannedabuhassira.bookmarkme.core.network.UrlMetadata
import com.mohannedabuhassira.bookmarkme.core.network.UrlMetadataFetcher
import com.mohannedabuhassira.bookmarkme.core.storage.entity.BookmarkEntity
import com.mohannedabuhassira.bookmarkme.core.storage.entity.SiteEntity
import com.mohannedabuhassira.bookmarkme.core.storage.repository.BookmarkRepository
import com.mohannedabuhassira.bookmarkme.features.share.retry.PreviewRetries
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.impl.annotations.MockK
import io.mockk.impl.annotations.RelaxedMockK
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import okhttp3.HttpUrl.Companion.toHttpUrl
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class BookmarkSaverTest {

    @MockK
    private lateinit var fetcher: UrlMetadataFetcher

    @RelaxedMockK
    private lateinit var repository: BookmarkRepository

    @MockK
    private lateinit var siteColorExtractor: SiteColorExtractor

    @RelaxedMockK
    private lateinit var previewRetries: PreviewRetries

    private lateinit var sut: BookmarkSaver

    @Before
    fun setUp() {
        MockKAnnotations.init(this)
        coEvery { repository.getSite(DOMAIN) } returns SiteEntity(DOMAIN, "Example", 0L)
        sut = BookmarkSaver(fetcher, repository, siteColorExtractor, previewRetries)
    }

    @Test
    fun `a page that can't be fetched is saved to be retried`() = runTest {
        // given
        coEvery { fetcher.fetchMetadata(URL.toHttpUrl()) } returns metadata(title = null)

        // when
        sut.save(URL)

        // then
        coVerify { repository.addBookmark(match { it.needsPreview && it.title == URL }) }
        verify { previewRetries.schedule() }
    }

    @Test
    fun `a fetched page isn't retried`() = runTest {
        // given
        coEvery { fetcher.fetchMetadata(URL.toHttpUrl()) } returns metadata(title = "Robots")

        // when
        sut.save(URL)

        // then
        coVerify { repository.addBookmark(match { !it.needsPreview }) }
        verify(exactly = 0) { previewRetries.schedule() }
    }

    @Test
    fun `a retried preview updates its bookmark, keeping its id and save time`() = runTest {
        // given
        coEvery { repository.getBookmarksNeedingPreview() } returns listOf(SAVED)
        coEvery { fetcher.fetchMetadata(URL.toHttpUrl()) } returns metadata(title = "Robots")

        // when
        val done = sut.retryMissingPreviews()

        // then
        assertTrue(done)
        coVerify {
            repository.updateBookmark(match {
                it.id == SAVED.id && it.createdAt == SAVED.createdAt && it.title == "Robots" && !it.needsPreview
            })
        }
    }

    @Test
    fun `a preview that still can't be fetched is left to the next retry`() = runTest {
        // given
        coEvery { repository.getBookmarksNeedingPreview() } returns listOf(SAVED)
        coEvery { fetcher.fetchMetadata(URL.toHttpUrl()) } returns metadata(title = null)

        // when
        val done = sut.retryMissingPreviews()

        // then
        assertFalse(done)
        coVerify(exactly = 0) { repository.updateBookmark(any()) }
    }

    private fun metadata(title: String?) = UrlMetadata(
        url = URL,
        domain = DOMAIN,
        siteNameFromDomain = "Example",
        title = title
    )

    private companion object {
        const val URL = "https://example.com/robots"
        const val DOMAIN = "example.com"
        val SAVED = BookmarkEntity(id = 7, url = URL, title = URL, domain = DOMAIN, createdAt = 1_000, needsPreview = true)
    }
}
