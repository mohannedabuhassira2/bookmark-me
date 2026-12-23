package com.mohannedabuhassira.bookmarkme.features.share.retry

import android.content.Context
import com.mohannedabuhassira.bookmarkme.features.share.BookmarkSaver
import androidx.work.CoroutineWorker
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import javax.inject.Inject
import javax.inject.Provider

/** Gives up after [MAX_ATTEMPTS], as some pages never load, until another save fails. */
internal class PreviewRetryWorker(
    context: Context,
    params: WorkerParameters,
    private val bookmarkSaver: BookmarkSaver
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result =
        when {
            bookmarkSaver.retryMissingPreviews() -> Result.success()
            runAttemptCount + 1 < MAX_ATTEMPTS -> Result.retry()
            else -> Result.failure()
        }

    private companion object {
        const val MAX_ATTEMPTS = 5
    }
}

internal class PreviewRetryWorkerFactory @Inject constructor(
    private val bookmarkSaver: Provider<BookmarkSaver>
) : WorkerFactory() {
    override fun createWorker(
        appContext: Context,
        workerClassName: String,
        workerParameters: WorkerParameters
    ): ListenableWorker? =
        if (workerClassName == PreviewRetryWorker::class.java.name) {
            PreviewRetryWorker(appContext, workerParameters, bookmarkSaver.get())
        } else {
            null
        }
}
