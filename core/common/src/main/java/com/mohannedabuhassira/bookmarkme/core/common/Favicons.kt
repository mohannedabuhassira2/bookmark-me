package com.mohannedabuhassira.bookmarkme.core.common

object Favicons {
    /**
     * Google's favicon service, the last provider metascraper-logo-favicon tries. It always
     * answers with a PNG, so it renders without checking the site's own icon links first.
     */
    fun url(domain: String): String = "https://www.google.com/s2/favicons?domain=$domain&sz=128"
}
