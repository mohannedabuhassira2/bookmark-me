package com.mohannedabuhassira.bookmarkme.navigation

import kotlinx.serialization.Serializable

// TODO: Use this when di is added
sealed interface Destinations {
    @Serializable
    data object Bookmarks : Destinations
}
