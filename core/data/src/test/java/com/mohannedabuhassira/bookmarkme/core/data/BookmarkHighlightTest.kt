package com.mohannedabuhassira.bookmarkme.core.data.save

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withTimeoutOrNull
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class BookmarkHighlightTest {

    private lateinit var sut: BookmarkHighlight

    @Before
    fun setUp() {
        sut = BookmarkHighlight()
    }

    @Test
    fun `a requested bookmark is handed over`() = runTest {
        // when
        sut.request(7)

        // then
        assertEquals(7L, sut.requests.first())
    }

    @Test
    fun `a highlight is taken only once`() = runTest {
        // given
        sut.request(7)
        sut.requests.first()

        // when
        val again = withTimeoutOrNull(100) { sut.requests.firstOrNull() }

        // then
        assertNull(again)
    }

    @Test
    fun `nothing requested hands over nothing`() = runTest {
        // when
        val requested = withTimeoutOrNull(100) { sut.requests.firstOrNull() }

        // then
        assertNull(requested)
    }
}
