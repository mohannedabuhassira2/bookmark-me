package com.mohannedabuhassira.bookmarkme.features.add.navigation

import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.mohannedabuhassira.bookmarkme.features.add.AddScreen
import com.mohannedabuhassira.bookmarkme.features.add.AddViewModel
import com.mohannedabuhassira.bookmarkme.navigation.Destinations

fun NavGraphBuilder.addScreen(onClose: () -> Unit) {
    composable<Destinations.Add> {
        val viewModel: AddViewModel = hiltViewModel()
        LaunchedEffect(viewModel) {
            viewModel.closed.collect { onClose() }
        }
        AddScreen(viewModel = viewModel)
    }
}
