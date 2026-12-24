package com.mohannedabuhassira.bookmarkme.navigation

import androidx.compose.runtime.Composable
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
        enterTransition = { NavTransitions.defaultEnter },
        exitTransition = { NavTransitions.defaultExit },
        popEnterTransition = { NavTransitions.defaultPopEnter },
        popExitTransition = { NavTransitions.defaultPopExit }
    ) {
        bookmarksScreen(onAdd = { navController.navigate(Destinations.Add(it)) })
        addScreen(onClose = { navController.popBackStack<Destinations.Add>(inclusive = true) })
    }
}
