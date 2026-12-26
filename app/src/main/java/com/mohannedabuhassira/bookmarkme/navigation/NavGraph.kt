package com.mohannedabuhassira.bookmarkme.navigation

import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import com.mohannedabuhassira.bookmarkme.features.add.navigation.addScreen
import com.mohannedabuhassira.bookmarkme.features.bookmark.navigation.bookmarksScreen

@Composable
internal fun BookmarkMeNavGraph(
    navController: NavHostController
) {
    NavHost(
        navController = navController,
        startDestination = Destinations.Bookmarks,
        modifier = Modifier.background(MaterialTheme.colorScheme.background),
        enterTransition = { NavTransitions.defaultEnter },
        exitTransition = { NavTransitions.defaultExit },
        popEnterTransition = { NavTransitions.defaultPopEnter },
        popExitTransition = { NavTransitions.defaultPopExit },
        predictivePopEnterTransition = { NavTransitions.defaultPopEnter },
        predictivePopExitTransition = { NavTransitions.defaultPopExit }
    ) {
        bookmarksScreen(onAdd = { navController.navigate(Destinations.Add(it)) })
        addScreen(onClose = { navController.popBackStack<Destinations.Add>(inclusive = true) })
    }
}
