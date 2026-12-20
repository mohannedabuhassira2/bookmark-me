package com.mohannedabuhassira.bookmarkme.features.bookmarks.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridState
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mohannedabuhassira.bookmarkme.features.bookmarks.BookmarkItem

@Composable
fun BookmarksGrid(
    items: List<BookmarkItem>,
    state: LazyStaggeredGridState,
    contentPadding: PaddingValues,
    onOpen: (BookmarkItem) -> Unit,
    onDelete: (BookmarkItem) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyVerticalStaggeredGrid(
        columns = StaggeredGridCells.Adaptive(MIN_CARD_WIDTH),
        state = state,
        modifier = modifier,
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalItemSpacing = 12.dp
    ) {
        items(items, key = { it.bookmark.id }) { item ->
            BookmarkCard(
                item = item,
                onClick = { onOpen(item) },
                onDelete = { onDelete(item) },
                modifier = Modifier.animateItem()
            )
        }
    }
}

private val MIN_CARD_WIDTH = 170.dp
