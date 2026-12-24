package com.mohannedabuhassira.bookmarkme.navigation

import kotlinx.serialization.Serializable

sealed interface Destinations {
    @Serializable
    data object Bookmarks : Destinations

    @Serializable
    data class Add(val url: String? = null) : Destinations
}
