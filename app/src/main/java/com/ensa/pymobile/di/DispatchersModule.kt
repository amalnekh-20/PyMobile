package com.ensa.pymobile.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import javax.inject.Named

@Module
@InstallIn(SingletonComponent::class)
object DispatchersModule {
    /** Exécution Python hors MainThread (cf. architecture-technique.md §3.2). */
    @Provides @Named("python")
    fun providePythonDispatcher(): CoroutineDispatcher = Dispatchers.Default
}
