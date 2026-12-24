package com.mohannedabuhassira.bookmarkme.features.bookmark.testlinks

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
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
import org.robolectric.shadows.ShadowToast

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class TestLinksButtonTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @RelaxedMockK
    private lateinit var viewModel: TestLinksViewModel

    private val progress = MutableStateFlow<Progress?>(null)
    private val picked = mutableListOf<String>()

    @Before
    fun setUp() {
        MockKAnnotations.init(this)
        every { viewModel.progress } returns progress
        every { viewModel.messages } returns flowOf()
    }

    @Test
    fun `picking a test link asks to add it and closes the sheet`() {
        // given
        setButton()
        composeRule.onNodeWithText("Test links", useUnmergedTree = true).performClick()
        composeRule.waitUntilExactlyOneExists(hasText("Add all"))

        // when
        composeRule.onNodeWithText("Short Link").performClick()

        // then
        assertEquals(listOf("https://youtu.be/kJQP7kiw5Fk"), picked)
        composeRule.waitUntilDoesNotExist(hasText("Add all"))
    }

    @Test
    fun `add all asks the view model to add them`() {
        // given
        setButton()
        composeRule.onNodeWithText("Test links", useUnmergedTree = true).performClick()
        composeRule.waitUntilExactlyOneExists(hasText("Add all"))

        // when
        composeRule.onNodeWithText("Add all").performClick()

        // then
        verify { viewModel.addAll() }
    }

    @Test
    fun `the button counts the test links being added`() {
        // given
        progress.value = Progress(3, 10)

        // when
        setButton()

        // then
        composeRule.onNodeWithText("3 of 10", useUnmergedTree = true).assertExists()
    }

    @Test
    fun `the open sheet counts the test links being added as they're added`() {
        // given
        setButton()
        composeRule.onNodeWithText("Test links", useUnmergedTree = true).performClick()
        composeRule.waitUntilExactlyOneExists(hasText("Add all"))

        // when
        progress.value = Progress(3, 10)
        composeRule.waitForIdle()
        progress.value = Progress(4, 10)
        composeRule.waitForIdle()

        // then
        composeRule.onAllNodesWithText("4 of 10", useUnmergedTree = true).assertCountEquals(2)
    }

    @Test
    fun `a message from the view model shows`() {
        // given
        every { viewModel.messages } returns flowOf("Removed 1 test link")

        // when
        setButton()
        composeRule.waitForIdle()

        // then
        assertEquals("Removed 1 test link", ShadowToast.getTextOfLatestToast())
    }

    private fun setButton() {
        composeRule.setContent {
            BookmarkMeTheme {
                TestLinksButton(viewModel = viewModel, onPick = { picked += it })
            }
        }
    }
}
