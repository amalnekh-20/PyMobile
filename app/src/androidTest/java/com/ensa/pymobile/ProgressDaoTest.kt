package com.ensa.pymobile

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.ensa.pymobile.data.local.db.PyMobileDatabase
import com.ensa.pymobile.data.local.db.entities.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** Test Room instrumenté : progression, déblocage effectif et statut de synchronisation. */
@RunWith(AndroidJUnit4::class)
class ProgressDaoTest {
    private lateinit var db: PyMobileDatabase
    private val user = PyMobileDatabase.LOCAL_USER_ID

    @Before fun setUp() = runTest {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), PyMobileDatabase::class.java).build()
        db.seedDao().upsertAll(
            modules = listOf(ModuleEntity("m1", "Variables", "…", 1, "data_object")),
            chapters = listOf(
                ChapterEntity("c1", "m1", "Chapitre 1", 1, 8, isUnlockedByDefault = true),
                ChapterEntity("c2", "m1", "Chapitre 2", 2, 8, isUnlockedByDefault = false),
            ),
            lessons = emptyList(), exercises = emptyList(), testCases = emptyList(), quiz = emptyList(),
            badges = listOf(BadgeEntity("b1", "Hello", "…", "terminal", "FIRST_EXECUTION")),
        )
        db.progressDao().insertUserProfileIfAbsent(UserProfileEntity(user, "Étudiant", updatedAt = 0))
    }

    @After fun tearDown() = db.close()

    @Test fun chapitreParDefautDebloqueEtSuivantVerrouille() = runTest {
        val chapters = db.curriculumDao().observeChaptersWithProgress("m1", user).first()
        assertTrue(chapters[0].effectiveUnlocked)
        assertFalse(chapters[1].effectiveUnlocked)
    }

    @Test fun upsertProgressionDebloqueEtPasseEnPendingSync() = runTest {
        db.progressDao().upsertChapterProgress(
            ChapterProgressEntity(user, "c2", isUnlocked = true, syncStatus = SyncStatus.PENDING_SYNC, updatedAt = 1),
        )
        val c2 = db.curriculumDao().observeChapterWithProgress("c2", user).first()!!
        assertTrue(c2.effectiveUnlocked)
        assertEquals(listOf("c2"), db.progressDao().getPendingProgressForSync().map { it.chapterId })

        db.progressDao().markProgressSynced(user, listOf("c2"))
        assertTrue(db.progressDao().getPendingProgressForSync().isEmpty())
    }

    @Test fun xpEtBadges() = runTest {
        db.progressDao().addXp(user, 60, now = 5)
        assertEquals(60, db.progressDao().getUserProfile(user)!!.totalXp)

        assertEquals(null, db.progressDao().observeBadgesWithStatus(user).first().single().earnedAt)
        db.progressDao().insertUserBadge(UserBadgeEntity(user, "b1", earnedAt = 42))
        assertEquals(42L, db.progressDao().observeBadgesWithStatus(user).first().single().earnedAt)
    }

    @Test fun compteursDeModule() = runTest {
        db.progressDao().upsertChapterProgress(ChapterProgressEntity(user, "c1", isUnlocked = true, completedAt = 10, updatedAt = 10))
        val m = db.curriculumDao().observeModulesWithProgress(user).first().single()
        assertEquals(2, m.totalChapters)
        assertEquals(1, m.completedChapters)
        assertEquals(1, m.unlockedChapters)
    }
}
