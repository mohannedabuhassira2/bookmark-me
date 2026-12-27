package com.mohannedabuhassira.bookmarkme.features.bookmark.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridState
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.itemsIndexed
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mohannedabuhassira.bookmarkme.core.designsystem.AppIcons
import com.mohannedabuhassira.bookmarkme.core.designsystem.theme.BookmarkMeTheme
import com.mohannedabuhassira.bookmarkme.core.model.Site
import com.mohannedabuhassira.bookmarkme.core.storage.entity.BookmarkEntity
import com.mohannedabuhassira.bookmarkme.features.bookmark.BookmarkItem
import com.mohannedabuhassira.bookmarkme.features.bookmark.BookmarksUiState
import com.mohannedabuhassira.bookmarkme.features.bookmark.R
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@Composable
internal fun BookmarksGrid(
    state: BookmarksUiState,
    gridState: LazyStaggeredGridState,
    topPadding: Dp,
    bottomPadding: Dp,
    onOpen: (BookmarkItem) -> Unit,
    onDelete: (BookmarkItem) -> Unit
) {
    when {
        state.isLoading -> Box(
            modifier = Modifier
                .padding(top = topPadding)
                .fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }

        state.totalCount == 0 -> EmptyState(
            icon = AppIcons.Bookmark,
            title = stringResource(R.string.no_bookmarks_title),
            message = stringResource(R.string.no_bookmarks_message),
            modifier = Modifier.padding(top = topPadding)
        )

        state.bookmarks.isEmpty() -> EmptyState(
            icon = AppIcons.Search,
            title = stringResource(R.string.no_results_title),
            message = stringResource(R.string.no_results_message),
            modifier = Modifier.padding(top = topPadding)
        )

        else -> Cards(
            items = state.bookmarks,
            highlightedId = state.highlightedId,
            gridState = gridState,
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = topPadding + 12.dp,
                bottom = bottomPadding + 16.dp
            ),
            onOpen = onOpen,
            onDelete = onDelete
        )
    }
}

@Composable
private fun EmptyState(
    icon: Int,
    title: String,
    message: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
    ) {
        Box(
            modifier = Modifier
                .size(88.dp)
                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(44.dp)
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun Cards(
    items: List<BookmarkItem>,
    highlightedId: Long?,
    gridState: LazyStaggeredGridState,
    contentPadding: PaddingValues,
    onOpen: (BookmarkItem) -> Unit,
    onDelete: (BookmarkItem) -> Unit
) {
    val shownIds = rememberSaveable(saver = ShownIdsSaver) { mutableSetOf() }

    val firstId = items.firstOrNull()?.bookmark?.id
    val keptFirstId = remember { mutableStateOf(firstId) }
    SideEffect {
        if (keptFirstId.value != firstId) {
            keptFirstId.value = firstId
            if (gridState.firstVisibleItemIndex == 0) {
                gridState.requestScrollToItem(0, gridState.firstVisibleItemScrollOffset)
            }
        }
    }

    LazyVerticalStaggeredGrid(
        columns = StaggeredGridCells.Adaptive(170.dp),
        state = gridState,
        modifier = Modifier.fillMaxSize(),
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
                    .riseIn(enabled = risesIn, delayMillis = if (index < 8) index * 40 else 0),
                highlighted = item.bookmark.id == highlightedId
            )
        }
    }
}

private val ShownIdsSaver = Saver<MutableSet<Long>, LongArray>(
    save = { it.toLongArray() },
    restore = { it.toMutableSet() }
)

@Composable
private fun Modifier.riseIn(enabled: Boolean, delayMillis: Int): Modifier {
    val progress = remember { Animatable(if (enabled) 0f else 1f) }

    LaunchedEffect(Unit) {
        if (progress.value < 1f) {
            delay(delayMillis.toLong().milliseconds)
            progress.animateTo(1f, spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessLow))
        }
    }

    return graphicsLayer {
        alpha = progress.value.coerceIn(0f, 1f)
        translationY = (1f - progress.value) * 32.dp.toPx()
    }
}

@Preview(showBackground = true)
@Composable
private fun BookmarksGridPreview() {
    val verge = Site("theverge.com", "The Verge", 0xFF5000F8L)
    val bookmarks = listOf(
        BookmarkItem(BookmarkEntity(id = 1, url = "https://www.theverge.com/tech", title = "Tech", domain = verge.domain), verge),
        BookmarkItem(BookmarkEntity(id = 2, url = "https://www.theverge.com/science", title = "Science", domain = verge.domain), verge)
    )
    BookmarkMeTheme {
        BookmarksGrid(
            state = BookmarksUiState(isLoading = false, totalCount = 2, bookmarks = bookmarks),
            gridState = rememberLazyStaggeredGridState(),
            topPadding = 0.dp,
            bottomPadding = 0.dp,
            onOpen = {},
            onDelete = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun NoBookmarksPreview() {
    BookmarkMeTheme {
        BookmarksGrid(
            state = BookmarksUiState(isLoading = false),
            gridState = rememberLazyStaggeredGridState(),
            topPadding = 0.dp,
            bottomPadding = 0.dp,
            onOpen = {},
            onDelete = {}
        )
    }
}
