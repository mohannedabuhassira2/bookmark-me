package com.mohannedabuhassira.bookmarkme.features.bookmarks.util

import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "en-rUS")
class SavedAgoTest {

    @Test
    fun `a recent save is shown as time ago`() {
        // given
        val ages = listOf(0L, SECOND * 30, MINUTE, MINUTE * 5, HOUR * 2, DAY, DAY * 3)

        // when
        val labels = ages.map { savedAgo(NOW - it, NOW) }

        // then
        assertEquals(
            listOf("just now", "just now", "1 minute ago", "5 minutes ago", "2 hours ago", "Yesterday", "3 days ago"),
            labels
        )
    }

    @Test
    fun `a save a week old or more is shown as its date`() {
        // given
        val savedAt = NOW - DAY * 8

        // when
        val label = savedAgo(savedAt, NOW)

        // then
        assertEquals("Dec 12, 2025", label)
    }

    private companion object {
        const val NOW = 1_766_250_000_000L
        const val SECOND = 1_000L
        const val MINUTE = SECOND * 60
        const val HOUR = MINUTE * 60
        const val DAY = HOUR * 24
    }
}
