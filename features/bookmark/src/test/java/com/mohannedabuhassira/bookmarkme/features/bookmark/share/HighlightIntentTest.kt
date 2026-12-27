package com.mohannedabuhassira.bookmarkme.features.bookmark.share

import android.content.Intent
import com.mohannedabuhassira.bookmarkme.core.data.save.BookmarkHighlight
import io.mockk.MockKAnnotations
import io.mockk.impl.annotations.RelaxedMockK
import io.mockk.verify
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class HighlightIntentTest {
    @RelaxedMockK
    private lateinit var sut: BookmarkHighlight

    @Before
    fun setUp() {
        MockKAnnotations.init(this)
    }

    @Test
    fun `an intent naming a bookmark asks to highlight it`() {
        // when
        sut.handle(Intent().highlighting(7))

        // then
        verify { sut.request(7) }
    }

    @Test
    fun `an intent naming no bookmark asks for nothing`() {
        // when
        sut.handle(Intent())

        // then
        verify(exactly = 0) { sut.request(any()) }
    }
}
