package com.mohannedabuhassira.bookmarkme.features.bookmarks.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mohannedabuhassira.bookmarkme.core.designsystem.AppIcons
import com.mohannedabuhassira.bookmarkme.features.bookmarks.SiteTab

/** "All", then a tab per site with its bookmark count. */
@Composable
fun SiteTabsRow(
    tabs: List<SiteTab>,
    totalCount: Int,
    selectedDomain: String?,
    onSelect: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        item(key = ALL_KEY) {
            val primary = MaterialTheme.colorScheme.primary
            TabChip(
                name = "All",
                count = totalCount,
                color = primary,
                selected = selectedDomain == null,
                onClick = { onSelect(null) }
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(primary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(AppIcons.Bookmark),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
        items(tabs, key = { it.site.domain }) { tab ->
            TabChip(
                name = tab.site.name,
                count = tab.count,
                color = tab.site.brandColor,
                selected = tab.site.domain == selectedDomain,
                onClick = { onSelect(tab.site.domain) }
            ) {
                SiteIcon(site = tab.site, modifier = Modifier.fillMaxSize())
            }
        }
    }
}

@Composable
private fun TabChip(
    name: String,
    count: Int,
    color: Color,
    selected: Boolean,
    onClick: () -> Unit,
    icon: @Composable () -> Unit
) {
    val tint = brandTint(color)
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (selected) tint else MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.5.dp, if (selected) color else Color.Transparent)
    ) {
        Row(
            modifier = Modifier.padding(start = 6.dp, end = 14.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(modifier = Modifier.size(28.dp)) {
                icon()
            }
            Text(
                text = name,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private const val ALL_KEY = "all"
