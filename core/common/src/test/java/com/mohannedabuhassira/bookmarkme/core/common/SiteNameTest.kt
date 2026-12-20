package com.mohannedabuhassira.bookmarkme.core.common

import org.junit.Assert.assertEquals
import org.junit.Test

class SiteNameTest {

    @Test
    fun `a publisher that names the site is kept`() {
        assertEquals("The Verge", Site.nameOf("theverge.com", "The Verge"))
        assertEquals("Android Developers", Site.nameOf("developer.android.com", "Android Developers"))
        assertEquals("BBC News", Site.nameOf("bbc.co.uk", "BBC News"))
        assertEquals("X", Site.nameOf("x.com", "X"))
        assertEquals("YouTube", Site.nameOf("youtube.com", "YouTube"))
    }

    @Test
    fun `a publisher that doesn't name the site gives a name from the domain`() {
        // A Facebook post's publisher comes from its title: the post's text.
        assertEquals("Facebook", Site.nameOf("facebook.com", "تشات جي بي تي ميعرفش حاجة"))
        assertEquals("Facebook", Site.nameOf("facebook.com", "log in or sign up"))
        assertEquals("X", Site.nameOf("x.com", "Excellent post"))
    }

    @Test
    fun `no publisher gives a name from the domain`() {
        assertEquals("Wikipedia", Site.nameOf("en.wikipedia.org", null))
        assertEquals("Amazon", Site.nameOf("amazon.com", null))
    }
}
