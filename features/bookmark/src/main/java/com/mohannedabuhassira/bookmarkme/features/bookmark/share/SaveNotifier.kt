package com.mohannedabuhassira.bookmarkme.features.bookmark.share

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.mohannedabuhassira.bookmarkme.core.data.save.SaveResult
import com.mohannedabuhassira.bookmarkme.core.designsystem.AppIcons
import com.mohannedabuhassira.bookmarkme.features.bookmark.R
import com.mohannedabuhassira.bookmarkme.features.bookmark.share.BookmarkHighlight.Companion.highlighting
import dagger.hilt.android.qualifiers.ApplicationContext
import timber.log.Timber
import javax.inject.Inject

/**
 * Tells the user a shared link was saved, with a notification that opens the app. Each save
 * replaces the last one, so shares don't pile up. Posts nothing when notifications aren't allowed.
 */
internal class SaveNotifier @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val notifications = NotificationManagerCompat.from(context)

    fun notify(result: SaveResult) {
        val permitted = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        if (!permitted || !notifications.areNotificationsEnabled()) {
            Timber.d("Notifications aren't allowed, so the save isn't announced")
            return
        }

        notifications.createNotificationChannel(
            NotificationChannelCompat.Builder(CHANNEL_ID, NotificationManagerCompat.IMPORTANCE_DEFAULT)
                .setName(context.getString(R.string.saved_links_channel))
                .build()
        )
        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
        when (result) {
            is SaveResult.Saved -> builder
                .setContentTitle(context.getString(R.string.saved))
                .setContentText(result.bookmark.title)
                .setSubText(result.siteName)
            SaveResult.NoLink -> builder
                .setContentTitle(context.getString(R.string.nothing_saved))
                .setContentText(context.getString(R.string.no_link_found))
        }
        val notification = builder
            .setSmallIcon(AppIcons.Bookmark)
            .setContentIntent(openApp(result))
            .setAutoCancel(true)
            .build()

        notifications.notify(NOTIFICATION_ID, notification)
    }

    /** Opens the app on its bookmarks, pointing out the saved one. An open app gets it as a new intent. */
    private fun openApp(result: SaveResult): PendingIntent? {
        val intent = context.packageManager.getLaunchIntentForPackage(context.packageName) ?: return null
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        if (result is SaveResult.Saved) {
            intent.highlighting(result.bookmark.id)
        }

        return PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
    }

    private companion object {
        const val CHANNEL_ID = "saved_links"
        const val NOTIFICATION_ID = 1
    }
}
