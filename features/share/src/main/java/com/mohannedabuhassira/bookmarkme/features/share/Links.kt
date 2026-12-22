package com.mohannedabuhassira.bookmarkme.features.share

import android.util.Patterns
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

object Links {
    /** The first http or https link in [text], e.g. in "Look at this https://…" shared from an app. */
    fun firstIn(text: String?): HttpUrl? {
        if (text.isNullOrBlank()) {
            return null
        }

        val matcher = Patterns.WEB_URL.matcher(text)
        while (matcher.find()) {
            matcher.group().toHttpUrlOrNull()?.let { return it }
        }

        return null
    }
}
