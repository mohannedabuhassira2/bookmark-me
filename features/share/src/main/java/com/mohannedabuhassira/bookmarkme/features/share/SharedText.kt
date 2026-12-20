package com.mohannedabuhassira.bookmarkme.features.share

import android.content.Intent

/** The text another app shared, or null when this isn't a plain-text share. */
fun Intent.sharedText(): String? {
    if (action != Intent.ACTION_SEND || type != "text/plain") {
        return null
    }

    return getStringExtra(Intent.EXTRA_TEXT)
}
