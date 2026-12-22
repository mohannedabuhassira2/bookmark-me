package com.mohannedabuhassira.bookmarkme.features.bookmarks.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.mohannedabuhassira.bookmarkme.core.model.Site

/** A site's favicon in a circle, for its tab. */
@Composable
fun SiteIcon(
    site: Site,
    modifier: Modifier = Modifier
) {
    AsyncImage(
        model = rememberFaviconRequest(site),
        contentDescription = null,
        modifier = modifier.clip(CircleShape),
        contentScale = ContentScale.Crop
    )
}

/**
 * A site's favicon on a light badge, so dark or transparent icons stay visible on any card color.
 * Fitted rather than cropped, since favicons are often square logos.
 */
@Composable
fun SiteFavicon(
    site: Site,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = Color.White,
        border = BorderStroke(1.dp, site.brandColor.copy(alpha = 0.3f))
    ) {
        AsyncImage(
            model = rememberFaviconRequest(site),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.padding(3.dp)
        )
    }
}

@Composable
private fun rememberFaviconRequest(site: Site): ImageRequest {
    val context = LocalContext.current
    return remember(site.faviconUrl) {
        ImageRequest.Builder(context)
            .data(site.faviconUrl)
            .crossfade(true)
            .build()
    }
}
