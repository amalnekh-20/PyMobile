package com.ensa.pymobile.domain.usecase

import com.ensa.pymobile.domain.model.ThemeMode
import com.ensa.pymobile.domain.model.UserPreferences
import com.ensa.pymobile.domain.repository.PreferencesRepository
import javax.inject.Inject

/** Modifie les préférences (thème, police de l'éditeur, indentation automatique). */
class UpdatePreferencesUseCase @Inject constructor(private val preferences: PreferencesRepository) {
    suspend fun setThemeMode(mode: ThemeMode) = preferences.setThemeMode(mode)

    suspend fun setEditorFontSize(sizeSp: Int) = preferences.setEditorFontSize(
        sizeSp.coerceIn(UserPreferences.MIN_FONT_SIZE, UserPreferences.MAX_FONT_SIZE),
    )

    suspend fun setAutoIndent(enabled: Boolean) = preferences.setAutoIndent(enabled)
}
