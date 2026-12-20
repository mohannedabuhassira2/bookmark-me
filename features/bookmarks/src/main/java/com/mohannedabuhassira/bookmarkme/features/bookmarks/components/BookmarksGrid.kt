package com.mohannedabuhassira.bookmarkme.features.bookmarks.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridState
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.mohannedabuhassira.bookmarkme.features.bookmarks.BookmarkItem
import kotlinx.coroutines.delay

@Composable
fun BookmarksGrid(
    items: List<BookmarkItem>,
    state: LazyStaggeredGridState,
    contentPadding: PaddingValues,
    onOpen: (BookmarkItem) -> Unit,
    onDelete: (BookmarkItem) -> Unit,
    modifier: Modifier = Modifier
) {
    // Each card rises in the first time it's shown, not again when it scrolls back into view.
    val shownIds = remember { mutableSetOf<Long>() }

    LazyVerticalStaggeredGrid(
        columns = StaggeredGridCells.Adaptive(MIN_CARD_WIDTH),
        state = state,
        modifier = modifier,
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalItemSpacing = 12.dp
    ) {
        itemsIndexed(items, key = { _, item -> item.bookmark.id }) { index, item ->
            val risesIn = remember(item.bookmark.id) { shownIds.add(item.bookmark.id) }
            BookmarkCard(
                item = item,
                onClick = { onOpen(item) },
                onDelete = { onDelete(item) },
                modifier = Modifier
                    .animateItem()
                    .riseIn(
                        enabled = risesIn,
                        delayMillis = if (index < STAGGERED_CARDS) index * STAGGER_MILLIS else 0
                    )
            )
        }
    }
}

/** Fades the card in while it floats up into place, settling with a little bounce. */
@Composable
private fun Modifier.riseIn(enabled: Boolean, delayMillis: Int): Modifier {
    val progress = remember { Animatable(if (enabled) 0f else 1f) }

    LaunchedEffect(Unit) {
        if (progress.value < 1f) {
            delay(delayMillis.toLong())
            progress.animateTo(1f, spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessLow))
        }
    }

    return graphicsLayer {
        alpha = progress.value.coerceIn(0f, 1f)
        translationY = (1f - progress.value) * RISE_DISTANCE.toPx()
    }
}

private val MIN_CARD_WIDTH = 170.dp
private val RISE_DISTANCE = 32.dp

/** The first cards rise one after another; later ones, as they scroll in, rise right away. */
private const val STAGGERED_CARDS = 8
private const val STAGGER_MILLIS = 40
