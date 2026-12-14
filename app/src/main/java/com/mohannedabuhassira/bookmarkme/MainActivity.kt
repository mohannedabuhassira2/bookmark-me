package com.mohannedabuhassira.bookmarkme

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.rememberNavController
import com.mohannedabuhassira.bookmarkme.core.designsystem.theme.BookmarkMeTheme
import com.mohannedabuhassira.bookmarkme.features.share.ShareIntentHandler
import com.mohannedabuhassira.bookmarkme.features.share.ShareResult
import com.mohannedabuhassira.bookmarkme.navigation.BookmarkMeNavGraph
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject
    lateinit var shareIntentHandler: ShareIntentHandler

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        processShareIntent(intent)

        setContent {
            BookmarkMeTheme {
                val navController = rememberNavController()
                BookmarkMeNavGraph(navController = navController)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        processShareIntent(intent)
    }

    private fun processShareIntent(intent: Intent?) {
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
                is ShareResult.InvalidIntent -> { /* Normal app launch */ }
            }
        }
    }
}
