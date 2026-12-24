package com.mohannedabuhassira.bookmarkme.features.bookmark.testlinks

import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.impl.annotations.MockK
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TestLinksViewModelTest {
    @MockK
    private lateinit var testLinks: TestLinksImporter

    private lateinit var sut: TestLinksViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        MockKAnnotations.init(this)
        sut = TestLinksViewModel(testLinks)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `adding all test links counts each one and says how many were saved`() = runTest {
        // given
        val urls = listOf("https://a.com", "https://b.com", "https://c.com")
        coEvery { testLinks.unsaved() } returns urls
        coEvery { testLinks.save(urls, any()) } answers {
            repeat(urls.size) { secondArg<() -> Unit>().invoke() }
            2
        }

        // when
        sut.addAll()

        // then
        assertEquals("Added 2 of 3 test links", sut.messages.first())
        assertNull(sut.progress.value)
    }

    @Test
    fun `test links already being added aren't added again, and their progress shows`() = runTest {
        // given
        val urls = listOf("https://a.com", "https://b.com")
        val saving = CompletableDeferred<Int>()
        coEvery { testLinks.unsaved() } returns urls
        coEvery { testLinks.save(urls, any()) } coAnswers { saving.await() }
        sut.addAll()

        // when
        sut.addAll()

        // then
        coVerify(exactly = 1) { testLinks.unsaved() }
        assertEquals(Progress(0, 2), sut.progress.value)
        saving.complete(2)
    }

    @Test
    fun `removing the test links says how many were removed`() = runTest {
        // given
        coEvery { testLinks.removeAll() } returns 1

        // when
        sut.removeAll()

        // then
        assertEquals("Removed 1 test link", sut.messages.first())
    }
}
