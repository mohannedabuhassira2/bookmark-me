package com.mohannedabuhassira.bookmarkme.logging

import android.util.Log
import com.google.firebase.crashlytics.FirebaseCrashlytics
import timber.log.Timber

/**
 * Release builds' logging: warnings and errors become Crashlytics breadcrumbs, sent with the next
 * crash or reported error, and errors with an exception are reported on their own.
 */
internal class CrashlyticsTree(
    private val crashlytics: FirebaseCrashlytics
) : Timber.Tree() {
    override fun isLoggable(tag: String?, priority: Int): Boolean = priority >= Log.WARN

    override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
        val level = if (priority >= Log.ERROR) "E" else "W"
        crashlytics.log(listOfNotNull(level, tag).joinToString("/") + ": " + breadcrumb(message, t))
        if (priority >= Log.ERROR && t != null) {
            crashlytics.recordException(t)
        }
    }

    private fun breadcrumb(message: String, t: Throwable?): String {
        if (t == null) {
            return message
        }

        val firstLine = message.lineSequence().first()
        return if (firstLine == t.toString()) firstLine else "$firstLine ($t)"
    }
}
