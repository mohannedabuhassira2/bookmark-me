package com.mohannedabuhassira.bookmarkme.core.network.interceptor

import com.mohannedabuhassira.bookmarkme.core.network.UserAgents
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Facebook's post and page preview images live on lookaside.fbsbx.com/lookaside/crawler/…, which
 * returns an HTML page instead of the image unless the request comes from Facebook's crawler.
 * Every other request passes through untouched.
 */
@Singleton
class FacebookLookasideInterceptor @Inject constructor() : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (request.url.host != LOOKASIDE_HOST) return chain.proceed(request)

        return chain.proceed(
            request.newBuilder()
                .header("User-Agent", UserAgents.FACEBOOK_CRAWLER)
                .build()
        )
    }

    private companion object {
        const val LOOKASIDE_HOST = "lookaside.fbsbx.com"
    }
}
