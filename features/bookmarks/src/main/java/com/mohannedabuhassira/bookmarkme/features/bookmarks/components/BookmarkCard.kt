package com.mohannedabuhassira.bookmarkme.features.bookmarks.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.mohannedabuhassira.bookmarkme.core.model.Site
import com.mohannedabuhassira.bookmarkme.features.bookmarks.util.savedAgo
import com.mohannedabuhassira.bookmarkme.core.designsystem.AppIcons
import com.mohannedabuhassira.bookmarkme.core.storage.entity.BookmarkEntity
import com.mohannedabuhassira.bookmarkme.features.bookmarks.BookmarkItem

/** Enough for cards to keep heights of their own, short of one filling the screen. */
private const val SUBTITLE_MAX_LINES = 20

private val CARD_SHAPE = RoundedCornerShape(16.dp)
private val FLOATING_ELEVATION = 10.dp
private val PRESSED_ELEVATION = 3.dp
private const val PRESSED_SCALE = 0.97f

@Composable
fun BookmarkCard(
    item: BookmarkItem,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val brandColor = item.site.brandColor
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (isPressed) PRESSED_SCALE else 1f, label = "card scale")
    val elevation by animateDpAsState(if (isPressed) PRESSED_ELEVATION else FLOATING_ELEVATION, label = "card elevation")

    // Floats on a soft shadow in the site's colour, and sinks a little while pressed.
    Card(
        onClick = onClick,
        interactionSource = interactionSource,
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = elevation,
                shape = CARD_SHAPE,
                ambientColor = brandColor.copy(alpha = 0.3f),
                spotColor = brandColor.copy(alpha = 0.6f)
            ),
        shape = CARD_SHAPE,
        colors = CardDefaults.cardColors(containerColor = brandTint(brandColor)),
        border = BorderStroke(1.dp, brandColor.copy(alpha = 0.18f))
    ) {
        item.bookmark.thumbnailUrl
            ?.takeIf { it.isNotBlank() }
            ?.let { Thumbnail(url = it) }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            SiteRow(site = item.site)
            Text(
                text = item.bookmark.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurface
            )
            item.subtitle?.let { subtitle ->
                Spacer(modifier = Modifier.height(4.dp))
                ExpandableText(
                    text = subtitle,
                    collapsedMaxLines = SUBTITLE_MAX_LINES
                )
            }
        }

        Footer(
            savedAt = item.bookmark.createdAt,
            onDelete = onDelete
        )
    }
}

/**
 * [text] cut off at [collapsedMaxLines], with a "Show more" button when it doesn't fit that slides
 * the rest open in place.
 */
@Composable
private fun ExpandableText(
    text: String,
    collapsedMaxLines: Int
) {
    var isExpanded by remember(text) { mutableStateOf(false) }
    var isCutOff by remember(text) { mutableStateOf(false) }

    Text(
        text = text,
        modifier = Modifier.animateContentSize(),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = if (isExpanded) Int.MAX_VALUE else collapsedMaxLines,
        overflow = TextOverflow.Ellipsis,
        onTextLayout = { result ->
            if (!isExpanded) {
                isCutOff = result.hasVisualOverflow
            }
        }
    )

    if (isCutOff || isExpanded) {
        TextButton(
            onClick = { isExpanded = !isExpanded },
            contentPadding = PaddingValues(0.dp)
        ) {
            Text(
                text = if (isExpanded) "Show less" else "Show more",
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

/** The preview image, at its own aspect ratio within limits so tall and wide images both fit. */
@Composable
private fun Thumbnail(url: String) {
    val context = LocalContext.current
    var aspectRatio by remember(url) { mutableFloatStateOf(16f / 9f) }
    val request = remember(url) {
        ImageRequest.Builder(context)
            .data(url)
            .crossfade(true)
            .apply {
                if (VideoShareCardCrop.appliesTo(url)) {
                    transformations(VideoShareCardCrop())
                }
            }
            .build()
    }

    SubcomposeAsyncImage(
        model = request,
        contentDescription = null,
        contentScale = ContentScale.Crop,
        alignment = Alignment.TopCenter,
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(aspectRatio)
            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
        loading = { ShimmerPlaceholder(modifier = Modifier.fillMaxSize()) },
        onSuccess = { success ->
            val drawable = success.result.drawable
            if (drawable.intrinsicWidth > 0 && drawable.intrinsicHeight > 0) {
                aspectRatio = (drawable.intrinsicWidth.toFloat() / drawable.intrinsicHeight).coerceIn(0.55f, 1.85f)
            }
        }
    )
}

@Composable
private fun SiteRow(site: Site) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(bottom = 6.dp)
    ) {
        SiteFavicon(site = site, modifier = Modifier.size(24.dp))
        Text(
            text = site.name,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun Footer(
    savedAt: Long,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 12.dp, end = 6.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Saved ${savedAgo(savedAt, System.currentTimeMillis())}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
        )
        IconButton(
            onClick = onDelete,
            modifier = Modifier.size(28.dp)
        ) {
            Icon(
                painter = painterResource(AppIcons.Delete),
                contentDescription = "Delete",
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun ShimmerPlaceholder(modifier: Modifier = Modifier) {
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
    Box(modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = alpha)))
}

@Preview(showBackground = true, widthDp = 200)
@Composable
private fun BookmarkCardPreview() {
    MaterialTheme {
        BookmarkCard(
            item = BookmarkItem(
                bookmark = BookmarkEntity(
                    id = 1,
                    url = "https://www.theverge.com/tech",
                    title = "The latest tech news",
                    domain = "theverge.com",
                    description = "The latest tech news about the world's best hardware and apps."
                ),
                site = Site("theverge.com", "The Verge", 0xFF5000F8L)
            ),
            onClick = {},
            onDelete = {}
        )
    }
}
