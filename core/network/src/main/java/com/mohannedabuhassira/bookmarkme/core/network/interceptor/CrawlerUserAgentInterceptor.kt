package com.mohannedabuhassira.bookmarkme.core.network.interceptor

import com.mohannedabuhassira.bookmarkme.core.network.UrlMetadataFetcher
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CrawlerUserAgentInterceptor @Inject constructor() : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request().newBuilder()
            .header("User-Agent", UrlMetadataFetcher.CRAWLER_USER_AGENT)
            .build()
        return chain.proceed(request)
    }
}
