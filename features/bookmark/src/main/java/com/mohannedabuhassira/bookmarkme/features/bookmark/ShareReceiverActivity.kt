package com.mohannedabuhassira.bookmarkme.features.bookmark

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import com.mohannedabuhassira.bookmarkme.core.data.save.BookmarkSaver
import com.mohannedabuhassira.bookmarkme.core.data.save.message
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

/** Saves a link shared from another app, without opening the app. */
@AndroidEntryPoint
class ShareReceiverActivity : ComponentActivity() {
    @Inject
    lateinit var bookmarkSaver: BookmarkSaver

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val text = intent.sharedText()
        if (text == null) {
            Timber.d("Ignored a share without text")
            finish()
            return
        }

        lifecycleScope.launch {
            val result = bookmarkSaver.save(text)
            Toast.makeText(this@ShareReceiverActivity, result.message, Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun Intent.sharedText(): String? {
        if (action != Intent.ACTION_SEND || type != "text/plain") {
            return null
        }

        return getStringExtra(Intent.EXTRA_TEXT)
    }
}
