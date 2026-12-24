package com.mohannedabuhassira.bookmarkme.features.bookmarks.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.mohannedabuhassira.bookmarkme.core.designsystem.theme.BookmarkMeTheme
import com.mohannedabuhassira.bookmarkme.core.model.Site
import com.mohannedabuhassira.bookmarkme.features.bookmarks.util.brandColor

@Composable
internal fun SiteLabel(
    site: Site,
    text: String,
    modifier: Modifier = Modifier,
    fontWeight: FontWeight? = null
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SiteFavicon(site = site, modifier = Modifier.size(24.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = fontWeight,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
internal fun rememberFaviconRequest(site: Site): ImageRequest {
    val context = LocalContext.current
    return remember(site.faviconUrl) {
        ImageRequest.Builder(context)
            .data(site.faviconUrl)
            .crossfade(true)
            .build()
    }
}

@Composable
private fun SiteFavicon(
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

@Preview(showBackground = true)
@Composable
private fun SiteLabelPreview() {
    val site = Site("theverge.com", "The Verge", 0xFF5000F8L)
    BookmarkMeTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SiteLabel(site = site, text = site.name, fontWeight = FontWeight.SemiBold)
            SiteLabel(site = site, text = site.domain)
        }
    }
}
