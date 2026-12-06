package com.mohannedabuhassira.bookmarkme.features.bookmarks.navigation

import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.mohannedabuhassira.bookmarkme.features.bookmarks.BookmarksScreen
import com.mohannedabuhassira.bookmarkme.features.bookmarks.BookmarksViewModel
import com.mohannedabuhassira.bookmarkme.navigation.Destinations

fun NavGraphBuilder.bookmarksScreen() {
    composable<Destinations.Bookmarks> {
        val viewModel: BookmarksViewModel = hiltViewModel()
        BookmarksScreen(viewModel = viewModel)
    }
}
