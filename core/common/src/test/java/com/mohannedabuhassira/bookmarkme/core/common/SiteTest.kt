package com.mohannedabuhassira.bookmarkme.core.common

import org.junit.Assert.assertEquals
import org.junit.Test

class SiteTest {

    @Test
    fun `a publisher that names the site is kept`() {
        // given
        val publishers = mapOf(
            "theverge.com" to "The Verge",
            "developer.android.com" to "Android Developers",
            "bbc.co.uk" to "BBC News",
            "x.com" to "X",
            "youtube.com" to "YouTube"
        )

        // when
        val names = publishers.mapValues { (domain, publisher) -> Site.nameOf(domain, publisher) }

        // then
        assertEquals(publishers, names)
    }

    @Test
    fun `a publisher that doesn't name the site gives a name from the domain`() {
        // given
        val publishers = listOf(
            "facebook.com" to "تشات جي بي تي ميعرفش حاجة",
            "facebook.com" to "log in or sign up",
            "x.com" to "Excellent post"
        )

        // when
        val names = publishers.map { (domain, publisher) -> Site.nameOf(domain, publisher) }

        // then
        assertEquals(listOf("Facebook", "Facebook", "X"), names)
    }

    @Test
    fun `no publisher gives a name from the domain`() {
        // given
        val domains = listOf("en.wikipedia.org", "amazon.com", "bbc.co.uk", "localhost")

        // when
        val names = domains.map { Site.nameOf(it, null) }

        // then
        assertEquals(listOf("Wikipedia", "Amazon", "Bbc", "Localhost"), names)
    }

    @Test
    fun `the www and mobile prefixes are dropped from a host`() {
        // given
        val hosts = listOf("www.youtube.com", "m.youtube.com", "YouTube.com", "music.youtube.com")

        // when
        val domains = hosts.map { Site.domainOf(it) }

        // then
        assertEquals(listOf("youtube.com", "youtube.com", "youtube.com", "music.youtube.com"), domains)
    }

    @Test
    fun `an unknown site is named after its domain with the default brand color`() {
        // given
        val domain = "example.com"

        // when
        val site = Site.unknown(domain)

        // then
        assertEquals(Site(domain, domain, Site.DEFAULT_BRAND_COLOR_HEX), site)
    }

    @Test
    fun `the favicon url asks for the site's domain`() {
        // given
        val site = Site.unknown("theverge.com")

        // when
        val url = site.faviconUrl

        // then
        assertEquals("https://www.google.com/s2/favicons?domain=theverge.com&sz=128", url)
    }
}
