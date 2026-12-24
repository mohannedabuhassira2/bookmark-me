package com.mohannedabuhassira.bookmarkme.features.add

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.mohannedabuhassira.bookmarkme.core.data.preview.BookmarkPreview
import com.mohannedabuhassira.bookmarkme.core.designsystem.theme.BookmarkMeTheme
import com.mohannedabuhassira.bookmarkme.core.model.Site
import io.mockk.MockKAnnotations
import io.mockk.every
import io.mockk.impl.annotations.RelaxedMockK
import io.mockk.verify
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class AddScreenTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @RelaxedMockK
    private lateinit var viewModel: AddViewModel

    private val state = MutableStateFlow(AddUiState())

    @Before
    fun setUp() {
        MockKAnnotations.init(this)
        every { viewModel.uiState } returns state
        every { viewModel.text } returns ""
    }

    @Test
    fun `with nothing typed, it asks for a link and can't save`() {
        // when
        setScreen()

        // then
        composeRule.onNodeWithText("Paste a link to see its post").assertIsDisplayed()
        composeRule.onNodeWithText("Save").assertIsNotEnabled()
    }

    @Test
    fun `typing asks the view model to change the text`() {
        // given
        setScreen()

        // when
        composeRule.onNode(hasSetTextAction()).performTextInput("https://theverge.com")

        // then
        verify { viewModel.updateText("https://theverge.com") }
    }

    @Test
    fun `a loaded post shows its site, title and description, and saves`() {
        // given
        state.value = AddUiState(PreviewState.Loaded(BookmarkPreview(VERGE, "Robots", "About robots", null)))
        setScreen()

        // when
        composeRule.onNodeWithText("Save").performClick()

        // then
        composeRule.onNodeWithText("The Verge").assertIsDisplayed()
        composeRule.onNodeWithText("Robots").assertIsDisplayed()
        composeRule.onNodeWithText("About robots").assertIsDisplayed()
        verify { viewModel.save() }
    }

    @Test
    fun `a page that couldn't be read can still be saved`() {
        // when
        state.value = AddUiState(PreviewState.NotLoaded(VERGE))
        setScreen()

        // then
        composeRule.onNodeWithText("Couldn't read this page. Save it anyway, and its preview loads later.").assertIsDisplayed()
        composeRule.onNodeWithText("Save").assertIsEnabled()
    }

    @Test
    fun `while saving, it says so and can't save again`() {
        // when
        state.value = AddUiState(PreviewState.NotLoaded(VERGE), isSaving = true)
        setScreen()

        // then
        composeRule.onNodeWithText("Saving…").assertIsDisplayed()
        composeRule.onNodeWithText("Saving…").assertIsNotEnabled()
    }

    @Test
    fun `the close button asks the view model to close`() {
        // given
        setScreen()

        // when
        composeRule.onNodeWithContentDescription("Close").performClick()

        // then
        verify { viewModel.close() }
    }

    private fun setScreen() {
        composeRule.setContent {
            BookmarkMeTheme {
                AddScreen(viewModel = viewModel)
            }
        }
        composeRule.waitUntilExactlyOneExists(hasText("Add bookmark"))
    }

    private companion object {
        val VERGE = Site("theverge.com", "The Verge", 0xFF5000F8L)
    }
}
