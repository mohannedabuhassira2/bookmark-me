package com.mohannedabuhassira.bookmarkme.core.common

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UrlUtilsTest {

    @Test
    fun `the first link in shared text is extracted`() {
        // given
        val text = "Look at this https://www.theverge.com/tech/123?ref=share and https://x.com/post"

        // when
        val url = UrlUtils.extractUrl(text)

        // then
        assertEquals("https://www.theverge.com/tech/123?ref=share", url)
    }

    @Test
    fun `text without a link gives none`() {
        // given
        val texts = listOf(null, "", "   ", "no link here", "ftp://files.example.com")

        // when
        val urls = texts.map { UrlUtils.extractUrl(it) }

        // then
        assertEquals(listOf(null, null, null, null, null), urls)
    }

    @Test
    fun `the host of a url is kept whole`() {
        // given
        val url = "https://www.youtube.com/watch?v=1"

        // when
        val host = UrlUtils.hostOf(url)

        // then
        assertEquals("www.youtube.com", host)
    }

    @Test
    fun `a url without a host is returned as is`() {
        // given
        val urls = listOf("not a url", "mailto:someone@example.com")

        // when
        val hosts = urls.map { UrlUtils.hostOf(it) }

        // then
        assertEquals(urls, hosts)
    }

    @Test
    fun `a link without a scheme isn't found`() {
        // given
        val text = "theverge.com"

        // when
        val url = UrlUtils.extractUrl(text)

        // then
        assertNull(url)
    }
}
