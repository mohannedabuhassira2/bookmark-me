package com.mohannedabuhassira.bookmarkme.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally

// TODO: Use this when di is added
object NavTransitions {
    val defaultEnter: EnterTransition = fadeIn() + slideInHorizontally { it / 4 }
    val defaultExit: ExitTransition = fadeOut() + slideOutHorizontally { -it / 4 }
    val defaultPopEnter: EnterTransition = fadeIn() + slideInHorizontally { -it / 4 }
    val defaultPopExit: ExitTransition = fadeOut() + slideOutHorizontally { it / 4 }
}
