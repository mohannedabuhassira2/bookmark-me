package com.mohannedabuhassira.bookmarkme.core.network.di

import com.mohannedabuhassira.bookmarkme.core.network.UrlMetadataFetcher
import com.mohannedabuhassira.bookmarkme.core.network.UrlMetadataFetcherImpl
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class NetworkModule {
    @Binds
    @Singleton
    abstract fun bindUrlMetadataFetcher(impl: UrlMetadataFetcherImpl): UrlMetadataFetcher

    companion object {
        @Provides
        @Singleton
        fun provideOkHttpClient(): OkHttpClient {
            return OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(10, TimeUnit.SECONDS)
                .followRedirects(true)
                .followSslRedirects(true)
                .build()
        }
    }
}
