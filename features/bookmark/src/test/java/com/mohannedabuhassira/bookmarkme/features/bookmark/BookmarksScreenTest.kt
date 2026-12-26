package com.mohannedabuhassira.bookmarkme.features.bookmark

import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.core.net.toUri
import com.mohannedabuhassira.bookmarkme.core.designsystem.theme.BookmarkMeTheme
import io.mockk.MockKAnnotations
import io.mockk.every
import io.mockk.impl.annotations.RelaxedMockK
import io.mockk.verify
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowToast

@RunWith(RobolectricTestRunner::class)
class BookmarksScreenTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @RelaxedMockK
    private lateinit var viewModel: BookmarksViewModel

    @Before
    fun setUp() {
        MockKAnnotations.init(this)
        every { viewModel.uiState } returns MutableStateFlow(
            BookmarksUiState(
                isLoading = false,
                totalCount = 2,
                tabs = listOf(SiteTab(VERGE, 1), SiteTab(YOUTUBE, 1)),
                bookmarks = listOf(ROBOTS, item(2, VERGE, title = "Gaming"))
            )
        )
        every { viewModel.searchQuery } returns ""
    }

    @Test
    fun `shows the header, the tabs and the bookmarks`() {
        // when
        setScreen()

        // then
        composeRule.onNodeWithText("Bookmark Me").assertIsDisplayed()
        composeRule.onNodeWithText("All").assertIsDisplayed()
        composeRule.onNodeWithText("Humanoid robots").assertIsDisplayed()
        composeRule.onNodeWithText("Gaming").assertIsDisplayed()
    }

    @Test
    fun `the add button asks the view model to add`() {
        // given
        setScreen()

        // when
        composeRule.onNodeWithContentDescription("Add link").performClick()

        // then
        verify { viewModel.requestAdd() }
    }

    @Test
    fun `tapping a bookmark opens its link`() {
        // given
        setScreen()

        // when
        composeRule.onNodeWithText("Humanoid robots").performClick()

        // then
        val intent = shadowOf(composeRule.activity).nextStartedActivity
        assertEquals(Intent.ACTION_VIEW, intent.action)
        assertEquals(ROBOTS.bookmark.url.toUri(), intent.data)
    }

    @Test
    fun `a link no app can open says so`() {
        // given
        shadowOf(composeRule.activity.application).checkActivities(true)
        setScreen()

        // when
        composeRule.onNodeWithText("Humanoid robots").performClick()

        // then
        assertEquals("Can't open this link", ShadowToast.getTextOfLatestToast())
    }

    @Test
    fun `tapping a tab selects its site`() {
        // given
        setScreen()

        // when
        composeRule.onNodeWithText("YouTube").performClick()

        // then
        verify { viewModel.selectSite(YOUTUBE.domain) }
    }

    @Test
    fun `back clears an open search`() {
        // given
        every { viewModel.searchQuery } returns "robots"
        setScreen()

        // when
        composeRule.runOnUiThread { composeRule.activity.onBackPressedDispatcher.onBackPressed() }
        composeRule.waitForIdle()

        // then
        verify { viewModel.updateSearchQuery("") }
    }

    @Test
    fun `a highlight stays until its three seconds are up`() {
        // given
        highlight(ROBOTS.bookmark.id, listOf(ROBOTS, item(2, VERGE, title = "Gaming")))
        setScreen()

        // when
        composeRule.mainClock.advanceTimeBy(2_900)

        // then
        verify(exactly = 0) { viewModel.endHighlight() }
    }

    @Test
    fun `a highlight ends three seconds after it shows`() {
        // given
        highlight(ROBOTS.bookmark.id, listOf(ROBOTS, item(2, VERGE, title = "Gaming")))
        setScreen()

        // when
        composeRule.mainClock.advanceTimeBy(3_100)

        // then
        verify { viewModel.endHighlight() }
    }

    @Test
    fun `a highlight still ends when scrolling interrupts the scroll to it`() {
        // given
        val bookmarks = (1L..40L).map { item(it, VERGE, title = "Bookmark $it") }
        highlight(40L, bookmarks)
        setScreen()
        composeRule.mainClock.advanceTimeBy(50)

        // when
        composeRule.onAllNodesWithText("Bookmark", substring = true).onFirst().performTouchInput { swipeDown() }
        composeRule.mainClock.advanceTimeBy(3_100)

        // then
        verify { viewModel.endHighlight() }
    }

    private fun highlight(id: Long, bookmarks: List<BookmarkItem>) {
        every { viewModel.uiState } returns MutableStateFlow(
            BookmarksUiState(isLoading = false, totalCount = bookmarks.size, bookmarks = bookmarks, highlightedId = id)
        )
        composeRule.mainClock.autoAdvance = false
    }

    private fun setScreen() {
        composeRule.setContent {
            BookmarkMeTheme {
                BookmarksScreen(viewModel = viewModel)
            }
        }
    }

    private companion object {
        val ROBOTS = item(1, VERGE, title = "Humanoid robots")
    }
}
