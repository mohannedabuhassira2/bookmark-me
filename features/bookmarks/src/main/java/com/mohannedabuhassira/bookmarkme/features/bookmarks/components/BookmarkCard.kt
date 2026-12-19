package com.mohannedabuhassira.bookmarkme.features.bookmarks.components

import com.mohannedabuhassira.bookmarkme.core.common.Site
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.animation.core.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.mohannedabuhassira.bookmarkme.core.common.DateUtils
import com.mohannedabuhassira.bookmarkme.core.designsystem.AppIcons
import com.mohannedabuhassira.bookmarkme.core.storage.BookmarkEntity

@Composable
fun AppIconView(
    faviconUrl: String?,
    domain: String,
    brandColor: Color,
    modifier: Modifier = Modifier,
    @DrawableRes iconRes: Int? = null
) {
    if (iconRes != null) {
        Box(
            modifier = modifier.background(brandColor, shape = CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.fillMaxSize(0.6f)
            )
        }
    } else if (!faviconUrl.isNullOrBlank()) {
        AsyncImage(
            model = faviconUrl,
            contentDescription = domain,
            modifier = modifier.clip(CircleShape),
            contentScale = ContentScale.Crop
        )
    } else {
        val initial = domain.removePrefix("www.").firstOrNull { it.isLetterOrDigit() }?.uppercase() ?: "?"
        Box(
            modifier = modifier
                .background(brandColor, shape = CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initial,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

/** A site's brand color washed over the theme's container color, for its cards and selected tab. */
@Composable
fun brandTint(brandColor: Color): Color {
    val baseSurface = MaterialTheme.colorScheme.surfaceContainer
    return remember(brandColor, baseSurface) {
        brandColor.copy(alpha = 0.12f).compositeOver(baseSurface)
    }
}

@Composable
fun AppNavigationRow(
    navItems: List<AppNavItem>,
    selectedAppKey: String?,
    onAppSelected: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        items(navItems, key = { it.key }) { item ->
            val brandColor = item.brandColor
            val isSelected = item.key == selectedAppKey
            val tintedBgColor = brandTint(brandColor)
            val backgroundColor = if (isSelected) {
                tintedBgColor
            } else {
                MaterialTheme.colorScheme.surfaceContainer
            }
            val borderColor = if (isSelected) {
                brandColor
            } else {
                Color.Transparent
            }

            Surface(
                onClick = {
                    if (isSelected) {
                        onAppSelected(null)
                    } else {
                        onAppSelected(item.key)
                    }
                },
                shape = CircleShape,
                color = backgroundColor,
                border = BorderStroke(1.5.dp, borderColor)
            ) {
                Row(
                    modifier = Modifier.padding(start = 6.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppIconView(
                        faviconUrl = item.faviconUrl,
                        domain = item.domain,
                        brandColor = brandColor,
                        modifier = Modifier.size(28.dp),
                        iconRes = item.iconRes
                    )
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

/**
 * A site's favicon on a light badge, so dark or transparent icons stay visible on any card colour.
 * Fitted rather than cropped, since favicons are often square logos.
 */
@Composable
fun SiteFavicon(
    faviconUrl: String?,
    domain: String,
    brandColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = Color.White,
        border = BorderStroke(1.dp, brandColor.copy(alpha = 0.3f))
    ) {
        if (faviconUrl.isNullOrBlank()) {
            AppIconView(faviconUrl = null, domain = domain, brandColor = brandColor)
        } else {
            AsyncImage(
                model = faviconUrl,
                contentDescription = domain,
                contentScale = ContentScale.Fit,
                modifier = Modifier.padding(3.dp)
            )
        }
    }
}

@Composable
fun ShimmerPlaceholder(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val alpha by transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.75f,
        animationSpec = infiniteRepeatable(
            animation = tween(700, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )
    Box(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = alpha))
    )
}

@Composable
fun BookmarkCard(
    bookmark: BookmarkEntity,
    site: Site,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val appInfo = remember(bookmark, site) { AppInfoProvider.getAppInfo(bookmark, site) }
    val brandColor = appInfo.brandColor

    val tintedBgColor = brandTint(brandColor)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = tintedBgColor),
        border = BorderStroke(1.dp, brandColor.copy(alpha = 0.25f))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {

            val hasThumbnail = !bookmark.thumbnailUrl.isNullOrBlank()

            if (hasThumbnail) {
                var imageAspectRatio by remember(bookmark.thumbnailUrl) { mutableFloatStateOf(16f / 9f) }

                val imageRequest = remember(bookmark.thumbnailUrl) {
                    ImageRequest.Builder(context)
                        .data(bookmark.thumbnailUrl)
                        .crossfade(true)
                        .apply {
                            if (VideoShareCardCrop.appliesTo(bookmark.thumbnailUrl.orEmpty())) {
                                transformations(VideoShareCardCrop())
                            }
                        }
                        .build()
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(imageAspectRatio)
                        .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                ) {
                    SubcomposeAsyncImage(
                        model = imageRequest,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.TopCenter,
                        modifier = Modifier.fillMaxSize(),
                        loading = {
                            ShimmerPlaceholder(modifier = Modifier.fillMaxSize())
                        },
                        onSuccess = { successState ->
                            val drawable = successState.result.drawable
                            val w = drawable.intrinsicWidth
                            val h = drawable.intrinsicHeight
                            if (w > 0 && h > 0) {
                                imageAspectRatio = (w.toFloat() / h.toFloat()).coerceIn(0.55f, 1.85f)
                            }
                        }
                    )
                }
            }

            // Content Area (Title + Subtitle)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 12.dp,
                        vertical = if (hasThumbnail) 8.dp else 6.dp
                    )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(bottom = 6.dp)
                ) {
                    SiteFavicon(
                        faviconUrl = site.faviconUrl,
                        domain = site.domain,
                        brandColor = brandColor,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = site.name,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Line 1: Prominent Title
                Text(
                    text = bookmark.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface
                )

                // Line 2: Subtitle
                appInfo.subtitle?.let { subtitle ->
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Footer (Timestamp + Delete)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 6.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Saved ${DateUtils.formatTimestamp(bookmark.createdAt)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                )

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        painter = painterResource(id = AppIcons.Delete),
                        contentDescription = "Delete",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun BookmarkCardPreview() {
    MaterialTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            BookmarkCard(
                bookmark = BookmarkEntity(
                    id = 1,
                    url = "https://facebook.com/posts/123",
                    title = "Latest Updates on Android Development",
                    domain = "facebook.com",
                    thumbnailUrl = null
                ),
                site = Site("facebook.com", "Facebook", 0xFF1877F2L),
                onClick = {},
                onDelete = {}
            )

            BookmarkCard(
                bookmark = BookmarkEntity(
                    id = 2,
                    url = "https://youtube.com/watch?v=12345",
                    title = "Jetpack Compose Masterclass 2026",
                    domain = "youtube.com",
                    thumbnailUrl = "https://example.com/thumb.jpg"
                ),
                site = Site("youtube.com", "YouTube", 0xFFFF0033L),
                onClick = {},
                onDelete = {}
            )
        }
    }
}
