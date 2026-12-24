package com.mohannedabuhassira.bookmarkme.features.bookmarks.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.mohannedabuhassira.bookmarkme.core.designsystem.AppIcons
import com.mohannedabuhassira.bookmarkme.core.designsystem.theme.BookmarkMeTheme
import com.mohannedabuhassira.bookmarkme.core.model.Site
import com.mohannedabuhassira.bookmarkme.features.bookmarks.BookmarksUiState
import com.mohannedabuhassira.bookmarkme.features.bookmarks.R
import com.mohannedabuhassira.bookmarkme.features.bookmarks.SiteTab
import com.mohannedabuhassira.bookmarkme.features.bookmarks.util.brandColor
import com.mohannedabuhassira.bookmarkme.features.bookmarks.util.brandTint

@Composable
internal fun BookmarksHeader(
    state: BookmarksUiState,
    searchQuery: String,
    isSearchOpen: Boolean,
    onSearchOpenChange: (Boolean) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSelectSite: (String?) -> Unit,
    onAddClick: () -> Unit,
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

    LaunchedEffect(state.selectedDomain, searchQuery, state.bookmarks.size) {
        headerOffsetPx = 0f
    }

    Box(modifier = modifier.nestedScroll(connection)) {
        content(with(LocalDensity.current) { headerHeightPx.toDp() })
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .onSizeChanged { headerHeightPx = it.height }
                .graphicsLayer { translationY = headerOffsetPx }
                .background(background)
                .statusBarsPadding()
        ) {
            TitleBar(
                canSearch = state.totalCount > 0,
                searchQuery = searchQuery,
                isSearchOpen = isSearchOpen,
                onSearchOpenChange = onSearchOpenChange,
                onSearchQueryChange = onSearchQueryChange,
                onAddClick = onAddClick
            )
            if (state.tabs.isNotEmpty()) {
                SiteTabs(
                    tabs = state.tabs,
                    totalCount = state.totalCount,
                    selectedDomain = state.selectedDomain,
                    onSelect = onSelectSite
                )
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .windowInsetsTopHeight(WindowInsets.statusBars)
                .background(background)
        )
    }
}

@Composable
private fun TitleBar(
    canSearch: Boolean,
    searchQuery: String,
    isSearchOpen: Boolean,
    onSearchOpenChange: (Boolean) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onAddClick: () -> Unit
) {
    val isSearchVisible = isSearchOpen || searchQuery.isNotEmpty()

    Column(modifier = Modifier.padding(start = 20.dp, end = 16.dp, top = 16.dp, bottom = 4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.app_title),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            if (canSearch) {
                IconButton(
                    onClick = {
                        if (isSearchVisible) {
                            onSearchQueryChange("")
                        }
                        onSearchOpenChange(!isSearchVisible)
                    }
                ) {
                    Icon(
                        painter = painterResource(if (isSearchVisible) AppIcons.Clear else AppIcons.Search),
                        contentDescription = stringResource(if (isSearchVisible) R.string.close_search else R.string.search)
                    )
                }
            }
            IconButton(onClick = onAddClick) {
                Icon(
                    painter = painterResource(AppIcons.Add),
                    contentDescription = stringResource(R.string.add_link)
                )
            }
        }

        AnimatedVisibility(
            visible = isSearchVisible,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            SearchField(
                query = searchQuery,
                onQueryChange = onSearchQueryChange,
                onClose = { onSearchOpenChange(false) },
                modifier = Modifier.padding(top = 16.dp)
            )
        }
    }
}

@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    var hadFocus by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    TextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier
            .widthIn(max = 640.dp)
            .fillMaxWidth()
            .focusRequester(focusRequester)
            .onFocusChanged { focus ->
                if (focus.isFocused) {
                    hadFocus = true
                } else if (hadFocus && query.isEmpty()) {
                    onClose()
                }
            },
        placeholder = { Text(stringResource(R.string.search_placeholder)) },
        leadingIcon = {
            Icon(
                painter = painterResource(AppIcons.Search),
                contentDescription = null
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        painter = painterResource(AppIcons.Clear),
                        contentDescription = stringResource(R.string.clear_search)
                    )
                }
            }
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
        shape = CircleShape,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        )
    )
}

@Composable
private fun SiteTabs(
    tabs: List<SiteTab>,
    totalCount: Int,
    selectedDomain: String?,
    onSelect: (String?) -> Unit
) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        item(key = "all") {
            val primary = MaterialTheme.colorScheme.primary
            TabChip(
                name = stringResource(R.string.all_sites),
                count = totalCount,
                color = primary,
                selected = selectedDomain == null,
                onClick = { onSelect(null) }
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(primary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(AppIcons.Bookmark),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
        items(tabs, key = { it.site.domain }) { tab ->
            TabChip(
                name = tab.site.name,
                count = tab.count,
                color = tab.site.brandColor,
                selected = tab.site.domain == selectedDomain,
                onClick = { onSelect(tab.site.domain) }
            ) {
                AsyncImage(
                    model = rememberFaviconRequest(tab.site),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            }
        }
    }
}

@Composable
private fun TabChip(
    name: String,
    count: Int,
    color: Color,
    selected: Boolean,
    onClick: () -> Unit,
    icon: @Composable () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (selected) brandTint(color) else MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.5.dp, if (selected) color else Color.Transparent)
    ) {
        Row(
            modifier = Modifier.padding(start = 6.dp, end = 14.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(modifier = Modifier.size(28.dp)) {
                icon()
            }
            Text(
                text = name,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BookmarksHeaderPreview() {
    val verge = Site("theverge.com", "The Verge", 0xFF5000F8L)
    val youTube = Site("youtube.com", "YouTube", 0xFFF80030L)
    BookmarkMeTheme {
        BookmarksHeader(
            state = BookmarksUiState(
                isLoading = false,
                totalCount = 3,
                tabs = listOf(SiteTab(verge, 2), SiteTab(youTube, 1)),
                selectedDomain = verge.domain
            ),
            searchQuery = "",
            isSearchOpen = false,
            onSearchOpenChange = {},
            onSearchQueryChange = {},
            onSelectSite = {},
            onAddClick = {}
        ) {}
    }
}
