package com.mohannedabuhassira.bookmarkme.core.storage

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val url: String,
    val title: String,
    val domain: String,
    val thumbnailUrl: String? = null,
    val siteName: String? = null,
    val faviconUrl: String? = null,
    val description: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
