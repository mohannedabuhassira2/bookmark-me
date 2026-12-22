package com.mohannedabuhassira.bookmarkme.features.share

import okhttp3.HttpUrl.Companion.toHttpUrl
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class LinksTest {

    @Test
    fun `the first link in shared text is found`() {
        // given
        val text = "Look at this https://www.theverge.com/tech/123?ref=share and https://x.com/post"

        // when
        val link = Links.firstIn(text)

        // then
        assertEquals("https://www.theverge.com/tech/123?ref=share".toHttpUrl(), link)
    }

    @Test
    fun `a link with non-ASCII characters is found whole`() {
        // given
        val text = "اقرأ هذا https://ar.wikipedia.org/wiki/مصر"

        // when
        val link = Links.firstIn(text)

        // then
        assertEquals("https://ar.wikipedia.org/wiki/مصر".toHttpUrl(), link)
    }

    @Test
    fun `a link without a scheme is passed over for one with`() {
        // given
        val text = "Not theverge.com but HTTPS://example.com/post"

        // when
        val link = Links.firstIn(text)

        // then
        assertEquals("https://example.com/post".toHttpUrl(), link)
    }

    @Test
    fun `text without a web link gives none`() {
        // given
        val texts = listOf(null, "", "   ", "no link here", "only theverge.com", "ftp://files.example.com")

        // when
        val links = texts.map { Links.firstIn(it) }

        // then
        assertEquals(List(texts.size) { null }, links)
    }
}
