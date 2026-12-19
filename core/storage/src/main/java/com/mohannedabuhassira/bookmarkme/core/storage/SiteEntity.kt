package com.mohannedabuhassira.bookmarkme.core.storage

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.mohannedabuhassira.bookmarkme.core.common.Site

@Entity(tableName = "sites")
data class SiteEntity(
    @PrimaryKey
    val domain: String,
    val name: String,
    val brandColorHex: Long
) {
    fun toSite(): Site = Site(domain, name, brandColorHex)
}
