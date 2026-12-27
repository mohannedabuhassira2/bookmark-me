package com.mohannedabuhassira.bookmarkme.features.bookmark.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.mohannedabuhassira.bookmarkme.core.designsystem.AppIcons
import com.mohannedabuhassira.bookmarkme.core.designsystem.theme.BookmarkMeTheme
import com.mohannedabuhassira.bookmarkme.core.model.Site
import com.mohannedabuhassira.bookmarkme.core.storage.entity.BookmarkEntity
import com.mohannedabuhassira.bookmarkme.features.bookmark.BookmarkItem
import com.mohannedabuhassira.bookmarkme.features.bookmark.R
import com.mohannedabuhassira.bookmarkme.features.bookmark.util.brandColor
import com.mohannedabuhassira.bookmarkme.features.bookmark.util.brandTint
import com.mohannedabuhassira.bookmarkme.features.bookmark.util.savedAgo

@Composable
internal fun BookmarkCard(
    item: BookmarkItem,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false
) {
    val brandColor = item.site.brandColor
    val shape = RoundedCornerShape(16.dp)
    val highlight by animateFloatAsState(
        targetValue = if (highlighted) 1f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "highlight"
    )

    Card(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                if (size.minDimension > 0f) {
                    val growth = 2 * HIGHLIGHT_GROWTH.toPx() * highlight
                    scaleX = 1f + growth / size.width
                    scaleY = 1f + growth / size.height
                }
            }
            .shadow(
                elevation = 10.dp,
                shape = shape,
                ambientColor = brandColor.copy(alpha = 0.3f),
                spotColor = brandColor.copy(alpha = 0.6f)
            ),
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = brandTint(brandColor)),
        border = BorderStroke(
            width = 1.dp + 2.dp * highlight.coerceIn(0f, 1f),
            color = brandColor.copy(alpha = 0.18f + 0.82f * highlight.coerceIn(0f, 1f))
        )
    ) {
        item.bookmark.thumbnailUrl
            ?.takeIf { it.isNotBlank() }
            ?.let { Thumbnail(url = it) }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            SiteLabel(
                site = item.site,
                text = item.site.name,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 6.dp)
            )
            Text(
                text = item.bookmark.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            item.subtitle?.let { subtitle ->
                Spacer(modifier = Modifier.height(4.dp))
                ExpandableText(text = subtitle)
            }
        }

        Footer(savedAt = item.bookmark.createdAt, onDelete = onDelete)
    }
}

// The same on every side whatever the card's height, so a tall card doesn't grow under the header.
private val HIGHLIGHT_GROWTH = 4.dp

@Composable
private fun Thumbnail(url: String) {
    AsyncImage(
        model = ImageRequest.Builder(LocalContext.current)
            .data(url)
            .setHeader("User-Agent", "BookmarkMe/1.0 (Android)")
            .crossfade(true)
            .build(),
        contentDescription = null,
        contentScale = ContentScale.FillWidth,
        alignment = Alignment.TopCenter,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun ExpandableText(text: String) {
    var isExpanded by remember(text) { mutableStateOf(false) }
    var isCutOff by remember(text) { mutableStateOf(false) }

    Text(
        text = text,
        modifier = Modifier.animateContentSize(),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = if (isExpanded) Int.MAX_VALUE else 20,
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
                text = stringResource(if (isExpanded) R.string.show_less else R.string.show_more),
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

@Composable
private fun Footer(savedAt: Long, onDelete: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 12.dp, end = 6.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.saved_ago, savedAgo(savedAt, System.currentTimeMillis())),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
        )
        IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
            Icon(
                painter = painterResource(AppIcons.Delete),
                contentDescription = stringResource(R.string.delete),
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 200)
@Composable
private fun BookmarkCardPreview() {
    BookmarkMeTheme {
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
            onDelete = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}
