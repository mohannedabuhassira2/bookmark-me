package com.mohannedabuhassira.bookmarkme.logging

import com.google.firebase.crashlytics.FirebaseCrashlytics
import io.mockk.MockKAnnotations
import io.mockk.impl.annotations.RelaxedMockK
import io.mockk.verify
import org.junit.After
import org.junit.Before
import org.junit.Test
import timber.log.Timber

class CrashlyticsTreeTest {
    @RelaxedMockK
    private lateinit var crashlytics: FirebaseCrashlytics

    private lateinit var sut: CrashlyticsTree

    @Before
    fun setUp() {
        MockKAnnotations.init(this)
        sut = CrashlyticsTree(crashlytics)
    }

    @After
    fun tearDown() {
        Timber.uprootAll()
    }

    @Test
    fun `debug and info logs aren't kept`() {
        // when
        sut.d("Saved a link")
        sut.i("Opened the app")

        // then
        verify(exactly = 0) { crashlytics.log(any()) }
    }

    @Test
    fun `a warning is kept as a breadcrumb, without reporting`() {
        // when
        sut.w(IllegalStateException("Timed out"), "Couldn't read a page from youtube.com")

        // then
        verify { crashlytics.log("W: Couldn't read a page from youtube.com (java.lang.IllegalStateException: Timed out)") }
        verify(exactly = 0) { crashlytics.recordException(any()) }
    }

    @Test
    fun `an error with an exception is kept and reported`() {
        // given
        val error = IllegalStateException("Broken")

        // when
        sut.e(error, "Couldn't save")

        // then
        verify { crashlytics.log("E: Couldn't save (java.lang.IllegalStateException: Broken)") }
        verify { crashlytics.recordException(error) }
    }

    @Test
    fun `an exception logged without a message is kept by its type and message`() {
        // given
        val error = IllegalStateException("Broken")

        // when
        sut.e(error)

        // then
        verify { crashlytics.log("E: java.lang.IllegalStateException: Broken") }
    }

    @Test
    fun `a tagged warning keeps its tag`() {
        // given
        Timber.plant(sut)

        // when
        Timber.tag("BookmarkSaver").w("Couldn't read a page from %s", "youtube.com")

        // then
        verify { crashlytics.log("W/BookmarkSaver: Couldn't read a page from youtube.com") }
    }

    @Test
    fun `an error without an exception is only kept`() {
        // when
        sut.e("Couldn't save")

        // then
        verify { crashlytics.log("E: Couldn't save") }
        verify(exactly = 0) { crashlytics.recordException(any()) }
    }
}
