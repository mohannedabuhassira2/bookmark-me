package com.mohannedabuhassira.bookmarkme

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.mohannedabuhassira.bookmarkme.core.designsystem.theme.BookmarkMeTheme
import com.mohannedabuhassira.bookmarkme.core.storage.BookmarkDatabase
import com.mohannedabuhassira.bookmarkme.core.storage.BookmarkRepository
import com.mohannedabuhassira.bookmarkme.features.bookmarks.BookmarksScreen
import com.mohannedabuhassira.bookmarkme.features.bookmarks.BookmarksViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = BookmarkDatabase.getDatabase(applicationContext)
        val repository = BookmarkRepository(db.bookmarkDao())
        val viewModel = BookmarksViewModel(repository)

        setContent {
            BookmarkMeTheme {
                val navController = rememberNavController()
                NavHost(
                    navController = navController,
                    startDestination = "bookmarks"
                ) {
                    composable("bookmarks") {
                        BookmarksScreen(viewModel = viewModel)
                    }
                }
            }
        }
    }
}
