package com.mohannedabuhassira.bookmarkme.core.model

import okhttp3.HttpUrl.Companion.toHttpUrl
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SiteTest {

    @Test
    fun `the domain is the host without the www prefix`() {
        // given
        val urls = listOf(
            "https://www.youtube.com/watch?v=1",
            "https://YouTube.com/",
            "https://music.youtube.com/playlist"
        ).map { it.toHttpUrl() }

        // when
        val domains = urls.map { Site.domainOf(it) }

        // then
        assertEquals(listOf("youtube.com", "youtube.com", "music.youtube.com"), domains)
    }

    @Test
    fun `an unknown site is named after its domain with the default brand color`() {
        // given
        val url = "https://www.example.com/post".toHttpUrl()

        // when
        val site = Site.unknown(url)

        // then
        assertEquals(site, Site("example.com", "example.com", Site.DEFAULT_BRAND_COLOR_HEX))
    }

    @Test
    fun `the favicon url asks for the site's domain`() {
        // given
        val site = Site.unknown("https://www.theverge.com/tech/123".toHttpUrl())

        // when
        val url = site.faviconUrl

        // then
        assertEquals("https://www.google.com/s2/favicons?domain=theverge.com&sz=128".toHttpUrl(), url)
    }

    @Test
    fun `a site can only be made with a domain`() {
        // given
        val notDomains = listOf("", "YouTube.com", "youtube.com/watch", "https://youtube.com", "you tube.com")

        // when
        val failures = notDomains.map { runCatching { Site(it, "YouTube", Site.DEFAULT_BRAND_COLOR_HEX) }.exceptionOrNull() }

        // then
        assertTrue(failures.all { it is IllegalArgumentException })
    }
}
