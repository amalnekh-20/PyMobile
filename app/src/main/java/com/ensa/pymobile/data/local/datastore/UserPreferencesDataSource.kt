package com.ensa.pymobile.data.local.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.ensa.pymobile.domain.model.ThemeMode
import com.ensa.pymobile.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/** Preferences DataStore (`user_preferences`) — clés de room-entities-spec.md §4. */
@Singleton
class UserPreferencesDataSource @Inject constructor(private val store: DataStore<Preferences>) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val FONT_SIZE = intPreferencesKey("editor_font_size_sp")
        val AUTO_INDENT = booleanPreferencesKey("auto_indent_enabled")
        val DAILY_REMINDER = booleanPreferencesKey("daily_reminder_enabled")
        val LAST_CHAPTER = stringPreferencesKey("last_opened_chapter_id")
        val LAST_SYNC = longPreferencesKey("last_sync_at")
        val TOTAL_EXECUTIONS = intPreferencesKey("total_executions")
        val SEED_VERSION = intPreferencesKey("seed_version")
    }

    val preferences: Flow<UserPreferences> = store.data.map { p ->
        UserPreferences(
            themeMode = p[Keys.THEME_MODE]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: ThemeMode.SYSTEM,
            editorFontSizeSp = p[Keys.FONT_SIZE] ?: 14,
            autoIndentEnabled = p[Keys.AUTO_INDENT] ?: true,
            dailyReminderEnabled = p[Keys.DAILY_REMINDER] ?: true,
            lastOpenedChapterId = p[Keys.LAST_CHAPTER] ?: "ch_var_01",
            lastSyncAt = p[Keys.LAST_SYNC],
        )
    }

    val totalExecutions: Flow<Int> = store.data.map { it[Keys.TOTAL_EXECUTIONS] ?: 0 }

    suspend fun setThemeMode(mode: ThemeMode) = store.edit { it[Keys.THEME_MODE] = mode.name }
    suspend fun setEditorFontSize(size: Int) = store.edit { it[Keys.FONT_SIZE] = size }
    suspend fun setAutoIndent(enabled: Boolean) = store.edit { it[Keys.AUTO_INDENT] = enabled }
    suspend fun setLastOpenedChapter(id: String) = store.edit { it[Keys.LAST_CHAPTER] = id }
    suspend fun setLastSyncAt(at: Long) = store.edit { it[Keys.LAST_SYNC] = at }
    suspend fun incrementExecutions() = store.edit { it[Keys.TOTAL_EXECUTIONS] = (it[Keys.TOTAL_EXECUTIONS] ?: 0) + 1 }
    suspend fun seedVersion(): Int = store.data.first()[Keys.SEED_VERSION] ?: 0
    suspend fun setSeedVersion(version: Int) = store.edit { it[Keys.SEED_VERSION] = version }
}
