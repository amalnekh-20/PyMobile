package com.ensa.pymobile.data.repository

import com.ensa.pymobile.data.local.datastore.UserPreferencesDataSource
import com.ensa.pymobile.domain.model.ThemeMode
import com.ensa.pymobile.domain.model.UserPreferences
import com.ensa.pymobile.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class PreferencesRepositoryImpl @Inject constructor(private val source: UserPreferencesDataSource) : PreferencesRepository {
    override val preferences: Flow<UserPreferences> = source.preferences
    override suspend fun setThemeMode(mode: ThemeMode) { source.setThemeMode(mode) }
    override suspend fun setEditorFontSize(sizeSp: Int) { source.setEditorFontSize(sizeSp) }
    override suspend fun setAutoIndent(enabled: Boolean) { source.setAutoIndent(enabled) }
    override suspend fun setLastOpenedChapter(chapterId: String) { source.setLastOpenedChapter(chapterId) }
    override suspend fun setLastSyncAt(epochMillis: Long) { source.setLastSyncAt(epochMillis) }
}
