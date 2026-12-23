package com.ensa.pymobile.presentation.navigation

import kotlinx.serialization.Serializable

/** Routes type-safe (Navigation Compose) — graphe de docs/uml/04-navigation-state.md. */
sealed interface Route {
    @Serializable data object Dashboard : Route
    @Serializable data object Modules : Route
    @Serializable data class Sandbox(val code: String? = null) : Route
    @Serializable data object Profile : Route

    @Serializable data class Chapters(val moduleId: String) : Route
    @Serializable data class Lesson(val moduleId: String, val chapterId: String) : Route
    @Serializable data class Exercise(val chapterId: String) : Route
    @Serializable data class Quiz(val chapterId: String) : Route
    @Serializable data class Reward(
        val chapterId: String,
        val correct: Int,
        val total: Int,
        val xpGained: Int,
        val badgeIds: String,
        val unlockedChapterId: String?,
    ) : Route
}
