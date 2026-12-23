package com.mohannedabuhassira.bookmarkme.features.share.di

import androidx.work.WorkerFactory
import com.mohannedabuhassira.bookmarkme.features.share.retry.PreviewRetryWorkerFactory
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal abstract class ShareModule {
    @Binds
    abstract fun bindWorkerFactory(impl: PreviewRetryWorkerFactory): WorkerFactory
}
