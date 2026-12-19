package com.mohannedabuhassira.bookmarkme.features.bookmarks

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.mohannedabuhassira.bookmarkme.core.designsystem.AppIcons
import com.mohannedabuhassira.bookmarkme.core.storage.BookmarkEntity
import com.mohannedabuhassira.bookmarkme.core.common.Site
import com.mohannedabuhassira.bookmarkme.features.bookmarks.components.AppNavItem
import com.mohannedabuhassira.bookmarkme.features.bookmarks.components.AppNavigationRow
import com.mohannedabuhassira.bookmarkme.features.bookmarks.components.BookmarkCard
import com.mohannedabuhassira.bookmarkme.features.bookmarks.components.SiteTabs

@Composable
fun BookmarksScreen(
    viewModel: BookmarksViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    val siteTabs = remember(state.bookmarks, state.sites) {
        SiteTabs(state.bookmarks, state.sites)
    }

    val filteredBookmarks = remember(siteTabs, state.selectedAppKey, state.searchQuery) {
        state.bookmarks.filter { bookmark ->
            val matchesApp = state.selectedAppKey == null || siteTabs.keyOf(bookmark) == state.selectedAppKey
            val matchesSearch = state.searchQuery.isBlank() ||
                bookmark.title.contains(state.searchQuery, ignoreCase = true) ||
                bookmark.domain.contains(state.searchQuery, ignoreCase = true) ||
                bookmark.url.contains(state.searchQuery, ignoreCase = true)
            matchesApp && matchesSearch
        }
    }

    BookmarksContent(
        state = state,
        navItems = siteTabs.navItems,
        filteredBookmarks = filteredBookmarks,
        onToggleSearchExpanded = { viewModel.toggleSearchExpanded() },
        onSearchQueryChange = { viewModel.updateSearchQuery(it) },
        onClearSearch = { viewModel.updateSearchQuery("") },
        onAppSelected = { viewModel.selectAppFilter(it) },
        onOpenUrl = { openUrl(context, it) },
        onDeleteBookmark = { viewModel.deleteBookmark(it) },
        onOpenAddDialog = { viewModel.setAddDialogOpen(true) },
        onDismissAddDialog = { viewModel.setAddDialogOpen(false) },
        onAddLinkSubmit = { url ->
            viewModel.addBookmarkFromText(url) { _, message ->
                if (message != null) {
                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookmarksContent(
    state: BookmarksUiState,
    navItems: List<AppNavItem>,
    filteredBookmarks: List<BookmarkEntity>,
    onToggleSearchExpanded: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onClearSearch: () -> Unit,
    onAppSelected: (String?) -> Unit,
    onOpenUrl: (String) -> Unit,
    onDeleteBookmark: (Long) -> Unit,
    onOpenAddDialog: () -> Unit,
    onDismissAddDialog: () -> Unit,
    onAddLinkSubmit: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Bookmark Me",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                },
                actions = {
                    IconButton(onClick = onToggleSearchExpanded) {
                        Icon(
                            painter = painterResource(id = AppIcons.Search),
                            contentDescription = "Search",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onOpenAddDialog,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(
                    painter = painterResource(id = AppIcons.Add),
                    contentDescription = "Add Link"
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            // Search Input Field (when search is toggled)
            if (state.isSearchExpanded) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    OutlinedTextField(
                        value = state.searchQuery,
                        onValueChange = onSearchQueryChange,
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Search saved links...") },
                        leadingIcon = {
                            Icon(
                                painter = painterResource(id = AppIcons.Search),
                                contentDescription = null
                            )
                        },
                        trailingIcon = {
                            if (state.searchQuery.isNotEmpty()) {
                                IconButton(onClick = onClearSearch) {
                                    Icon(
                                        painter = painterResource(id = AppIcons.Clear),
                                        contentDescription = "Clear search"
                                    )
                                }
                            }
                        },
                        singleLine = true
                    )
                }
            }

            when {
                // State 1: Initial Loading State
                state.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // State 2: Confirmed Zero Bookmarks
                state.bookmarks.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(88.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource(id = AppIcons.Bookmark),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(44.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(24.dp))

                            Text(
                                text = "Wow, so empty!",
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = "Share or tap + to save a link and create your first bookmark.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // State 3: Bookmarks Populated
                else -> {
                    if (navItems.isNotEmpty()) {
                        AppNavigationRow(
                            navItems = navItems,
                            selectedAppKey = state.selectedAppKey,
                            onAppSelected = onAppSelected
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp)
                    ) {
                        if (filteredBookmarks.isEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No matching bookmarks found",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            LazyVerticalStaggeredGrid(
                                columns = StaggeredGridCells.Fixed(2),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalItemSpacing = 12.dp,
                                contentPadding = PaddingValues(vertical = 8.dp)
                            ) {
                                items(filteredBookmarks, key = { it.id }) { bookmark ->
                                    BookmarkCard(
                                        bookmark = bookmark,
                                        site = state.sites[bookmark.domain] ?: Site.unknown(bookmark.domain),
                                        onClick = { onOpenUrl(bookmark.url) },
                                        onDelete = { onDeleteBookmark(bookmark.id) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (state.isAddDialogOpen) {
            AddLinkDialog(
                isAdding = state.isAddingLink,
                onDismiss = onDismissAddDialog,
                onAddLink = onAddLinkSubmit
            )
        }
    }
}

@Composable
fun AddLinkDialog(
    isAdding: Boolean,
    onDismiss: () -> Unit,
    onAddLink: (String) -> Unit
) {
    var linkInput by remember { mutableStateOf("") }

    val groupedPresets = remember {
        listOf(
            "YouTube" to listOf(
                "Video" to "https://www.youtube.com/watch?v=hQncT4Hswhw",
                "Short" to "https://www.youtube.com/shorts/UE6J-XG6I4M",
                "Post" to "https://youtube.com/post/Ugkxkl4GNHc3Ya1bk-iVh1MRD85WGdLmOzeq?si=LEoLG7HaKHzv5KWE"
            ),
            "Facebook" to listOf(
                "Image" to "https://www.facebook.com/permalink.php?story_fbid=pfbid031iWecehza9M42V7fQvAHCprh1wBMXLjh7goB8upJMUrRCQQ6LtaS9YV5K3vohhJ1l&id=61576747526892",
                "Text" to "https://www.facebook.com/haithem.ezzat/posts/pfbid02xwePk7yy5mUNLGsFMs6JtLpLhF8ysyMVNJ3baCgx7yVHQmimeFMqKPwNy15npDS8l",
                "Video" to "https://fb.watch/LvIFdZeWjk/",
                "Multi Image" to "https://www.facebook.com/NASA/posts/pfbid02TG4Fn2heRmMP3WFu7Yg6JZVAXNbiRuMrfzL3E6LZ6YrWo7j8ncWHKw56oiSWFQbml",
                "Reel" to "https://www.facebook.com/share/v/19kFLW4jQL/"
            ),
            "Instagram" to listOf(
                "Image" to "https://www.instagram.com/p/Dgs331wIy15/",
                "Multi Image" to "https://www.instagram.com/p/Dg3cixIjprl/",
                "Video Post" to "https://www.instagram.com/reel/DgfnGKDOMP_/",
                "Reel" to "https://www.instagram.com/reel/DdyhbfkMfjT/"
            ),
            "Reddit" to listOf(
                "Text" to "https://www.reddit.com/r/germany/s/ccUG8NtWPW",
                "Image" to "https://www.reddit.com/r/ProgrammerHumor/s/zaXH8KpaXT",
                "Multi Image" to "https://www.reddit.com/r/whatisit/s/52xSiSoGWY",
                "Video" to "https://www.reddit.com/r/interestingasfuck/s/447PhTb4Hx"
            ),
            "Threads" to listOf(
                "Text" to "https://www.threads.com/share/HsSL49Ki9",
                "Image" to "https://www.threads.com/share/F5OaS6G_2",
                "Multi Image" to "https://www.threads.com/share/Is7t_pxJM",
                "Video" to "https://www.threads.com/share/FL4J7lmvO"
            ),
            "X (Twitter)" to listOf(
                "X Text" to "https://x.com/__adi18/status/2133902915517710842?s=20",
                "X Image" to "https://x.com/GaryWilliamsIT/status/2132923288041197660",
                "X Video" to "https://x.com/IffW/status/2132807990382100682",
                "X Quote Repost" to "https://x.com/Iorel_X/status/2044804713678258621",
                "X Profile" to "https://x.com/nasa"
            ),
            "TikTok" to listOf(
                "Video" to "https://www.tiktok.com/@temsbaby/video/7625065799304138005",
                "Video (Query Params)" to "https://www.tiktok.com/@zaralarsson/video/7608366870659337494?lang=en",
                "Old Video" to "https://www.tiktok.com/@scout2015/video/6718335390845095173",
                "Brand Video" to "https://www.tiktok.com/@tiktok/video/7704834703446117662",
                "Profile" to "https://www.tiktok.com/@nasa"
            ),
            "Other" to listOf(
                "GitHub Repo" to "https://github.com/saket/unfurl",
                "Wikipedia" to "https://en.wikipedia.org/wiki/Open_Graph_protocol",
                "News" to "https://www.bbc.com/news",
                "LinkedIn" to "https://www.linkedin.com/company/google",
                "Bluesky" to "https://bsky.app/profile/bsky.app",
                "Spotify" to "https://open.spotify.com/artist/06HL4z0CvFAxyc27GXpf02",
                "Blocked (403)" to "https://stackoverflow.com/questions/11227809",
                "Medium" to "https://medium.com/androiddevelopers",
                "Amazon" to "https://www.amazon.com/dp/B09SWW583J",
                "The Verge" to "https://www.theverge.com/tech",
                "Android Developers" to "https://developer.android.com/develop/ui/compose",
                "IMDb" to "https://www.imdb.com/title/tt0111161/"
            )
        )
    }

    AlertDialog(
        onDismissRequest = { if (!isAdding) onDismiss() },
        title = {
            Text(
                text = "Add Link / Test Metadata",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Paste any link or text below to trigger metadata unfurling:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = linkInput,
                    onValueChange = { linkInput = it },
                    placeholder = { Text("https://example.com/post...") },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isAdding,
                    singleLine = false,
                    maxLines = 3,
                    trailingIcon = {
                        if (linkInput.isNotEmpty()) {
                            IconButton(onClick = { linkInput = "" }, enabled = !isAdding) {
                                Icon(painterResource(AppIcons.Clear), contentDescription = "Clear text")
                            }
                        }
                    }
                )

                Text(
                    text = "Quick Test Presets:",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 200.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    groupedPresets.forEachIndexed { index, (appName, links) ->
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = appName,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                links.forEach { (label, url) ->
                                    AssistChip(
                                        onClick = { linkInput = url },
                                        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                        enabled = !isAdding
                                    )
                                }
                            }
                        }
                        if (index < groupedPresets.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 4.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            )
                        }
                    }
                }

                if (isAdding) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Fetching metadata...", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onAddLink(linkInput) },
                enabled = linkInput.isNotBlank() && !isAdding
            ) {
                Text("Add Link")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isAdding
            ) {
                Text("Cancel")
            }
        }
    )
}

private fun openUrl(
    context: Context,
    url: String
) {
    try {
        val intent = Intent(Intent.ACTION_VIEW, url.toUri())
        context.startActivity(intent)
    } catch (_: Exception) {
        Toast.makeText(context, "Cannot open URL", Toast.LENGTH_SHORT).show()
    }
}

@Preview(showBackground = true)
@Composable
fun BookmarksEmptyStatePreview() {
    MaterialTheme {
        BookmarksContent(
            state = BookmarksUiState(isLoading = false),
            navItems = emptyList(),
            filteredBookmarks = emptyList(),
            onToggleSearchExpanded = {},
            onSearchQueryChange = {},
            onClearSearch = {},
            onAppSelected = {},
            onOpenUrl = {},
            onDeleteBookmark = {},
            onOpenAddDialog = {},
            onDismissAddDialog = {},
            onAddLinkSubmit = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun BookmarksGridStatePreview() {
    val mockBookmarks = listOf(
        BookmarkEntity(
            id = 1,
            url = "https://facebook.com/posts/123",
            title = "Modern Architecture Guidelines in Compose",
            domain = "facebook.com",
            thumbnailUrl = null
        ),
        BookmarkEntity(
            id = 2,
            url = "https://youtube.com/watch?v=98765",
            title = "Jetpack Compose Modern UI Masterclass",
            domain = "youtube.com",
            thumbnailUrl = "https://example.com/thumb.jpg"
        )
    )
    val mockNavItems = SiteTabs(mockBookmarks, emptyMap()).navItems

    MaterialTheme {
        BookmarksContent(
            state = BookmarksUiState(bookmarks = mockBookmarks, isLoading = false),
            navItems = mockNavItems,
            filteredBookmarks = mockBookmarks,
            onToggleSearchExpanded = {},
            onSearchQueryChange = {},
            onClearSearch = {},
            onAppSelected = {},
            onOpenUrl = {},
            onDeleteBookmark = {},
            onOpenAddDialog = {},
            onDismissAddDialog = {},
            onAddLinkSubmit = {}
        )
    }
}
