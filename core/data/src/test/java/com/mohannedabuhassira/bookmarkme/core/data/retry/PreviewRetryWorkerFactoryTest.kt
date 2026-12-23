package com.mohannedabuhassira.bookmarkme.core.data.retry

import android.content.Context
import androidx.work.WorkerParameters
import com.mohannedabuhassira.bookmarkme.core.data.save.BookmarkSaver
import io.mockk.MockKAnnotations
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.impl.annotations.RelaxedMockK
import io.mockk.mockk
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import javax.inject.Provider

class PreviewRetryWorkerFactoryTest {

    @RelaxedMockK
    private lateinit var context: Context

    @RelaxedMockK
    private lateinit var params: WorkerParameters

    @MockK
    private lateinit var bookmarkSaver: Provider<BookmarkSaver>

    private lateinit var sut: PreviewRetryWorkerFactory

    @Before
    fun setUp() {
        MockKAnnotations.init(this)
        every { bookmarkSaver.get() } returns mockk()
        sut = PreviewRetryWorkerFactory(bookmarkSaver)
    }

    @Test
    fun `the preview retry worker is made with the bookmark saver`() {
        // when
        val worker = sut.createWorker(context, PreviewRetryWorker::class.java.name, params)

        // then
        assertTrue(worker is PreviewRetryWorker)
    }

    @Test
    fun `other workers are left to WorkManager`() {
        // when
        val worker = sut.createWorker(context, "com.example.OtherWorker", params)

        // then
        assertNull(worker)
    }
}
