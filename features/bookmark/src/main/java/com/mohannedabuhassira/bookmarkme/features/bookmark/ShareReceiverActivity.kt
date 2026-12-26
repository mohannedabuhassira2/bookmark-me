package com.mohannedabuhassira.bookmarkme.features.bookmark

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import com.mohannedabuhassira.bookmarkme.core.data.Links
import com.mohannedabuhassira.bookmarkme.core.data.di.ApplicationScope
import com.mohannedabuhassira.bookmarkme.core.data.save.BookmarkSaver
import com.mohannedabuhassira.bookmarkme.core.data.save.SaveResult
import com.mohannedabuhassira.bookmarkme.core.data.save.message
import com.mohannedabuhassira.bookmarkme.core.model.Site
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

/**
 * Saves a link shared from another app, without opening the app. It closes at once and saves in the
 * app's scope: an open activity, even an invisible one, would take every touch on the app the link
 * came from until the page is read. The toast is shown before closing, as Android drops toasts from
 * apps in the background unless their notifications are allowed; a found link is always saved.
 */
@AndroidEntryPoint
class ShareReceiverActivity : ComponentActivity() {
    @Inject
    lateinit var bookmarkSaver: BookmarkSaver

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

        val link = Links.firstIn(text)
        if (link == null) {
            Toast.makeText(applicationContext, SaveResult.NoLink.message, Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        Toast.makeText(applicationContext, "Saving a link from ${Site.domainOf(link)}", Toast.LENGTH_SHORT).show()
        applicationScope.launch { bookmarkSaver.save(text) }
        finish()
    }

    private fun Intent.sharedText(): String? {
        if (action != Intent.ACTION_SEND || type != "text/plain") {
            return null
        }

        return getStringExtra(Intent.EXTRA_TEXT)
    }
}
