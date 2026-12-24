package com.ensa.pymobile.data.sync

import com.ensa.pymobile.data.local.db.PyMobileDatabase.Companion.LOCAL_USER_ID
import com.ensa.pymobile.data.local.db.dao.ProgressDao
import com.ensa.pymobile.domain.model.SyncOutcome
import com.ensa.pymobile.domain.repository.SyncRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

/**
 * Synchronisation Firebase : authentification anonyme puis écriture Firestore sous `users/{uid}/…`.
 * Active uniquement si `app/google-services.json` est présent (voir README).
 */
class FirebaseSyncRepository @Inject constructor(private val dao: ProgressDao) : SyncRepository {

    override val isConfigured: Boolean = true

    override suspend fun pushPending(): SyncOutcome = runCatching {
        val auth = FirebaseAuth.getInstance()
        val uid = auth.currentUser?.uid ?: auth.signInAnonymously().await().user?.uid
            ?: return SyncOutcome.Failure("Authentification impossible")
        val user = FirebaseFirestore.getInstance().collection("users").document(uid)

        val profiles = dao.getPendingProfiles()
        val progress = dao.getPendingProgressForSync()
        val attempts = dao.getPendingAttempts()
        val badges = dao.getPendingUserBadges()

        profiles.firstOrNull()?.let {
            user.set(
                mapOf(
                    "displayName" to it.displayName, "totalXp" to it.totalXp, "currentStreak" to it.currentStreak,
                    "longestStreak" to it.longestStreak, "lastActiveEpochDay" to it.lastActiveEpochDay, "updatedAt" to it.updatedAt,
                ),
                SetOptions.merge(),
            ).await()
        }
        progress.forEach {
            user.collection("chapter_progress").document(it.chapterId).set(
                mapOf(
                    "isUnlocked" to it.isUnlocked, "lessonRead" to it.lessonRead, "exercisePassed" to it.exercisePassed,
                    "bestQuizScore" to it.bestQuizScore, "completedAt" to it.completedAt, "updatedAt" to it.updatedAt,
                ),
            ).await()
        }
        attempts.forEach {
            user.collection("exercise_attempts").document(it.id).set(
                mapOf(
                    "exerciseId" to it.exerciseId, "passed" to it.passed, "passedTests" to it.passedTests,
                    "totalTests" to it.totalTests, "executionTimeMs" to it.executionTimeMs, "createdAt" to it.createdAt,
                ),
            ).await()
        }
        badges.forEach {
            user.collection("badges").document(it.badgeId).set(mapOf("earnedAt" to it.earnedAt)).await()
        }

        if (profiles.isNotEmpty()) dao.markProfilesSynced(profiles.map { it.id })
        if (progress.isNotEmpty()) dao.markProgressSynced(LOCAL_USER_ID, progress.map { it.chapterId })
        if (attempts.isNotEmpty()) dao.markAttemptsSynced(attempts.map { it.id })
        if (badges.isNotEmpty()) dao.markUserBadgesSynced(LOCAL_USER_ID, badges.map { it.badgeId })
        SyncOutcome.Success(profiles.size + progress.size + attempts.size + badges.size)
    }.getOrElse { SyncOutcome.Failure(it.message ?: "Erreur réseau") }
}
