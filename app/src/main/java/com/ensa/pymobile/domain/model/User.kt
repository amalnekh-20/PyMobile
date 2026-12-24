package com.ensa.pymobile.domain.model

/** Profil local de l'apprenant. */
data class UserProfile(
    val id: String,
    val displayName: String,
    val totalXp: Int,
    val currentStreak: Int,
    val longestStreak: Int,
    val lastActiveEpochDay: Long,
)

/** Badge de compétence ; [earnedAt] est null tant qu'il n'est pas obtenu. */
data class Badge(
    val id: String,
    val title: String,
    val description: String,
    val iconName: String,
    val criteriaCode: String,
    val earnedAt: Long?,
) {
    val isEarned: Boolean get() = earnedAt != null
}

/** Statistiques agrégées affichées sur le Dashboard et le Profil. */
data class LearningStats(
    val completedChapters: Int,
    val totalChapters: Int,
    val passedExercises: Int,
    val totalExecutions: Int,
) {
    val globalProgress: Float get() = if (totalChapters == 0) 0f else completedChapters.toFloat() / totalChapters
}

/** Préférence de thème. */
enum class ThemeMode { LIGHT, DARK, SYSTEM }

/** Préférences UI stockées dans DataStore. */
data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val editorFontSizeSp: Int = 14,
    val autoIndentEnabled: Boolean = true,
    val dailyReminderEnabled: Boolean = true,
    val lastOpenedChapterId: String = "ch_var_01",
    val lastSyncAt: Long? = null,
) {
    companion object {
        const val MIN_FONT_SIZE = 12
        const val MAX_FONT_SIZE = 20
    }
}

/** Résultat d'une synchronisation cloud. */
sealed interface SyncOutcome {
    data class Success(val pushedItems: Int) : SyncOutcome
    data object NotConfigured : SyncOutcome
    data class Failure(val reason: String) : SyncOutcome
}
