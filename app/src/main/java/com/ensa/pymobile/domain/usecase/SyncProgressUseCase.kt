package com.ensa.pymobile.domain.usecase

import com.ensa.pymobile.domain.model.SyncOutcome
import com.ensa.pymobile.domain.repository.Clock
import com.ensa.pymobile.domain.repository.PreferencesRepository
import com.ensa.pymobile.domain.repository.SyncRepository
import javax.inject.Inject

/** Pousse la progression en attente vers le cloud et mémorise l'heure de synchronisation. */
class SyncProgressUseCase @Inject constructor(
    private val sync: SyncRepository,
    private val preferences: PreferencesRepository,
    private val clock: Clock,
) {
    suspend operator fun invoke(): SyncOutcome {
        val outcome = sync.pushPending()
        if (outcome is SyncOutcome.Success) preferences.setLastSyncAt(clock.nowMillis())
        return outcome
    }
}
