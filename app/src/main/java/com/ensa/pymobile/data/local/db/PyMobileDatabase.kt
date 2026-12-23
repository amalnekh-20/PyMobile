package com.ensa.pymobile.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.ensa.pymobile.data.local.db.dao.CurriculumDao
import com.ensa.pymobile.data.local.db.dao.ProgressDao
import com.ensa.pymobile.data.local.db.dao.SeedDao
import com.ensa.pymobile.data.local.db.entities.*

/** Base Room `pymobile_v1.db` — 11 tables conformes à docs/database/schema_v1.sql. */
@Database(
    entities = [
        ModuleEntity::class, ChapterEntity::class, LessonEntity::class, CodeExerciseEntity::class,
        TestCaseEntity::class, QuizQuestionEntity::class, UserProfileEntity::class,
        ChapterProgressEntity::class, ExerciseAttemptEntity::class, BadgeEntity::class, UserBadgeEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class PyMobileDatabase : RoomDatabase() {
    abstract fun curriculumDao(): CurriculumDao
    abstract fun progressDao(): ProgressDao
    abstract fun seedDao(): SeedDao

    companion object {
        const val NAME = "pymobile_v1.db"
        /** Utilisateur local unique (l'app est mono-profil hors-ligne). */
        const val LOCAL_USER_ID = "local_user"
    }
}
