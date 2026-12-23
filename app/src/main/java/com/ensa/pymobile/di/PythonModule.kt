package com.ensa.pymobile.di

import com.ensa.pymobile.data.python.ChaquopyPythonEngine
import com.ensa.pymobile.data.python.PythonExecutionEngine
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class PythonModule {
    @Binds @Singleton
    abstract fun bindEngine(impl: ChaquopyPythonEngine): PythonExecutionEngine
}
