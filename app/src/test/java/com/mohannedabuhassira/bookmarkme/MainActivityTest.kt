package com.mohannedabuhassira.bookmarkme

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.HiltTestApplication
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@HiltAndroidTest
@RunWith(RobolectricTestRunner::class)
@Config(application = HiltTestApplication::class)
class MainActivityTest {
    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `opens on the bookmarks screen, empty on a fresh install`() {
        // given a fresh install

        // when the activity starts
        composeRule.waitUntilExactlyOneExists(hasText("Wow, so empty!"))

        // then
        composeRule.onNodeWithText("Bookmark Me").assertIsDisplayed()
        composeRule.onNodeWithText("Wow, so empty!").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Add link").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Search").assertDoesNotExist()
    }

    @Test
    fun `the add button opens the add-link sheet`() {
        // given
        val addButton = composeRule.onNodeWithContentDescription("Add link")

        // when
        addButton.performClick()

        // then
        composeRule.onNodeWithText("Paste a link, or any text with one in it.").assertIsDisplayed()
    }
}
