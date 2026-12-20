package com.mohannedabuhassira.bookmarkme.features.bookmarks.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp

/**
 * A [header] over [content] that slides away as the content scrolls down and comes back as soon
 * as it scrolls up. It moves only as far as the content does, so it stays put when the content is
 * too short to scroll, and it comes back whenever [showKey] changes, e.g. when the content is
 * filtered. [content] gets the header's height, to pad its top with.
 */
@Composable
fun HidingHeader(
    header: @Composable () -> Unit,
    showKey: Any?,
    modifier: Modifier = Modifier,
    content: @Composable (headerHeight: Dp) -> Unit
) {
    var headerHeightPx by remember { mutableIntStateOf(0) }
    var headerOffsetPx by remember { mutableFloatStateOf(0f) }
    val connection = remember {
        object : NestedScrollConnection {
            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                headerOffsetPx = (headerOffsetPx + consumed.y).coerceIn(-headerHeightPx.toFloat(), 0f)
                return Offset.Zero
            }
        }
    }
    val background = MaterialTheme.colorScheme.background

    LaunchedEffect(showKey) {
        headerOffsetPx = 0f
    }

    Box(modifier = modifier.nestedScroll(connection)) {
        content(with(LocalDensity.current) { headerHeightPx.toDp() })
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .onSizeChanged { headerHeightPx = it.height }
                .graphicsLayer { translationY = headerOffsetPx }
                .background(background)
        ) {
            header()
        }
        // Keeps the content from showing under the status bar once the header is gone.
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .windowInsetsTopHeight(WindowInsets.statusBars)
                .background(background)
        )
    }
}
