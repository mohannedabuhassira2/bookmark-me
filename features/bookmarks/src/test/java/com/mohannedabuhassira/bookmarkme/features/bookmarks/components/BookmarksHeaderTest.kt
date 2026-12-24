package com.mohannedabuhassira.bookmarkme.features.bookmarks.components

import androidx.compose.material3.Text
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.mohannedabuhassira.bookmarkme.core.designsystem.theme.BookmarkMeTheme
import com.mohannedabuhassira.bookmarkme.features.bookmarks.BookmarksUiState
import com.mohannedabuhassira.bookmarkme.features.bookmarks.SiteTab
import com.mohannedabuhassira.bookmarkme.features.bookmarks.VERGE
import com.mohannedabuhassira.bookmarkme.features.bookmarks.YOUTUBE
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class BookmarksHeaderTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val searchOpenChanges = mutableListOf<Boolean>()
    private val searchQueries = mutableListOf<String>()
    private val selectedSites = mutableListOf<String?>()
    private var addClicks = 0

    @Test
    fun `with nothing saved, there's no search and no tabs`() {
        // when
        setHeader(BookmarksUiState(isLoading = false, totalCount = 0))

        // then
        composeRule.onNodeWithText("Bookmark Me").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Search").assertDoesNotExist()
        composeRule.onNodeWithText("All").assertDoesNotExist()
    }

    @Test
    fun `the add button asks to add a link`() {
        // given
        setHeader(SAVED)

        // when
        composeRule.onNodeWithContentDescription("Add link").performClick()

        // then
        assertEquals(1, addClicks)
    }

    @Test
    fun `the search button asks to open the search`() {
        // given
        setHeader(SAVED)

        // when
        composeRule.onNodeWithContentDescription("Search").performClick()

        // then
        assertEquals(listOf(true), searchOpenChanges)
    }

    @Test
    fun `typing in the open search changes the query`() {
        // given
        setHeader(SAVED, isSearchOpen = true)

        // when
        composeRule.onNode(hasSetTextAction()).performTextInput("robots")

        // then
        composeRule.onNodeWithText("Search your bookmarks").assertIsDisplayed()
        assertEquals(listOf("robots"), searchQueries)
    }

    @Test
    fun `closing the search clears the query`() {
        // given
        setHeader(SAVED, searchQuery = "robots")

        // when
        composeRule.onNodeWithContentDescription("Close search").performClick()

        // then
        assertEquals(listOf(""), searchQueries)
        assertEquals(listOf(false), searchOpenChanges)
    }

    @Test
    fun `there's an all tab, then a tab per site with its count`() {
        // when
        setHeader(SAVED)

        // then
        composeRule.onNodeWithText("All").assertIsDisplayed()
        composeRule.onNodeWithText("3").assertIsDisplayed()
        composeRule.onNodeWithText("The Verge").assertIsDisplayed()
        composeRule.onNodeWithText("YouTube").assertIsDisplayed()
    }

    @Test
    fun `tapping a tab selects its site, and all selects every site`() {
        // given
        setHeader(SAVED.copy(selectedDomain = VERGE.domain))

        // when
        composeRule.onNodeWithText("YouTube").performClick()
        composeRule.onNodeWithText("All").performClick()

        // then
        assertEquals(listOf(YOUTUBE.domain, null), selectedSites)
    }

    @Test
    fun `the content is shown under the header`() {
        // when
        composeRule.setContent {
            BookmarkMeTheme {
                BookmarksHeader(
                    state = SAVED,
                    searchQuery = "",
                    isSearchOpen = false,
                    onSearchOpenChange = { searchOpenChanges += it },
                    onSearchQueryChange = { searchQueries += it },
                    onSelectSite = { selectedSites += it },
                    onAddClick = { addClicks++ }
                ) {
                    Text("The grid")
                }
            }
        }

        // then
        composeRule.onNodeWithText("The grid").assertIsDisplayed()
    }

    private fun setHeader(state: BookmarksUiState, searchQuery: String = "", isSearchOpen: Boolean = false) {
        composeRule.setContent {
            BookmarkMeTheme {
                BookmarksHeader(
                    state = state,
                    searchQuery = searchQuery,
                    isSearchOpen = isSearchOpen,
                    onSearchOpenChange = { searchOpenChanges += it },
                    onSearchQueryChange = { searchQueries += it },
                    onSelectSite = { selectedSites += it },
                    onAddClick = { addClicks++ }
                ) {}
            }
        }
    }

    private companion object {
        val SAVED = BookmarksUiState(
            isLoading = false,
            totalCount = 3,
            tabs = listOf(SiteTab(VERGE, 2), SiteTab(YOUTUBE, 1))
        )
    }
}
