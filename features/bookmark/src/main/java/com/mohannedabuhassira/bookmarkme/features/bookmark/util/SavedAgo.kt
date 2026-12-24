package com.mohannedabuhassira.bookmarkme.features.bookmark.util

import android.text.format.DateUtils

internal fun savedAgo(savedAt: Long, now: Long): String {
    if (now - savedAt < DateUtils.MINUTE_IN_MILLIS) {
        return "just now"
    }

    return DateUtils.getRelativeTimeSpanString(savedAt, now, DateUtils.MINUTE_IN_MILLIS).toString()
}
