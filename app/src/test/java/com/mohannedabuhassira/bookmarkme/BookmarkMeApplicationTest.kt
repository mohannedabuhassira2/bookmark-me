package com.mohannedabuhassira.bookmarkme

import android.app.Application
import coil.ImageLoader
import dagger.Lazy
import io.mockk.MockKAnnotations
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.verify
import org.junit.Assert.assertSame
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class BookmarkMeApplicationTest {
    @MockK
    private lateinit var imageLoaderProvider: Lazy<ImageLoader>

    @MockK
    private lateinit var imageLoader: ImageLoader

    private lateinit var sut: BookmarkMeApplication

    @Before
    fun setUp() {
        MockKAnnotations.init(this)
        sut = BookmarkMeApplication()
        sut.imageLoader = imageLoaderProvider
    }

    @Test
    fun `coil gets the injected image loader, created when it first asks`() {
        // given
        every { imageLoaderProvider.get() } returns imageLoader

        // when
        val result = sut.newImageLoader()

        // then
        assertSame(imageLoader, result)
        verify(exactly = 1) { imageLoaderProvider.get() }
    }
}
