package com.mohannedabuhassira.bookmarkme.features.add.components

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.mohannedabuhassira.bookmarkme.core.data.preview.BookmarkPreview
import com.mohannedabuhassira.bookmarkme.core.designsystem.AppIcons
import com.mohannedabuhassira.bookmarkme.core.designsystem.theme.BookmarkMeTheme
import com.mohannedabuhassira.bookmarkme.core.model.Site
import com.mohannedabuhassira.bookmarkme.features.add.PreviewState
import com.mohannedabuhassira.bookmarkme.features.add.R

@Composable
internal fun PostPreview(
    state: PreviewState,
    modifier: Modifier = Modifier
) {
    AnimatedContent(
        targetState = state,
        contentKey = { it::class },
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        modifier = modifier,
        label = "post preview"
    ) { shown ->
        when (shown) {
            PreviewState.Empty -> Hint(title = R.string.empty_title, message = R.string.empty_message)
            PreviewState.NoLink -> Hint(title = R.string.no_link_title, message = R.string.no_link_message)
            is PreviewState.Loading -> PostCard(site = shown.site) { Placeholder() }
            is PreviewState.Loaded -> PostCard(site = shown.preview.site, imageUrl = shown.preview.imageUrl) {
                Post(preview = shown.preview)
            }
            is PreviewState.NotLoaded -> PostCard(site = shown.site) {
                Text(
                    text = stringResource(R.string.not_loaded),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun Hint(
    @StringRes title: Int,
    @StringRes message: Int
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(AppIcons.Link),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = stringResource(title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(message),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun PostCard(
    site: Site,
    imageUrl: String? = null,
    content: @Composable () -> Unit
) {
    val brandColor = Color(site.brandColorHex)
    val shape = RoundedCornerShape(24.dp)
    val image = imageUrl?.takeIf { it.isNotBlank() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        Card(
            modifier = Modifier
                .weight(1f, fill = image != null)
                .fillMaxWidth()
                .shadow(
                    elevation = 12.dp,
                    shape = shape,
                    ambientColor = brandColor.copy(alpha = 0.3f),
                    spotColor = brandColor.copy(alpha = 0.6f)
                ),
            shape = shape,
            colors = CardDefaults.cardColors(
                containerColor = brandColor.copy(alpha = 0.12f).compositeOver(MaterialTheme.colorScheme.surfaceContainer)
            ),
            border = BorderStroke(1.dp, brandColor.copy(alpha = 0.18f))
        ) {
            image?.let { PostImage(url = it, modifier = Modifier.weight(1f)) }
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SiteRow(site = site, brandColor = brandColor)
                content()
            }
        }
    }
}

@Composable
private fun PostImage(
    url: String,
    modifier: Modifier = Modifier
) {
    AsyncImage(
        model = ImageRequest.Builder(LocalContext.current)
            .data(url)
            .setHeader("User-Agent", "BookmarkMe/1.0 (Android)")
            .crossfade(true)
            .build(),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
private fun SiteRow(
    site: Site,
    brandColor: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            modifier = Modifier.size(28.dp),
            shape = RoundedCornerShape(8.dp),
            color = Color.White,
            border = BorderStroke(1.dp, brandColor.copy(alpha = 0.3f))
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(site.faviconUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.padding(4.dp)
            )
        }
        Text(
            text = site.name,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun Post(preview: BookmarkPreview) {
    Text(
        text = preview.title.orEmpty(),
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        maxLines = 3,
        overflow = TextOverflow.Ellipsis
    )
    preview.description?.takeIf { it.isNotBlank() }?.let {
        Text(
            text = it,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 4,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun Placeholder() {
    val pulse by rememberInfiniteTransition(label = "placeholder").animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
        label = "placeholder alpha"
    )
    val color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)

    Column(
        modifier = Modifier.alpha(pulse),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        listOf(1f, 0.7f, 0.9f, 0.5f).forEach { width ->
            Box(
                modifier = Modifier
                    .fillMaxWidth(width)
                    .height(16.dp)
                    .background(color, RoundedCornerShape(8.dp))
            )
        }
    }
    Text(
        text = stringResource(R.string.reading_page),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Preview(showBackground = true)
@Composable
private fun PostPreviewLoadingPreview() {
    BookmarkMeTheme {
        PostPreview(state = PreviewState.Loading(Site("theverge.com", "theverge.com", Site.DEFAULT_BRAND_COLOR_HEX)))
    }
}

@Preview(showBackground = true)
@Composable
private fun PostPreviewNotLoadedPreview() {
    BookmarkMeTheme {
        PostPreview(state = PreviewState.NotLoaded(Site("theverge.com", "The Verge", 0xFF5000F8L)))
    }
}
