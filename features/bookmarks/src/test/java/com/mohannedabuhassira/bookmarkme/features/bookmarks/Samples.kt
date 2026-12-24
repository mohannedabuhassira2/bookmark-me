package com.mohannedabuhassira.bookmarkme.features.bookmarks

import com.mohannedabuhassira.bookmarkme.core.model.Site
import com.mohannedabuhassira.bookmarkme.core.storage.entity.BookmarkEntity
import com.mohannedabuhassira.bookmarkme.core.storage.entity.SiteEntity

internal val VERGE = Site("theverge.com", "The Verge", 0xFF5000F8L)
internal val YOUTUBE = Site("youtube.com", "YouTube", 0xFFF80030L)

internal fun bookmark(
    id: Long,
    site: Site = VERGE,
    title: String = "Bookmark $id",
    url: String = "https://${site.domain}/$id",
    description: String? = null
) = BookmarkEntity(id = id, url = url, title = title, domain = site.domain, description = description)

internal fun item(
    id: Long,
    site: Site = VERGE,
    title: String = "Bookmark $id",
    description: String? = null
) = BookmarkItem(bookmark(id, site, title, description = description), site)

internal fun Site.toEntity() = SiteEntity(domain, name, brandColorHex)
