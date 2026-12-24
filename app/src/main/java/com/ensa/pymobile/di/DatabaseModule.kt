package com.ensa.pymobile.di

import android.content.Context
import androidx.room.Room
import com.ensa.pymobile.data.local.db.PyMobileDatabase
import com.ensa.pymobile.data.local.db.dao.CurriculumDao
import com.ensa.pymobile.data.local.db.dao.ProgressDao
import com.ensa.pymobile.data.local.db.dao.SeedDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides @Singleton
    fun provideDatabase(@ApplicationContext context: Context): PyMobileDatabase =
        Room.databaseBuilder(context, PyMobileDatabase::class.java, PyMobileDatabase.NAME).build()

    @Provides fun provideCurriculumDao(db: PyMobileDatabase): CurriculumDao = db.curriculumDao()
    @Provides fun provideProgressDao(db: PyMobileDatabase): ProgressDao = db.progressDao()
    @Provides fun provideSeedDao(db: PyMobileDatabase): SeedDao = db.seedDao()
}
