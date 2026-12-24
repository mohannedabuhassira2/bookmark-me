package com.mohannedabuhassira.bookmarkme.features.bookmarks.components

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.mohannedabuhassira.bookmarkme.core.designsystem.theme.BookmarkMeTheme
import com.mohannedabuhassira.bookmarkme.features.bookmarks.BookmarkItem
import com.mohannedabuhassira.bookmarkme.features.bookmarks.item
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class BookmarkCardTest {
    @get:Rule
    val composeRule = createComposeRule()

    private var clicks = 0
    private var deletes = 0

    @Test
    fun `shows the site, the title, the subtitle and when it was saved`() {
        // given
        val item = item(1, title = "Humanoid robots", description = "Robots are coming")

        // when
        setCard(item)

        // then
        composeRule.onNodeWithText("The Verge").assertIsDisplayed()
        composeRule.onNodeWithText("Humanoid robots").assertIsDisplayed()
        composeRule.onNodeWithText("Robots are coming").assertIsDisplayed()
        composeRule.onNodeWithText("Saved just now").assertIsDisplayed()
    }

    @Test
    fun `tapping the card opens it`() {
        // given
        setCard(item(1, title = "Humanoid robots"))

        // when
        composeRule.onNodeWithText("Humanoid robots").performClick()

        // then
        assertEquals(1, clicks)
        assertEquals(0, deletes)
    }

    @Test
    fun `the delete button deletes it`() {
        // given
        setCard(item(1))

        // when
        composeRule.onNodeWithContentDescription("Delete").performClick()

        // then
        assertEquals(1, deletes)
        assertEquals(0, clicks)
    }

    @Test
    fun `a short subtitle has no show more button`() {
        // when
        setCard(item(1, description = "Short"))

        // then
        composeRule.onNodeWithText("Show more").assertDoesNotExist()
    }

    @Test
    fun `a long subtitle is cut off with a button that shows the rest and hides it again`() {
        // given
        setCard(item(1, description = (1..60).joinToString("\n") { "Line $it" }))

        // when
        composeRule.onNodeWithText("Show more").performClick()

        // then
        composeRule.onNodeWithText("Show less").performClick()
        composeRule.onNodeWithText("Show more").assertIsDisplayed()
    }

    private fun setCard(item: BookmarkItem) {
        composeRule.setContent {
            BookmarkMeTheme {
                BookmarkCard(item = item, onClick = { clicks++ }, onDelete = { deletes++ })
            }
        }
    }
}
