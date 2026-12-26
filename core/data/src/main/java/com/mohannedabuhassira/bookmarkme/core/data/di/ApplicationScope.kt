package com.mohannedabuhassira.bookmarkme.core.data.di

import javax.inject.Qualifier

/** A coroutine scope that lives as long as the app, for work that must outlive the screen that started it. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ApplicationScope
