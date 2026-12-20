package com.mohannedabuhassira.bookmarkme.core.common

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.util.Locale
import java.util.TimeZone

class DateUtilsTest {
    private val defaultLocale = Locale.getDefault()
    private val defaultTimeZone = TimeZone.getDefault()

    @Before
    fun setUp() {
        Locale.setDefault(Locale.US)
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"))
    }

    @After
    fun tearDown() {
        Locale.setDefault(defaultLocale)
        TimeZone.setDefault(defaultTimeZone)
    }

    @Test
    fun `a recent save is shown as time ago`() {
        // given
        val now = 1_766_250_000_000L
        val ages = mapOf(
            0L to "Just now",
            SECOND * 59 to "Just now",
            MINUTE to "1m ago",
            MINUTE * 59 to "59m ago",
            HOUR to "1h ago",
            HOUR * 23 to "23h ago",
            DAY to "1d ago",
            DAY * 6 to "6d ago"
        )

        // when
        val labels = ages.mapValues { (age, _) -> DateUtils.formatTimestamp(now - age, now) }

        // then
        assertEquals(ages, labels)
    }

    @Test
    fun `a save a week old or more is shown as its date`() {
        // given
        val savedAt = 1_766_250_000_000L

        // when
        val label = DateUtils.formatTimestamp(savedAt, now = savedAt + DAY * 7)

        // then
        assertEquals("Dec 20, 2025", label)
    }

    private companion object {
        const val SECOND = 1_000L
        const val MINUTE = SECOND * 60
        const val HOUR = MINUTE * 60
        const val DAY = HOUR * 24
    }
}
