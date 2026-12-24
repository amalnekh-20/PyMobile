package com.ensa.pymobile.data.local.db

import androidx.room.TypeConverter
import com.ensa.pymobile.data.local.db.entities.SyncStatus

/** Convertit [SyncStatus] ↔ TEXT. */
class Converters {
    @TypeConverter fun fromSyncStatus(value: SyncStatus): String = value.name
    @TypeConverter fun toSyncStatus(value: String): SyncStatus = SyncStatus.valueOf(value)
}
