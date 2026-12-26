package com.mohannedabuhassira.bookmarkme.features.bookmark.share

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import com.mohannedabuhassira.bookmarkme.core.data.di.ApplicationScope
import com.mohannedabuhassira.bookmarkme.core.data.save.BookmarkSaver
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

/**
 * Saves a link shared from another app, without opening the app. It closes at once and saves in the
 * app's scope: an open activity, even an invisible one, would take every touch on the app the link
 * came from until the page is read. A notification says when it's saved.
 */
@AndroidEntryPoint
class ShareReceiverActivity : ComponentActivity() {
    @Inject
    lateinit var bookmarkSaver: BookmarkSaver

    @Inject
    internal lateinit var saveNotifier: SaveNotifier

    @Inject
    @ApplicationScope
    lateinit var applicationScope: CoroutineScope

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val text = intent.sharedText()
        if (text == null) {
            Timber.d("Ignored a share without text")
            finish()
            return
        }

        applicationScope.launch {
            saveNotifier.notify(bookmarkSaver.save(text))
        }
        finish()
    }

    private fun Intent.sharedText(): String? {
        if (action != Intent.ACTION_SEND || type != "text/plain") {
            return null
        }

        return getStringExtra(Intent.EXTRA_TEXT)
    }
}
