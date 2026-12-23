package com.mohannedabuhassira.bookmarkme.core.data.retry

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.work.Configuration
import androidx.work.NetworkType
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.testing.SynchronousExecutor
import androidx.work.testing.WorkManagerTestInitHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PreviewRetriesTest {

    private lateinit var context: Context
    private lateinit var sut: PreviewRetries

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        WorkManagerTestInitHelper.initializeTestWorkManager(
            context,
            Configuration.Builder().setExecutor(SynchronousExecutor()).build()
        )
        sut = PreviewRetries(context)
    }

    @Test
    fun `the retries wait for a network`() {
        // when
        sut.schedule()

        // then
        val work = pendingRetries().single()
        assertEquals(NetworkType.CONNECTED, work.constraints.requiredNetworkType)
    }

    @Test
    fun `a new schedule replaces the retries already scheduled`() {
        // given
        sut.schedule()
        val first = pendingRetries().single().id

        // when
        sut.schedule()

        // then
        val pending = pendingRetries()
        assertEquals(1, pending.size)
        assertNotEquals(first, pending.single().id)
    }

    private fun pendingRetries(): List<WorkInfo> =
        WorkManager.getInstance(context)
            .getWorkInfosForUniqueWork(WORK_NAME)
            .get()
            .filterNot { it.state.isFinished }

    private companion object {
        const val WORK_NAME = "preview-retries"
    }
}
