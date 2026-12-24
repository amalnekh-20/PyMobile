package com.ensa.pymobile.data.sync

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.ensa.pymobile.domain.model.SyncOutcome
import com.ensa.pymobile.domain.usecase.SyncProgressUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.util.concurrent.TimeUnit

/** Pousse périodiquement les lignes PENDING_SYNC vers le cloud dès que le réseau est disponible. */
@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val syncProgress: SyncProgressUseCase,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = when (syncProgress()) {
        is SyncOutcome.Success, SyncOutcome.NotConfigured -> Result.success()
        is SyncOutcome.Failure -> Result.retry()
    }

    companion object {
        private const val NAME = "pymobile-sync"

        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<SyncWorker>(6, TimeUnit.HOURS)
                .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(NAME, ExistingPeriodicWorkPolicy.KEEP, request)
        }
    }
}
