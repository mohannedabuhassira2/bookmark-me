package com.mohannedabuhassira.bookmarkme.core.storage.entity

import com.mohannedabuhassira.bookmarkme.core.model.Site
import org.junit.Assert.assertEquals
import org.junit.Test

class SiteEntityTest {
    @Test
    fun `a saved site becomes the site it was saved from`() {
        // given
        val sut = SiteEntity(domain = "example.com", name = "Example", brandColorHex = 0xFF112233)

        // when
        val site = sut.toSite()

        // then
        assertEquals(Site("example.com", "Example", 0xFF112233), site)
    }
}
