package com.mohannedabuhassira.bookmarkme.features.bookmark

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mohannedabuhassira.bookmarkme.core.designsystem.theme.BookmarkMeTheme
import com.mohannedabuhassira.bookmarkme.core.model.Site
import com.mohannedabuhassira.bookmarkme.core.storage.entity.BookmarkEntity
import com.mohannedabuhassira.bookmarkme.features.bookmark.components.BookmarksGrid
import com.mohannedabuhassira.bookmarkme.features.bookmark.components.BookmarksHeader
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

@Composable
internal fun BookmarksScreen(viewModel: BookmarksViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current

    BookmarksContent(
        state = state,
        searchQuery = viewModel.searchQuery,
        onSelectSite = viewModel::selectSite,
        onSearchQueryChange = viewModel::updateSearchQuery,
        onOpen = {
            try {
                uriHandler.openUri(it.bookmark.url)
            } catch (_: IllegalArgumentException) {
                Toast.makeText(context, R.string.cant_open_link, Toast.LENGTH_SHORT).show()
            }
        },
        onDelete = { viewModel.deleteBookmark(it.bookmark.id) },
        onAddClick = viewModel::requestAdd,
        onHighlightEnd = viewModel::endHighlight
    )
}

@Composable
private fun BookmarksContent(
    state: BookmarksUiState,
    searchQuery: String,
    onSelectSite: (String?) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onOpen: (BookmarkItem) -> Unit,
    onDelete: (BookmarkItem) -> Unit,
    onAddClick: () -> Unit,
    onHighlightEnd: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gridState = rememberLazyStaggeredGridState()
    val focusManager = LocalFocusManager.current
    var isSearchOpen by rememberSaveable { mutableStateOf(false) }
    val isSearchVisible = isSearchOpen || searchQuery.isNotEmpty()

    BackHandler(enabled = isSearchVisible) {
        onSearchQueryChange("")
        isSearchOpen = false
        focusManager.clearFocus()
    }

    LaunchedEffect(state.selectedDomain, state.searchQuery) {
        gridState.scrollToItem(0)
    }

    LaunchedEffect(state.highlightedId) {
        if (state.highlightedId == null) {
            return@LaunchedEffect
        }

        val index = state.bookmarks.indexOfFirst { it.bookmark.id == state.highlightedId }
        if (index >= 0) {
            launch { gridState.animateScrollToItem(index) }
        }
        delay(HIGHLIGHT_MILLIS.milliseconds)
        onHighlightEnd()
    }

    LaunchedEffect(gridState.isScrollInProgress) {
        if (gridState.isScrollInProgress) {
            focusManager.clearFocus()
        }
    }

    Scaffold(modifier = modifier) { innerPadding ->
        BookmarksHeader(
            state = state,
            searchQuery = searchQuery,
            isSearchOpen = isSearchOpen,
            onSearchOpenChange = { isSearchOpen = it },
            onSearchQueryChange = onSearchQueryChange,
            onSelectSite = onSelectSite,
            onAddClick = onAddClick,
            modifier = Modifier.pointerInput(Unit) {
                detectTapGestures(onTap = { focusManager.clearFocus() })
            }
        ) { headerHeight ->
            BookmarksGrid(
                state = state,
                gridState = gridState,
                topPadding = headerHeight,
                bottomPadding = innerPadding.calculateBottomPadding(),
                onOpen = onOpen,
                onDelete = onDelete
            )
        }
    }
}

private const val HIGHLIGHT_MILLIS = 3_000L

@Preview(showBackground = true)
@Composable
private fun BookmarksContentPreview() {
    val youTube = Site("youtube.com", "YouTube", 0xFFF80030L)
    val verge = Site("theverge.com", "The Verge", 0xFF5000F8L)
    val items = listOf(
        BookmarkItem(BookmarkEntity(id = 1, url = "https://youtube.com/watch?v=1", title = "Jetpack Compose Masterclass", domain = youTube.domain), youTube),
        BookmarkItem(BookmarkEntity(id = 2, url = "https://www.theverge.com/tech", title = "Tech", domain = verge.domain), verge)
    )
    BookmarkMeTheme {
        BookmarksContent(
            state = BookmarksUiState(
                isLoading = false,
                totalCount = 2,
                tabs = listOf(SiteTab(youTube, 1), SiteTab(verge, 1)),
                bookmarks = items
            ),
            searchQuery = "",
            onSelectSite = {},
            onSearchQueryChange = {},
            onOpen = {},
            onDelete = {},
            onAddClick = {},
            onHighlightEnd = {}
        )
    }
}
