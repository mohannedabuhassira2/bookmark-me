package com.mohannedabuhassira.bookmarkme.features.bookmarks.components

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.mohannedabuhassira.bookmarkme.core.common.Site
import com.mohannedabuhassira.bookmarkme.core.designsystem.AppIcons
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

object AppInfoProvider {

    fun getAppInfo(bookmark: BookmarkEntity): AppInfo {
        val site = bookmark.site
        val description = bookmark.description?.takeIf { it.isNotBlank() }
        val subtitle = when (site) {
            is Site.App -> description ?: site.domain
            // The domain is only worth repeating when the source row shows a site name.
            is Site.Other -> description ?: site.domain.takeIf { site.siteName != null }
        }
        return AppInfo(site = site, subtitle = subtitle)
    }

    fun getAppNavItems(bookmarks: List<BookmarkEntity>): List<AppNavItem> {
        val itemsMap = LinkedHashMap<String, AppNavItem>()
        for (bookmark in bookmarks) {
            val site = bookmark.site
            if (itemsMap.containsKey(site.key)) continue
            itemsMap[site.key] = when (site) {
                is Site.App -> AppNavItem(
                    key = site.key,
                    name = site.name,
                    domain = site.domain,
                    faviconUrl = site.faviconUrl,
                    brandColor = Color(site.brandColorHex)
                )
                is Site.Other -> AppNavItem(
                    key = site.key,
                    name = "Other",
                    domain = site.domain,
                    faviconUrl = null,
                    brandColor = Color(site.brandColorHex),
                    iconRes = AppIcons.Link
                )
            }
        }
        // "Other" goes last, after the apps.
        itemsMap.remove(Site.Other.KEY)?.let { itemsMap[Site.Other.KEY] = it }
        return itemsMap.values.toList()
    }
}
