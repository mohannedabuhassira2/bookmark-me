package com.mohannedabuhassira.bookmarkme.core.data

import android.util.Patterns
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

object Links {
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
