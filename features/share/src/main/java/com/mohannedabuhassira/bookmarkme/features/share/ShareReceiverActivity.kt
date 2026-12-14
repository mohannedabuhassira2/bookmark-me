package com.mohannedabuhassira.bookmarkme.features.share

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class ShareReceiverActivity : ComponentActivity() {
    @Inject
    lateinit var shareIntentHandler: ShareIntentHandler

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        shareIntentHandler.handleSharedIntent(
            intent = intent,
            scope = lifecycleScope
        ) { result ->
            when (result) {
                is ShareResult.Success -> {
                    Toast.makeText(this, "Saved: ${result.bookmark.domain}", Toast.LENGTH_SHORT).show()
                }
                is ShareResult.UnsupportedDomain -> {
                    Toast.makeText(this, "Sharing from ${result.domain} is not supported yet", Toast.LENGTH_SHORT).show()
                }
                is ShareResult.NoUrlFound -> {
                    Toast.makeText(this, "No valid link found in shared text", Toast.LENGTH_SHORT).show()
                }
                is ShareResult.InvalidIntent -> { /* Nothing to save */ }
            }
            finish()
        }
    }
}
