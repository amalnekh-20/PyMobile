package com.ensa.pymobile.data.sync

import com.ensa.pymobile.domain.model.SyncOutcome
import com.ensa.pymobile.domain.repository.SyncRepository
import javax.inject.Inject

/** Implémentation par défaut tant que Firebase n'est pas configuré : la progression reste locale. */
class NoOpSyncRepository @Inject constructor() : SyncRepository {
    override val isConfigured: Boolean = false
    override suspend fun pushPending(): SyncOutcome = SyncOutcome.NotConfigured
}
