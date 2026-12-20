package com.mohannedabuhassira.bookmarkme.features.bookmarks

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridState
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.mohannedabuhassira.bookmarkme.core.common.Site
import com.mohannedabuhassira.bookmarkme.core.designsystem.AppIcons
import com.mohannedabuhassira.bookmarkme.core.storage.BookmarkEntity
import com.mohannedabuhassira.bookmarkme.features.bookmarks.components.AddLinkSheet
import com.mohannedabuhassira.bookmarkme.features.bookmarks.components.BookmarksGrid
import com.mohannedabuhassira.bookmarkme.features.bookmarks.components.BookmarksHeader
import com.mohannedabuhassira.bookmarkme.features.bookmarks.components.HidingHeader
import com.mohannedabuhassira.bookmarkme.features.bookmarks.components.NoBookmarks
import com.mohannedabuhassira.bookmarkme.features.bookmarks.components.NoResults
import com.mohannedabuhassira.bookmarkme.features.bookmarks.components.SiteTabsRow

@Composable
fun BookmarksScreen(viewModel: BookmarksViewModel) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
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
        onOpen = { openUrl(context, it.bookmark.url) },
        onDelete = { viewModel.deleteBookmark(it.bookmark.id) },
        onAddLinkOpenChange = viewModel::setAddLinkOpen,
        onAddLink = viewModel::addLink,
        onAddAllTestLinks = viewModel::addAllTestLinks,
        onRemoveAllTestLinks = viewModel::removeAllTestLinks
    )
}

@Composable
fun BookmarksContent(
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

    // A new tab or search starts at the newest bookmark. Otherwise the grid keeps the card that
    // was at the top in view, wherever it now is in the list.
    LaunchedEffect(state.selectedDomain, state.searchQuery) {
        gridState.scrollToItem(0)
    }

    // Scrolling the cards puts the keyboard away, which closes an empty search.
    LaunchedEffect(gridState.isScrollInProgress) {
        if (gridState.isScrollInProgress) {
            focusManager.clearFocus()
        }
    }

    Scaffold(
        modifier = modifier,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onAddLinkOpenChange(true) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(
                    painter = painterResource(AppIcons.Add),
                    contentDescription = "Add link"
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        HidingHeader(
            showKey = listOf(state.selectedDomain, state.searchQuery, state.bookmarks.size),
            // A tap on empty space puts the keyboard away too.
            modifier = Modifier.pointerInput(Unit) {
                detectTapGestures(onTap = { focusManager.clearFocus() })
            },
            header = {
                Column(modifier = Modifier.statusBarsPadding()) {
                    BookmarksHeader(
                        canSearch = state.totalCount > 0,
                        searchQuery = searchQuery,
                        isSearchOpen = isSearchOpen,
                        onSearchOpenChange = { isSearchOpen = it },
                        onSearchQueryChange = onSearchQueryChange
                    )
                    if (state.tabs.isNotEmpty()) {
                        SiteTabsRow(
                            tabs = state.tabs,
                            totalCount = state.totalCount,
                            selectedDomain = state.selectedDomain,
                            onSelect = onSelectSite
                        )
                    }
                }
            }
        ) { headerHeight ->
            Content(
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

@Composable
private fun Content(
    state: BookmarksUiState,
    gridState: LazyStaggeredGridState,
    topPadding: Dp,
    bottomPadding: Dp,
    onOpen: (BookmarkItem) -> Unit,
    onDelete: (BookmarkItem) -> Unit
) {
    val contentModifier = Modifier.padding(top = topPadding)
    when {
        state.isLoading -> {
            Box(
                modifier = contentModifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        state.totalCount == 0 -> NoBookmarks(modifier = contentModifier)

        state.bookmarks.isEmpty() -> NoResults(modifier = contentModifier)

        else -> {
            BookmarksGrid(
                items = state.bookmarks,
                state = gridState,
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = topPadding + 4.dp,
                    bottom = bottomPadding + FAB_CLEARANCE
                ),
                onOpen = onOpen,
                onDelete = onDelete,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

private fun openUrl(context: Context, url: String) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
    } catch (_: Exception) {
        Toast.makeText(context, "Can't open this link", Toast.LENGTH_SHORT).show()
    }
}

/** Room below the last cards, so the add button never covers them. */
private val FAB_CLEARANCE = 88.dp

@Preview(showBackground = true)
@Composable
private fun BookmarksContentPreview() {
    val youTube = Site("youtube.com", "YouTube", 0xFFF80030L)
    val verge = Site("theverge.com", "The Verge", 0xFF5000F8L)
    val items = listOf(
        BookmarkItem(BookmarkEntity(id = 1, url = "https://youtube.com/watch?v=1", title = "Jetpack Compose Masterclass", domain = youTube.domain), youTube),
        BookmarkItem(BookmarkEntity(id = 2, url = "https://www.theverge.com/tech", title = "Tech", domain = verge.domain), verge)
    )
    MaterialTheme {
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
