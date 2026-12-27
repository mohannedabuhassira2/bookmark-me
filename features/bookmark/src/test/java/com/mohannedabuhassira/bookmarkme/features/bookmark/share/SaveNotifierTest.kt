package com.mohannedabuhassira.bookmarkme.features.bookmark.share

import android.Manifest
import android.app.Application
import android.app.NotificationManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.core.app.NotificationCompat
import androidx.test.core.app.ApplicationProvider
import com.mohannedabuhassira.bookmarkme.core.data.save.BookmarkHighlight
import com.mohannedabuhassira.bookmarkme.core.data.save.SaveResult
import com.mohannedabuhassira.bookmarkme.core.storage.entity.BookmarkEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class SaveNotifierTest {

    private val application: Application = ApplicationProvider.getApplicationContext()
    private val notificationManager = application.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    private lateinit var sut: SaveNotifier

    @Before
    fun setUp() {
        shadowOf(application.packageManager).apply {
            addActivityIfNotPresent(LAUNCHER)
            addIntentFilterForActivity(LAUNCHER, IntentFilter(Intent.ACTION_MAIN).apply { addCategory(Intent.CATEGORY_LAUNCHER) })
        }
        sut = SaveNotifier(application)
    }

    @Test
    fun `a saved link is announced with its title and site, and opens the app`() {
        // given
        shadowOf(application).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)

        // when
        sut.notify(SaveResult.Saved(BookmarkEntity(id = 1, url = URL, title = "Tech", domain = "theverge.com"), "The Verge"))

        // then
        val notification = shadowOf(notificationManager).allNotifications.single()
        assertEquals("Saved", notification.extras.getString(NotificationCompat.EXTRA_TITLE))
        assertEquals("Tech", notification.extras.getString(NotificationCompat.EXTRA_TEXT))
        assertEquals("The Verge", notification.extras.getString(NotificationCompat.EXTRA_SUB_TEXT))
        assertEquals(LAUNCHER, shadowOf(notification.contentIntent).savedIntent.component)
    }

    @Test
    fun `opening a saved link's notification highlights its bookmark`() = runTest {
        // given
        shadowOf(application).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        sut.notify(SaveResult.Saved(BookmarkEntity(id = 42, url = URL, title = "Tech", domain = "theverge.com"), "The Verge"))
        val opened = shadowOf(shadowOf(notificationManager).allNotifications.single().contentIntent).savedIntent
        val highlight = BookmarkHighlight()

        // when
        highlight.handle(opened)

        // then
        assertEquals(42L, highlight.requests.first())
    }

    @Test
    fun `text without a link is announced as nothing saved`() {
        // given
        shadowOf(application).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)

        // when
        sut.notify(SaveResult.NoLink)

        // then
        val notification = shadowOf(notificationManager).allNotifications.single()
        assertEquals("Nothing saved", notification.extras.getString(NotificationCompat.EXTRA_TITLE))
    }

    @Test
    fun `a later save replaces the earlier notification`() {
        // given
        shadowOf(application).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)

        // when
        sut.notify(SaveResult.NoLink)
        sut.notify(SaveResult.Saved(BookmarkEntity(id = 1, url = URL, title = "Tech", domain = "theverge.com"), "The Verge"))

        // then
        assertEquals(1, shadowOf(notificationManager).allNotifications.size)
    }

    @Test
    fun `nothing is posted without the notification permission`() {
        // given
        shadowOf(application).denyPermissions(Manifest.permission.POST_NOTIFICATIONS)

        // when
        sut.notify(SaveResult.NoLink)

        // then
        assertTrue(shadowOf(notificationManager).allNotifications.isEmpty())
    }

    private companion object {
        const val URL = "https://www.theverge.com/tech"
        val LAUNCHER = ComponentName("com.mohannedabuhassira.bookmarkme.features.bookmark.test", "com.example.Launcher")
    }
}
