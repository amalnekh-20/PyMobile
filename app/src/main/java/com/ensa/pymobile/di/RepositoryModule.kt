package com.ensa.pymobile.di

import android.content.Context
import com.ensa.pymobile.data.repository.CurriculumRepositoryImpl
import com.ensa.pymobile.data.repository.PreferencesRepositoryImpl
import com.ensa.pymobile.data.repository.ProgressRepositoryImpl
import com.ensa.pymobile.data.repository.PythonRepositoryImpl
import com.ensa.pymobile.data.repository.SystemClock
import com.ensa.pymobile.data.sync.FirebaseSyncRepository
import com.ensa.pymobile.data.sync.NoOpSyncRepository
import com.ensa.pymobile.domain.repository.*
import com.google.firebase.FirebaseApp
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Provider
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds @Singleton abstract fun bindCurriculum(impl: CurriculumRepositoryImpl): CurriculumRepository
    @Binds @Singleton abstract fun bindProgress(impl: ProgressRepositoryImpl): ProgressRepository
    @Binds @Singleton abstract fun bindPython(impl: PythonRepositoryImpl): PythonRepository
    @Binds @Singleton abstract fun bindPreferences(impl: PreferencesRepositoryImpl): PreferencesRepository
    @Binds @Singleton abstract fun bindClock(impl: SystemClock): Clock

    companion object {
        /** Firebase si google-services.json a initialisé FirebaseApp, sinon synchronisation désactivée. */
        @Provides @Singleton
        fun provideSync(
            @ApplicationContext context: Context,
            firebase: Provider<FirebaseSyncRepository>,
            noOp: Provider<NoOpSyncRepository>,
        ): SyncRepository =
            if (FirebaseApp.getApps(context).isNotEmpty()) firebase.get() else noOp.get()
    }
}
