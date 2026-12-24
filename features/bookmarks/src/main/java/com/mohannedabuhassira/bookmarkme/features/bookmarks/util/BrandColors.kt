package com.mohannedabuhassira.bookmarkme.features.bookmarks.util

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import com.mohannedabuhassira.bookmarkme.core.model.Site

internal val Site.brandColor: Color
    get() = Color(brandColorHex)

@Composable
internal fun brandTint(brandColor: Color): Color {
    val baseSurface = MaterialTheme.colorScheme.surfaceContainer
    return remember(brandColor, baseSurface) {
        brandColor.copy(alpha = 0.12f).compositeOver(baseSurface)
    }
}
