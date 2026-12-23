package com.mohannedabuhassira.bookmarkme.core.data.save

import com.mohannedabuhassira.bookmarkme.core.data.retry.PreviewRetries
import com.mohannedabuhassira.bookmarkme.core.network.UrlMetadata
import com.mohannedabuhassira.bookmarkme.core.network.UrlMetadataFetcher
import com.mohannedabuhassira.bookmarkme.core.storage.entity.BookmarkEntity
import com.mohannedabuhassira.bookmarkme.core.storage.entity.SiteEntity
import com.mohannedabuhassira.bookmarkme.core.storage.repository.BookmarkRepository
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.impl.annotations.MockK
import io.mockk.impl.annotations.RelaxedMockK
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import okhttp3.HttpUrl.Companion.toHttpUrl
import org.junit.Assert.assertEquals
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
    fun `text without a link isn't fetched or saved`() = runTest {
        // when
        val result = sut.save("no link here")

        // then
        assertEquals(SaveResult.NoLink, result)
        coVerify(exactly = 0) { fetcher.fetchMetadata(any()) }
        coVerify(exactly = 0) { repository.addBookmark(any()) }
    }

    @Test
    fun `a site's first bookmark saves the site with its brand color`() = runTest {
        // given
        coEvery { repository.getSite(DOMAIN) } returns null
        coEvery { siteColorExtractor.brandColorHex(any()) } returns BRAND_COLOR
        coEvery { fetcher.fetchMetadata(URL.toHttpUrl()) } returns metadata(title = "Robots", siteName = "Example")

        // when
        val result = sut.save(URL)

        // then
        coVerify { repository.saveSite(SiteEntity(DOMAIN, "Example", BRAND_COLOR)) }
        assertEquals("Example", (result as SaveResult.Saved).siteName)
    }

    @Test
    fun `a site without a name of its own is named after its domain`() = runTest {
        // given
        coEvery { repository.getSite(DOMAIN) } returns null
        coEvery { siteColorExtractor.brandColorHex(any()) } returns BRAND_COLOR
        coEvery { fetcher.fetchMetadata(URL.toHttpUrl()) } returns metadata(title = "Robots")

        // when
        sut.save(URL)

        // then
        coVerify { repository.saveSite(SiteEntity(DOMAIN, NAME_FROM_DOMAIN, BRAND_COLOR)) }
    }

    @Test
    fun `a saved site is renamed when the page gives its name`() = runTest {
        // given
        coEvery { fetcher.fetchMetadata(URL.toHttpUrl()) } returns metadata(title = "Robots", siteName = "Example News")

        // when
        sut.save(URL)

        // then
        coVerify { repository.saveSite(SiteEntity(DOMAIN, "Example News", 0L)) }
        coVerify(exactly = 0) { siteColorExtractor.brandColorHex(any()) }
    }

    @Test
    fun `a saved site keeps its name when the page gives none`() = runTest {
        // given
        coEvery { fetcher.fetchMetadata(URL.toHttpUrl()) } returns metadata(title = "Robots")

        // when
        val result = sut.save(URL)

        // then
        coVerify(exactly = 0) { repository.saveSite(any()) }
        assertEquals("Example", (result as SaveResult.Saved).siteName)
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

    @Test
    fun `a preview that still can't be fetched doesn't hold back the others`() = runTest {
        // given
        coEvery { repository.getBookmarksNeedingPreview() } returns listOf(SAVED, SAVED_ELSEWHERE)
        coEvery { fetcher.fetchMetadata(URL.toHttpUrl()) } returns metadata(title = null)
        coEvery { fetcher.fetchMetadata(OTHER_URL.toHttpUrl()) } returns metadata(title = "Other", url = OTHER_URL)

        // when
        val done = sut.retryMissingPreviews()

        // then
        assertFalse(done)
        coVerify(exactly = 1) { repository.updateBookmark(any()) }
        coVerify { repository.updateBookmark(match { it.id == SAVED_ELSEWHERE.id && it.title == "Other" }) }
    }

    private fun metadata(title: String?, siteName: String? = null, url: String = URL) = UrlMetadata(
        url = url,
        domain = DOMAIN,
        siteName = siteName,
        siteNameFromDomain = NAME_FROM_DOMAIN,
        title = title
    )

    private companion object {
        const val URL = "https://example.com/robots"
        const val DOMAIN = "example.com"
        const val OTHER_URL = "https://example.com/other"
        const val NAME_FROM_DOMAIN = "Example.com"
        const val BRAND_COLOR = 0xFF112233
        val SAVED = BookmarkEntity(id = 7, url = URL, title = URL, domain = DOMAIN, createdAt = 1_000, needsPreview = true)
        val SAVED_ELSEWHERE = BookmarkEntity(id = 8, url = OTHER_URL, title = OTHER_URL, domain = DOMAIN, createdAt = 2_000, needsPreview = true)
    }
}
