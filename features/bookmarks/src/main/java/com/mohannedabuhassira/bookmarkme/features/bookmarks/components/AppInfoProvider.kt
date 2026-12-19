package com.mohannedabuhassira.bookmarkme.features.bookmarks.components

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.mohannedabuhassira.bookmarkme.core.common.Site
import com.mohannedabuhassira.bookmarkme.core.storage.BookmarkEntity

data class AppInfo(
    val site: Site,
    val subtitle: String?
) {
    val brandColor: Color get() = Color(site.brandColorHex)
}

data class AppNavItem(
    val key: String,
    val name: String,
    val domain: String,
    val faviconUrl: String?,
    val brandColor: Color,
    @DrawableRes val iconRes: Int? = null
)

/** The filter tabs: one per site, most bookmarks first. */
class SiteTabs(bookmarks: List<BookmarkEntity>, sites: Map<String, Site>) {

    val navItems: List<AppNavItem> = bookmarks
        .groupingBy { it.domain }
        .eachCount()
        .entries
        .sortedByDescending { it.value }
        .map { (domain, _) ->
            val site = sites[domain] ?: Site.unknown(domain)
            AppNavItem(
                key = domain,
                name = site.name,
                domain = domain,
                faviconUrl = site.faviconUrl,
                brandColor = Color(site.brandColorHex)
            )
        }

    fun keyOf(bookmark: BookmarkEntity): String = bookmark.domain
}

object AppInfoProvider {

    fun getAppInfo(bookmark: BookmarkEntity, site: Site): AppInfo {
        val description = bookmark.description?.takeIf { it.isNotBlank() }
        // The domain is only worth repeating when the source row shows a site name.
        val subtitle = description ?: site.domain.takeIf { site.name != site.domain }
        return AppInfo(site = site, subtitle = subtitle)
    }
}
