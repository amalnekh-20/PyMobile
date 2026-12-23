package com.ensa.pymobile

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.chaquo.python.Python
import com.chaquo.python.android.AndroidPlatform
import com.ensa.pymobile.data.local.db.SeedLoader
import com.ensa.pymobile.data.python.ChaquopyPythonEngine
import com.ensa.pymobile.data.sync.SyncWorker
import com.ensa.pymobile.domain.repository.SyncRepository
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Point d'entrée : Hilt, démarrage de Chaquopy, chargement du seed et planification de la sync. */
@HiltAndroidApp
class PyMobileApp : Application(), Configuration.Provider {

    @Inject lateinit var seedLoader: SeedLoader
    @Inject lateinit var pythonEngine: ChaquopyPythonEngine
    @Inject lateinit var syncRepository: SyncRepository
    @Inject lateinit var workerFactory: HiltWorkerFactory

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().setWorkerFactory(workerFactory).build()

    override fun onCreate() {
        super.onCreate()
        if (!Python.isStarted()) Python.start(AndroidPlatform(this))
        pythonEngine.warmUp()
        appScope.launch { seedLoader.ensureSeeded() }
        if (syncRepository.isConfigured) SyncWorker.schedule(this)
    }
}
