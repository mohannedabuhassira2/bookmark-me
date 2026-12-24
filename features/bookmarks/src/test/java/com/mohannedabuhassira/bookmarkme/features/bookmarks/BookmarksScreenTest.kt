package com.mohannedabuhassira.bookmarkme.features.bookmarks

import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.core.net.toUri
import com.mohannedabuhassira.bookmarkme.core.designsystem.theme.BookmarkMeTheme
import io.mockk.MockKAnnotations
import io.mockk.every
import io.mockk.impl.annotations.RelaxedMockK
import io.mockk.verify
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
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
        every { viewModel.messages } returns flowOf()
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
    fun `a message from the view model shows in a snackbar`() {
        // given
        every { viewModel.messages } returns flowOf("Saved a link from The Verge")

        // when
        setScreen()

        // then
        composeRule.onNodeWithText("Saved a link from The Verge").assertIsDisplayed()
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
