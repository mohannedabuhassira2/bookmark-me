package com.mohannedabuhassira.bookmarkme.core.data.retry

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import com.mohannedabuhassira.bookmarkme.core.data.save.BookmarkSaver
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Provider

/** Gives up after [MAX_ATTEMPTS], as some pages never load, until another save fails. */
internal class PreviewRetryWorker(
    context: Context,
    params: WorkerParameters,
    private val bookmarkSaver: BookmarkSaver
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        Timber.d("Retrying missing previews, attempt %d of %d", runAttemptCount + 1, MAX_ATTEMPTS)
        return when {
            bookmarkSaver.retryMissingPreviews() -> Result.success()
            runAttemptCount + 1 < MAX_ATTEMPTS -> Result.retry()
            else -> {
                Timber.tag("PreviewRetryWorker").w("Gave up on missing previews after %d attempts", MAX_ATTEMPTS)
                Result.failure()
            }
        }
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
