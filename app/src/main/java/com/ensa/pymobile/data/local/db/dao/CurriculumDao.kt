package com.ensa.pymobile.data.local.db.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import com.ensa.pymobile.data.local.db.entities.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CurriculumDao {

    @Query(MODULES_WITH_PROGRESS + " ORDER BY m.order_index ASC")
    fun observeModulesWithProgress(userId: String): Flow<List<ModuleWithProgressTuple>>

    @Query(MODULES_WITH_PROGRESS + " WHERE m.id = :moduleId")
    fun observeModuleWithProgress(moduleId: String, userId: String): Flow<ModuleWithProgressTuple?>

    @Query(CHAPTERS_WITH_PROGRESS + " WHERE c.module_id = :moduleId ORDER BY c.order_index ASC")
    fun observeChaptersWithProgress(moduleId: String, userId: String): Flow<List<ChapterWithProgressTuple>>

    @Query(CHAPTERS_WITH_PROGRESS + " WHERE c.id = :chapterId")
    fun observeChapterWithProgress(chapterId: String, userId: String): Flow<ChapterWithProgressTuple?>

    @Query(
        CHAPTERS_WITH_PROGRESS +
            " JOIN modules m ON m.id = c.module_id ORDER BY m.order_index ASC, c.order_index ASC",
    )
    suspend fun getAllChaptersOrdered(userId: String): List<ChapterWithProgressTuple>

    @Query("SELECT * FROM lessons WHERE chapter_id = :chapterId ORDER BY order_index ASC")
    fun observeLessonsByChapter(chapterId: String): Flow<List<LessonEntity>>

    @Transaction
    @Query("SELECT * FROM code_exercises WHERE chapter_id = :chapterId LIMIT 1")
    fun observeExerciseByChapter(chapterId: String): Flow<ExerciseWithTests?>

    @Transaction
    @Query("SELECT * FROM code_exercises WHERE id = :exerciseId")
    suspend fun getExercise(exerciseId: String): ExerciseWithTests?

    @Query("SELECT * FROM quiz_questions WHERE chapter_id = :chapterId ORDER BY order_index ASC")
    fun observeQuizQuestions(chapterId: String): Flow<List<QuizQuestionEntity>>

    @Query("SELECT COUNT(*) FROM code_exercises WHERE chapter_id = :chapterId")
    suspend fun countExercises(chapterId: String): Int

    @Query("SELECT COUNT(*) FROM quiz_questions WHERE chapter_id = :chapterId")
    suspend fun countQuizQuestions(chapterId: String): Int

    @Query("SELECT COUNT(*) FROM chapters")
    fun observeChapterCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM modules")
    suspend fun countModules(): Int

    private companion object {
        const val CHAPTERS_WITH_PROGRESS = """
            SELECT c.*, COALESCE(cp.is_unlocked, 0) OR c.is_unlocked_by_default AS effective_unlocked,
                   COALESCE(cp.lesson_read, 0) AS lesson_read,
                   COALESCE(cp.exercise_passed, 0) AS exercise_passed,
                   COALESCE(cp.best_quiz_score, 0) AS best_quiz_score,
                   cp.completed_at AS completed_at
            FROM chapters c
            LEFT JOIN chapter_progress cp ON cp.chapter_id = c.id AND cp.user_id = :userId
        """
        const val MODULES_WITH_PROGRESS = """
            SELECT m.*,
                (SELECT COUNT(*) FROM chapters c WHERE c.module_id = m.id) AS total_chapters,
                (SELECT COUNT(*) FROM chapters c JOIN chapter_progress cp
                    ON cp.chapter_id = c.id AND cp.user_id = :userId
                    WHERE c.module_id = m.id AND cp.completed_at IS NOT NULL) AS completed_chapters,
                (SELECT COUNT(*) FROM chapters c LEFT JOIN chapter_progress cp
                    ON cp.chapter_id = c.id AND cp.user_id = :userId
                    WHERE c.module_id = m.id AND (COALESCE(cp.is_unlocked, 0) OR c.is_unlocked_by_default)) AS unlocked_chapters
            FROM modules m
        """
    }
}
