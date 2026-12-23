package com.mohannedabuhassira.bookmarkme.core.data.save

import com.mohannedabuhassira.bookmarkme.core.storage.entity.BookmarkEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class SaveResultTest {

    @Test
    fun `a saved link's message names its site`() {
        // given
        val sut = SaveResult.Saved(BookmarkEntity(url = URL, title = "Robots", domain = "example.com"), "Example")

        // when
        val message = sut.message

        // then
        assertEquals("Saved a link from Example", message)
    }

    @Test
    fun `text without a link says so`() {
        // given
        val sut = SaveResult.NoLink

        // when
        val message = sut.message

        // then
        assertEquals("No link found to save", message)
    }

    private companion object {
        const val URL = "https://example.com/robots"
    }
}
