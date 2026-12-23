package com.mohannedabuhassira.bookmarkme.core.data.retry

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject

/**
 * Fetches the previews that couldn't be fetched when their bookmarks were saved, later: once the
 * device is online, then with a growing wait in between. A new schedule starts the retries over,
 * so bookmarks saved while they run are retried too.
 */
internal class PreviewRetries @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun schedule() {
        val request = OneTimeWorkRequestBuilder<PreviewRetryWorker>()
            .setConstraints(Constraints(requiredNetworkType = NetworkType.CONNECTED))
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, FIRST_BACKOFF_SECONDS, TimeUnit.SECONDS)
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(WORK_NAME, ExistingWorkPolicy.REPLACE, request)
    }

    private companion object {
        const val WORK_NAME = "preview-retries"
        const val FIRST_BACKOFF_SECONDS = 30L
    }
}
