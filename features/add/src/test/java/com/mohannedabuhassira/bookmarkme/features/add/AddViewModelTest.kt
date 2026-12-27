package com.mohannedabuhassira.bookmarkme.features.add

import androidx.compose.runtime.snapshots.Snapshot
import androidx.lifecycle.SavedStateHandle
import com.mohannedabuhassira.bookmarkme.core.data.preview.BookmarkPreview
import com.mohannedabuhassira.bookmarkme.core.data.preview.BookmarkPreviewer
import com.mohannedabuhassira.bookmarkme.core.data.save.BookmarkHighlight
import com.mohannedabuhassira.bookmarkme.core.data.save.BookmarkSaver
import com.mohannedabuhassira.bookmarkme.core.data.save.SaveResult
import com.mohannedabuhassira.bookmarkme.core.model.Site
import com.mohannedabuhassira.bookmarkme.core.storage.entity.BookmarkEntity
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.impl.annotations.RelaxedMockK
import io.mockk.verify
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import okhttp3.HttpUrl.Companion.toHttpUrl
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class AddViewModelTest {
    @MockK
    private lateinit var savedStateHandle: SavedStateHandle

    @MockK
    private lateinit var previewer: BookmarkPreviewer

    @MockK
    private lateinit var bookmarkSaver: BookmarkSaver

    @RelaxedMockK
    private lateinit var bookmarkHighlight: BookmarkHighlight

    private val dispatcher = StandardTestDispatcher()

    private lateinit var sut: AddViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        MockKAnnotations.init(this)
        every { savedStateHandle.get<String>("url") } returns null
        sut = AddViewModel(savedStateHandle, previewer, bookmarkSaver, bookmarkHighlight)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `with nothing typed, there's nothing to preview or save`() = runTest(dispatcher) {
        // when
        collectState()
        advanceUntilIdle()

        // then
        assertEquals(AddUiState(preview = PreviewState.Empty), sut.uiState.value)
        assertEquals(false, sut.uiState.value.canSave)
    }

    @Test
    fun `text without a link says there's none`() = runTest(dispatcher) {
        // given
        collectState()

        // when
        type("just some words")
        advanceUntilIdle()

        // then
        assertEquals(PreviewState.NoLink, sut.uiState.value.preview)
    }

    @Test
    fun `a link shows its site while the page is read, then the post`() = runTest(dispatcher) {
        // given
        coEvery { previewer.preview(LINK) } returns ROBOTS
        collectState()

        // when
        type("Look at this ${LINK}")
        runCurrent()

        // then
        assertEquals(PreviewState.Loading(Site.unknown(LINK)), sut.uiState.value.preview)
        assertTrue(sut.uiState.value.canSave)
        advanceUntilIdle()
        assertEquals(PreviewState.Loaded(ROBOTS), sut.uiState.value.preview)
    }

    @Test
    fun `a page that couldn't be read can still be saved`() = runTest(dispatcher) {
        // given
        coEvery { previewer.preview(LINK) } returns ROBOTS.copy(title = null, description = null, imageUrl = null)
        collectState()

        // when
        type(LINK.toString())
        advanceUntilIdle()

        // then
        assertEquals(PreviewState.NotLoaded(VERGE), sut.uiState.value.preview)
        assertTrue(sut.uiState.value.canSave)
    }

    @Test
    fun `a link it was opened with is previewed`() = runTest(dispatcher) {
        // given
        every { savedStateHandle.get<String>("url") } returns LINK.toString()
        coEvery { previewer.preview(LINK) } returns ROBOTS
        sut = AddViewModel(savedStateHandle, previewer, bookmarkSaver, bookmarkHighlight)

        // when
        collectState()
        advanceUntilIdle()

        // then
        assertEquals(LINK.toString(), sut.text)
        assertEquals(PreviewState.Loaded(ROBOTS), sut.uiState.value.preview)
    }

    @Test
    fun `saving saves the link in the text once, then closes`() = runTest(dispatcher) {
        // given
        val saving = CompletableDeferred<SaveResult>()
        coEvery { previewer.preview(LINK) } returns ROBOTS
        coEvery { bookmarkSaver.save(LINK.toString()) } coAnswers { saving.await() }
        collectState()
        type("Look at this $LINK")
        advanceUntilIdle()

        // when
        sut.save()
        sut.save()
        runCurrent()

        // then
        assertTrue(sut.uiState.value.isSaving)
        assertEquals(false, sut.uiState.value.canSave)
        saving.complete(SaveResult.Saved(BookmarkEntity(id = 1, url = LINK.toString(), title = "Robots", domain = VERGE.domain), "The Verge"))
        sut.closed.first()
        coVerify(exactly = 1) { bookmarkSaver.save(LINK.toString()) }
    }

    @Test
    fun `a saved bookmark is highlighted once it closes`() = runTest(dispatcher) {
        // given
        coEvery { previewer.preview(LINK) } returns ROBOTS
        coEvery { bookmarkSaver.save(LINK.toString()) } returns
            SaveResult.Saved(BookmarkEntity(id = 7, url = LINK.toString(), title = "Robots", domain = VERGE.domain), "The Verge")
        type("$LINK")

        // when
        sut.save()
        sut.closed.first()

        // then
        verify { bookmarkHighlight.request(7) }
    }

    @Test
    fun `nothing is highlighted when nothing was saved`() = runTest(dispatcher) {
        // given
        coEvery { previewer.preview(LINK) } returns ROBOTS
        coEvery { bookmarkSaver.save(LINK.toString()) } returns SaveResult.NoLink
        type("$LINK")

        // when
        sut.save()
        sut.closed.first()

        // then
        verify(exactly = 0) { bookmarkHighlight.request(any()) }
    }

    @Test
    fun `text without a link isn't saved`() = runTest(dispatcher) {
        // given
        type("no link")

        // when
        sut.save()
        advanceUntilIdle()

        // then
        coVerify(exactly = 0) { bookmarkSaver.save(any()) }
    }

    @Test
    fun `closing closes`() = runTest(dispatcher) {
        // when
        sut.close()

        // then
        sut.closed.first()
    }

    private fun TestScope.collectState() {
        backgroundScope.launch { sut.uiState.collect {} }
    }

    private fun type(text: String) {
        sut.updateText(text)
        Snapshot.sendApplyNotifications()
    }

    private companion object {
        val LINK = "https://www.theverge.com/robots".toHttpUrl()
        val VERGE = Site("theverge.com", "The Verge", 0xFF5000F8L)
        val ROBOTS = BookmarkPreview(VERGE, "Robots", "About robots", "https://theverge.com/robots.jpg")
    }
}
