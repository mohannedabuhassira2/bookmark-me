package com.mohannedabuhassira.bookmarkme.core.data.retry

import android.content.Context
import androidx.work.ListenableWorker.Result
import androidx.work.WorkerParameters
import com.mohannedabuhassira.bookmarkme.core.data.save.BookmarkSaver
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.impl.annotations.RelaxedMockK
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class PreviewRetryWorkerTest {

    @RelaxedMockK
    private lateinit var context: Context

    @RelaxedMockK
    private lateinit var params: WorkerParameters

    @MockK
    private lateinit var bookmarkSaver: BookmarkSaver

    private lateinit var sut: PreviewRetryWorker

    @Before
    fun setUp() {
        MockKAnnotations.init(this)
        sut = PreviewRetryWorker(context, params, bookmarkSaver)
    }

    @Test
    fun `the work is done once every preview is fetched`() = runTest {
        // given
        coEvery { bookmarkSaver.retryMissingPreviews() } returns true

        // when
        val result = sut.doWork()

        // then
        assertEquals(Result.success(), result)
    }

    @Test
    fun `a preview still missing is retried while attempts are left`() = runTest {
        // given
        coEvery { bookmarkSaver.retryMissingPreviews() } returns false
        every { params.runAttemptCount } returns 3

        // when
        val result = sut.doWork()

        // then
        assertEquals(Result.retry(), result)
    }

    @Test
    fun `the retries give up after the fifth attempt`() = runTest {
        // given
        coEvery { bookmarkSaver.retryMissingPreviews() } returns false
        every { params.runAttemptCount } returns 4

        // when
        val result = sut.doWork()

        // then
        assertEquals(Result.failure(), result)
    }
}
