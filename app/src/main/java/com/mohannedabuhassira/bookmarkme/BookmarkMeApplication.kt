package com.mohannedabuhassira.bookmarkme

import android.app.Application
import androidx.work.Configuration
import androidx.work.WorkerFactory
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.mohannedabuhassira.bookmarkme.logging.CrashlyticsTree
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber
import javax.inject.Inject

@HiltAndroidApp
class BookmarkMeApplication : Application(), Configuration.Provider {
    @Inject
    lateinit var workerFactory: WorkerFactory

    override fun onCreate() {
        super.onCreate()
        Timber.plant(if (BuildConfig.DEBUG) Timber.DebugTree() else CrashlyticsTree(FirebaseCrashlytics.getInstance()))
    }

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()
}
