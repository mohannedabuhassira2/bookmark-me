package com.mohannedabuhassira.bookmarkme.features.bookmarks.components

import androidx.compose.ui.graphics.Color
import com.mohannedabuhassira.bookmarkme.core.common.SupportedApp
import com.mohannedabuhassira.bookmarkme.core.storage.BookmarkEntity

data class AppInfo(
    val appKey: String,
    val appName: String,
    val domain: String,
    val faviconUrl: String?,
    val brandColor: Color,
    val authorOrDomain: String
)

data class AppNavItem(
    val appKey: String,
    val appName: String,
    val domain: String,
    val faviconUrl: String?,
    val brandColor: Color
)

object AppInfoProvider {

    fun getAppInfo(bookmark: BookmarkEntity): AppInfo {
        val domain = bookmark.domain
        val app = SupportedApp.fromDomain(domain)

        val appName = app?.displayName ?: bookmark.siteName?.takeIf { it.isNotBlank() } ?: domain
        val appKey = app?.appKey ?: domain.lowercase()
        val brandColor = app?.let { Color(it.brandColorHex) } ?: Color(0xFF1E88E5)
        val faviconUrl = app?.faviconUrl ?: bookmark.faviconUrl
        val subtitle = bookmark.description?.takeIf { it.isNotBlank() } ?: domain

        return AppInfo(
            appKey = appKey,
            appName = appName,
            domain = domain,
            faviconUrl = faviconUrl,
            brandColor = brandColor,
            authorOrDomain = subtitle
        )
    }

    fun getAppNavItems(bookmarks: List<BookmarkEntity>): List<AppNavItem> {
        val itemsMap = LinkedHashMap<String, AppNavItem>()
        for (bookmark in bookmarks) {
            val info = getAppInfo(bookmark)
            if (!itemsMap.containsKey(info.appKey)) {
                itemsMap[info.appKey] = AppNavItem(
                    appKey = info.appKey,
                    appName = info.appName,
                    domain = info.domain,
                    faviconUrl = info.faviconUrl,
                    brandColor = info.brandColor
                )
            }
        }
        return itemsMap.values.toList()
    }
}
