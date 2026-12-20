package com.mohannedabuhassira.bookmarkme.core.network.di

import android.content.Context
import coil.ImageLoader
import com.mohannedabuhassira.linkpreview.LinkPreviewImageInterceptor
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import javax.inject.Singleton

/** Coil's image loader, on the app's OkHttp client, able to load the Facebook images that only answer its crawler. */
@Module
@InstallIn(SingletonComponent::class)
object ImageLoaderModule {
    @Provides
    @Singleton
    fun provideImageLoader(
        @ApplicationContext context: Context,
        okHttpClient: OkHttpClient
    ): ImageLoader = ImageLoader.Builder(context)
        .okHttpClient {
            okHttpClient.newBuilder()
                .addInterceptor(LinkPreviewImageInterceptor())
                .build()
        }
        .crossfade(true)
        .build()
}
