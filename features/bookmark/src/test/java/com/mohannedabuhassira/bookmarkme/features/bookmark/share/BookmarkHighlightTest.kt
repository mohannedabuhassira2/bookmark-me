package com.mohannedabuhassira.bookmarkme.features.bookmark.share

import android.content.Intent
import com.mohannedabuhassira.bookmarkme.features.bookmark.share.BookmarkHighlight.Companion.highlighting
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withTimeoutOrNull
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class BookmarkHighlightTest {

    private lateinit var sut: BookmarkHighlight

    @Before
    fun setUp() {
        sut = BookmarkHighlight()
    }

    @Test
    fun `an intent naming a bookmark asks to highlight it`() = runTest {
        // when
        sut.handle(Intent().highlighting(7))

        // then
        assertEquals(7L, sut.requests.first())
    }

    @Test
    fun `a highlight is taken only once`() = runTest {
        // given
        sut.handle(Intent().highlighting(7))
        sut.requests.first()

        // when
        val again = withTimeoutOrNull(100) { sut.requests.firstOrNull() }

        // then
        assertNull(again)
    }

    @Test
    fun `an intent naming no bookmark asks for nothing`() = runTest {
        // when
        sut.handle(Intent())

        // then
        assertNull(withTimeoutOrNull(100) { sut.requests.firstOrNull() })
    }
}
