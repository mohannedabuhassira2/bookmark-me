package com.mohannedabuhassira.bookmarkme.features.bookmark.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.mohannedabuhassira.bookmarkme.features.bookmark.BookmarksScreen
import com.mohannedabuhassira.bookmarkme.features.bookmark.BookmarksViewModel
import com.mohannedabuhassira.bookmarkme.features.bookmark.testlinks.TestLinksButton
import com.mohannedabuhassira.bookmarkme.navigation.Destinations

fun NavGraphBuilder.bookmarksScreen(onAdd: (url: String?) -> Unit) {
    composable<Destinations.Bookmarks> {
        val viewModel: BookmarksViewModel = hiltViewModel()
        LaunchedEffect(viewModel) {
            viewModel.addRequests.collect { onAdd(null) }
        }
        Box {
            BookmarksScreen(viewModel = viewModel)
            TestLinksButton(
                viewModel = hiltViewModel(),
                onPick = onAdd,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(16.dp)
            )
        }
    }
}
