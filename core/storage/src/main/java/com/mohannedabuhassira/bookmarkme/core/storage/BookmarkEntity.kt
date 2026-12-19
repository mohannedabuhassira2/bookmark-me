package com.mohannedabuhassira.bookmarkme.core.storage

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val url: String,
    val title: String,
    /** The [SiteEntity] this bookmark belongs to. */
    val domain: String,
    val thumbnailUrl: String? = null,
    val description: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
