package com.mohannedabuhassira.bookmarkme.features.bookmarks

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.mohannedabuhassira.bookmarkme.features.bookmarks.components.AddLinkSheet
import com.mohannedabuhassira.bookmarkme.features.bookmarks.components.BookmarksGrid
import com.mohannedabuhassira.bookmarkme.features.bookmarks.components.BookmarksHeader

@Composable
internal fun BookmarksScreen(viewModel: BookmarksViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { snackbarHostState.showSnackbar(it) }
    }

    BookmarksContent(
        state = state,
        searchQuery = viewModel.searchQuery,
        snackbarHostState = snackbarHostState,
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
        onAddLinkOpenChange = viewModel::setAddLinkOpen,
        onAddLink = viewModel::addLink,
        onAddAllTestLinks = viewModel::addAllTestLinks,
        onRemoveAllTestLinks = viewModel::removeAllTestLinks
    )
}

@Composable
private fun BookmarksContent(
    state: BookmarksUiState,
    searchQuery: String,
    snackbarHostState: SnackbarHostState,
    onSelectSite: (String?) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onOpen: (BookmarkItem) -> Unit,
    onDelete: (BookmarkItem) -> Unit,
    onAddLinkOpenChange: (Boolean) -> Unit,
    onAddLink: (String) -> Unit,
    onAddAllTestLinks: () -> Unit,
    onRemoveAllTestLinks: () -> Unit,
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

    LaunchedEffect(gridState.isScrollInProgress) {
        if (gridState.isScrollInProgress) {
            focusManager.clearFocus()
        }
    }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        BookmarksHeader(
            state = state,
            searchQuery = searchQuery,
            isSearchOpen = isSearchOpen,
            onSearchOpenChange = { isSearchOpen = it },
            onSearchQueryChange = onSearchQueryChange,
            onSelectSite = onSelectSite,
            onAddClick = { onAddLinkOpenChange(true) },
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

    if (state.addLink.isOpen) {
        AddLinkSheet(
            state = state.addLink,
            onDismiss = { onAddLinkOpenChange(false) },
            onSave = onAddLink,
            onAddAllTestLinks = onAddAllTestLinks,
            onRemoveAllTestLinks = onRemoveAllTestLinks
        )
    }
}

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
            snackbarHostState = remember { SnackbarHostState() },
            onSelectSite = {},
            onSearchQueryChange = {},
            onOpen = {},
            onDelete = {},
            onAddLinkOpenChange = {},
            onAddLink = {},
            onAddAllTestLinks = {},
            onRemoveAllTestLinks = {}
        )
    }
}
