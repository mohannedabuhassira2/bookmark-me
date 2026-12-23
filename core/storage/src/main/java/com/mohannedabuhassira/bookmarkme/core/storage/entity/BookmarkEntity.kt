package com.mohannedabuhassira.bookmarkme.core.storage.entity

import androidx.room.ColumnInfo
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
    val createdAt: Long = System.currentTimeMillis(),
    /** The page couldn't be fetched when it was saved, so its preview is fetched again later. */
    @ColumnInfo(defaultValue = "0")
    val needsPreview: Boolean = false
)
