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
    /** Names saved before they were checked may not name the site; those show a name made from the domain. */
    fun toSite(): Site {
        val siteName = if (Site.namesSite(domain, name)) name else Site.nameFromDomain(domain)
        return Site(domain, siteName, brandColorHex)
    }
}
