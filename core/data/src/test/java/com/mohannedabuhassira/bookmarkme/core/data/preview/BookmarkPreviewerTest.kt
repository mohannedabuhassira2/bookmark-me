package com.mohannedabuhassira.bookmarkme.core.data.preview

import com.mohannedabuhassira.bookmarkme.core.model.Site
import com.mohannedabuhassira.bookmarkme.core.network.UrlMetadata
import com.mohannedabuhassira.bookmarkme.core.network.UrlMetadataFetcher
import com.mohannedabuhassira.bookmarkme.core.storage.entity.SiteEntity
import com.mohannedabuhassira.bookmarkme.core.storage.repository.BookmarkRepository
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.impl.annotations.MockK
import kotlinx.coroutines.test.runTest
import okhttp3.HttpUrl.Companion.toHttpUrl
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test

class BookmarkPreviewerTest {

    @MockK
    private lateinit var fetcher: UrlMetadataFetcher

    @MockK
    private lateinit var repository: BookmarkRepository

    private lateinit var sut: BookmarkPreviewer

    @Before
    fun setUp() {
        MockKAnnotations.init(this)
        sut = BookmarkPreviewer(fetcher, repository)
    }

    @Test
    fun `a new site is previewed with the page's name and the default color`() = runTest {
        // given
        coEvery { fetcher.fetchMetadata(LINK) } returns metadata(siteName = "The Verge")
        coEvery { repository.getSite(DOMAIN) } returns null

        // when
        val preview = sut.preview(LINK)

        // then
        assertEquals(
            BookmarkPreview(Site(DOMAIN, "The Verge", Site.DEFAULT_BRAND_COLOR_HEX), "Robots", "About robots", IMAGE),
            preview
        )
    }

    @Test
    fun `a saved site keeps its color, and its name when the page gives none`() = runTest {
        // given
        coEvery { fetcher.fetchMetadata(LINK) } returns metadata(siteName = null)
        coEvery { repository.getSite(DOMAIN) } returns SiteEntity(DOMAIN, "The Verge", 0xFF5000F8L)

        // when
        val preview = sut.preview(LINK)

        // then
        assertEquals(Site(DOMAIN, "The Verge", 0xFF5000F8L), preview.site)
    }

    @Test
    fun `a page that couldn't be read isn't loaded and nothing is saved`() = runTest {
        // given
        coEvery { fetcher.fetchMetadata(LINK) } returns metadata(siteName = null, title = null)
        coEvery { repository.getSite(DOMAIN) } returns null

        // when
        val preview = sut.preview(LINK)

        // then
        assertFalse(preview.isLoaded)
        assertEquals("Theverge", preview.site.name)
        coVerify(exactly = 0) { repository.saveSite(any()) }
        coVerify(exactly = 0) { repository.addBookmark(any()) }
    }

    private fun metadata(siteName: String?, title: String? = "Robots") = UrlMetadata(
        url = LINK.toString(),
        domain = DOMAIN,
        siteName = siteName,
        siteNameFromDomain = "Theverge",
        title = title,
        description = "About robots".takeIf { title != null },
        previewImageUrl = IMAGE.takeIf { title != null }
    )

    private companion object {
        const val DOMAIN = "theverge.com"
        const val IMAGE = "https://theverge.com/robots.jpg"
        val LINK = "https://www.theverge.com/robots".toHttpUrl()
    }
}
