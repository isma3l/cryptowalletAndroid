package com.verityapps.cryptowalletapp.core.common.di

import javax.inject.Qualifier

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class IoDispatcher

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class DefaultDispatcher

/** Scope that lives as long as the app, for work shared across screens. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ApplicationScope
