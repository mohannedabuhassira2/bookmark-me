package com.mohannedabuhassira.bookmarkme.features.bookmark

import android.content.Intent
import android.os.Looper
import com.mohannedabuhassira.bookmarkme.core.data.save.BookmarkSaver
import com.mohannedabuhassira.bookmarkme.core.data.save.SaveResult
import com.mohannedabuhassira.bookmarkme.core.storage.entity.BookmarkEntity
import dagger.hilt.android.testing.BindValue
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.HiltTestApplication
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowToast

@HiltAndroidTest
@RunWith(RobolectricTestRunner::class)
@Config(application = HiltTestApplication::class)
class ShareReceiverActivityTest {

    @get:Rule
    val hiltRule = HiltAndroidRule(this)

    @BindValue
    @JvmField
    val bookmarkSaver: BookmarkSaver = mockk()

    @Before
    fun setUp() {
        hiltRule.inject()
    }

    @Test
    fun `shared text is saved, said so and the activity closes`() {
        // given
        coEvery { bookmarkSaver.save("https://theverge.com") } returns SaveResult.Saved(BookmarkEntity(id = 1, url = "https://theverge.com", title = "The Verge", domain = "theverge.com"), "The Verge")

        // when
        val activity = Robolectric.buildActivity(ShareReceiverActivity::class.java, share("https://theverge.com")).create().get()
        shadowOf(Looper.getMainLooper()).idle()

        // then
        assertEquals("Saved a link from The Verge", ShadowToast.getTextOfLatestToast())
        assertTrue(activity.isFinishing)
    }

    @Test
    fun `anything but shared text closes without saving`() {
        // given
        val intent = Intent(Intent.ACTION_VIEW).setType("text/plain").putExtra(Intent.EXTRA_TEXT, "https://theverge.com")

        // when
        val activity = Robolectric.buildActivity(ShareReceiverActivity::class.java, intent).create().get()

        // then
        assertTrue(activity.isFinishing)
        coVerify(exactly = 0) { bookmarkSaver.save(any()) }
    }

    private fun share(text: String) =
        Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
}
