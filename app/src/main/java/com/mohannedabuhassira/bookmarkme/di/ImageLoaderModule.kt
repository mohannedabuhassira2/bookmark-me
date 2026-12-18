package com.mohannedabuhassira.bookmarkme.di

import android.content.Context
import coil.ImageLoader
import com.mohannedabuhassira.bookmarkme.core.network.interceptor.FacebookLookasideInterceptor
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ImageLoaderModule {
    @Provides
    @Singleton
    fun provideImageLoader(
        @ApplicationContext context: Context,
        okHttpClient: OkHttpClient,
        facebookLookasideInterceptor: FacebookLookasideInterceptor,
    ): ImageLoader = ImageLoader.Builder(context)
        .okHttpClient {
            okHttpClient.newBuilder()
                .addInterceptor(facebookLookasideInterceptor)
                .build()
        }
        .crossfade(true)
        .build()
}
