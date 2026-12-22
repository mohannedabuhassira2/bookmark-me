package com.mohannedabuhassira.bookmarkme.features.bookmarks.util

import android.text.format.DateUtils

/** "just now", "5 minutes ago", "Yesterday", then the date once it's a week old. */
internal fun savedAgo(savedAt: Long, now: Long): String {
    if (now - savedAt < DateUtils.MINUTE_IN_MILLIS) {
        return "just now"
    }

    return DateUtils.getRelativeTimeSpanString(savedAt, now, DateUtils.MINUTE_IN_MILLIS).toString()
}
