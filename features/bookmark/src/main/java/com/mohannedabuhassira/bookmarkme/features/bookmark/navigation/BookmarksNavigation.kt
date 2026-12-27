package com.mohannedabuhassira.bookmarkme.features.bookmark.navigation

import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.mohannedabuhassira.bookmarkme.features.bookmark.BookmarksScreen
import com.mohannedabuhassira.bookmarkme.features.bookmark.BookmarksViewModel
import com.mohannedabuhassira.bookmarkme.navigation.Destinations

fun NavGraphBuilder.bookmarksScreen(onAdd: () -> Unit) {
    composable<Destinations.Bookmarks> {
        val viewModel: BookmarksViewModel = hiltViewModel()
        LaunchedEffect(viewModel) {
            viewModel.addRequests.collect { onAdd() }
        }
        BookmarksScreen(viewModel = viewModel)
    }
}
