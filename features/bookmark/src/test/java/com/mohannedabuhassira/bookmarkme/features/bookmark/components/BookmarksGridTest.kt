package com.mohannedabuhassira.bookmarkme.features.bookmark.components

import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridState
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.mohannedabuhassira.bookmarkme.core.designsystem.theme.BookmarkMeTheme
import com.mohannedabuhassira.bookmarkme.features.bookmark.BookmarkItem
import com.mohannedabuhassira.bookmarkme.features.bookmark.BookmarksUiState
import com.mohannedabuhassira.bookmarkme.features.bookmark.YOUTUBE
import com.mohannedabuhassira.bookmarkme.features.bookmark.item
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class BookmarksGridTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val opened = mutableListOf<BookmarkItem>()

    @Test
    fun `shows a spinner while the bookmarks load`() {
        // when
        setGrid(BookmarksUiState(isLoading = true))

        // then
        composeRule.onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate)).assertIsDisplayed()
    }

    @Test
    fun `with nothing saved, explains how to save a first bookmark`() {
        // when
        setGrid(BookmarksUiState(isLoading = false, totalCount = 0))

        // then
        composeRule.onNodeWithText("Wow, so empty!").assertIsDisplayed()
        composeRule.onNodeWithText("Share a link from any app, or tap + at the top, to save your first bookmark.").assertIsDisplayed()
    }

    @Test
    fun `with nothing matching the search, says nothing was found`() {
        // when
        setGrid(BookmarksUiState(isLoading = false, totalCount = 2, bookmarks = emptyList()))

        // then
        composeRule.onNodeWithText("Nothing found").assertIsDisplayed()
        composeRule.onNodeWithText("Wow, so empty!").assertDoesNotExist()
    }

    @Test
    fun `shows a card per bookmark, and tapping one opens it`() {
        // given
        val robots = item(1, title = "Humanoid robots")
        val gaming = item(2, YOUTUBE, title = "Gaming")
        setGrid(BookmarksUiState(isLoading = false, totalCount = 2, bookmarks = listOf(robots, gaming)))

        // when
        composeRule.onNodeWithText("Gaming").performClick()

        // then
        composeRule.onNodeWithText("Humanoid robots").assertIsDisplayed()
        assertEquals(listOf(gaming), opened)
    }

    @Test
    fun `at the top, newly saved bookmarks show at the top`() {
        // given
        var state by mutableStateOf(BookmarksUiState(isLoading = false, totalCount = 0))
        lateinit var gridState: LazyStaggeredGridState
        composeRule.setContent {
            BookmarkMeTheme {
                gridState = rememberLazyStaggeredGridState()
                BookmarksGrid(state, gridState, topPadding = 120.dp, bottomPadding = 0.dp, onOpen = {}, onDelete = {})
            }
        }

        // when
        (1L..12L).forEach { id ->
            val bookmarks = listOf(item(id, title = "Bookmark $id")) + state.bookmarks
            state = state.copy(totalCount = bookmarks.size, bookmarks = bookmarks)
            composeRule.waitForIdle()
        }

        // then
        assertEquals(0, gridState.firstVisibleItemIndex)
        composeRule.onNodeWithText("Bookmark 12").assertIsDisplayed()
    }

    private fun setGrid(state: BookmarksUiState) {
        composeRule.setContent {
            BookmarkMeTheme {
                BookmarksGrid(
                    state = state,
                    gridState = rememberLazyStaggeredGridState(),
                    topPadding = 0.dp,
                    bottomPadding = 0.dp,
                    onOpen = { opened += it },
                    onDelete = {}
                )
            }
        }
    }
}
