package com.mohannedabuhassira.bookmarkme.core.data.di

import androidx.work.WorkerFactory
import com.mohannedabuhassira.bookmarkme.core.data.retry.PreviewRetryWorkerFactory
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal abstract class DataModule {
    @Binds
    abstract fun bindWorkerFactory(impl: PreviewRetryWorkerFactory): WorkerFactory
}
