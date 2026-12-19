package com.mohannedabuhassira.bookmarkme.core.storage

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.mohannedabuhassira.bookmarkme.core.common.Site

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val url: String,
    val title: String,
    val domain: String,
    val thumbnailUrl: String? = null,
    /** The publisher's name for a [Site.Other], e.g. "The Verge". Null for a [Site.App]. */
    val siteName: String? = null,
    val description: String? = null,
    val createdAt: Long = System.currentTimeMillis()
) {
    val site: Site
        get() = Site.from(domain, siteName)
}
