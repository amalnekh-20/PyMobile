# Spécification des Entités Room, DAOs et DataStore — PyMobile

## 1. Configuration `PyMobileDatabase` (Room)

- **Nom de la base** : `pymobile_v1.db`
- **Version** : `1` (`exportSchema = true` pour tracer les migrations futures)
- **TypeConverters** :
  - `List<String>` <-> `String` (sérialisation JSON via `kotlinx.serialization` pour `QuizQuestionEntity.optionsJson`)
  - `Difficulty` enum <-> `String`
  - `SyncStatus` enum <-> `String`

---

## 2. Contrats des DAOs Principaux

### `CurriculumDao`
```kotlin
@Dao
interface CurriculumDao {
    @Query("SELECT * FROM modules ORDER BY order_index ASC")
    fun observeModules(): Flow<List<ModuleEntity>>

    @Transaction
    @Query("""
        SELECT c.*, COALESCE(cp.is_unlocked, c.is_unlocked_by_default) AS effective_unlocked,
               COALESCE(cp.lesson_read, 0) AS lesson_read,
               COALESCE(cp.exercise_passed, 0) AS exercise_passed,
               COALESCE(cp.best_quiz_score, 0) AS best_quiz_score
        FROM chapters c
        LEFT JOIN chapter_progress cp ON cp.chapter_id = c.id AND cp.user_id = :userId
        WHERE c.module_id = :moduleId
        ORDER BY c.order_index ASC
    """)
    fun observeChaptersWithProgress(moduleId: String, userId: String): Flow<List<ChapterWithProgressTuple>>

    @Query("SELECT * FROM lessons WHERE chapter_id = :chapterId ORDER BY order_index ASC")
    fun observeLessonsByChapter(chapterId: String): Flow<List<LessonEntity>>

    @Query("SELECT * FROM code_exercises WHERE chapter_id = :chapterId LIMIT 1")
    suspend fun getExerciseByChapter(chapterId: String): CodeExerciseEntity?

    @Query("SELECT * FROM test_cases WHERE exercise_id = :exerciseId ORDER BY order_index ASC")
    suspend fun getTestCases(exerciseId: String): List<TestCaseEntity>

    @Query("SELECT * FROM quiz_questions WHERE chapter_id = :chapterId ORDER BY order_index ASC")
    suspend fun getQuizQuestions(chapterId: String): List<QuizQuestionEntity>
}
```

### `ProgressDao`
```kotlin
@Dao
interface ProgressDao {
    @Query("SELECT * FROM user_profiles WHERE id = :userId")
    fun observeUserProfile(userId: String): Flow<UserProfileEntity?>

    @Upsert
    suspend fun upsertChapterProgress(progress: ChapterProgressEntity)

    @Insert
    suspend fun insertAttempt(attempt: ExerciseAttemptEntity)

    @Query("""
        SELECT b.*, ub.earned_at FROM badges b
        LEFT JOIN user_badges ub ON ub.badge_id = b.id AND ub.user_id = :userId
    """)
    fun observeBadgesWithStatus(userId: String): Flow<List<BadgeWithEarnedTuple>>

    @Query("SELECT * FROM chapter_progress WHERE sync_status = 'PENDING_SYNC'")
    suspend fun getPendingProgressForSync(): List<ChapterProgressEntity>
}
```

---

## 3. Règle de Déblocage Progressif des Chapitres
Un chapitre `N+1` est débloqué automatiquement (`chapter_progress.is_unlocked = 1`) lorsque le chapitre `N` satisfait :
- `lesson_read == true` **ET**
- (`exercise_passed == true` si le chapitre possède un défi de code) **ET**
- (`best_quiz_score >= 70` si le chapitre possède un QCM).

---

## 4. Preferences DataStore (`user_preferences.pb`)
Stocke les préférences légères UI/UX observées en temps réel par Jetpack Compose :

| Clé DataStore | Type | Valeur par défaut | Rôle |
| :--- | :--- | :---: | :--- |
| `dark_mode_enabled` | `Boolean` | `true` (ou suit système) | Active le thème sombre Material 3 |
| `editor_font_size_sp` | `Int` | `14` | Taille de police de l'éditeur Python (12..20 sp) |
| `auto_indent_enabled` | `Boolean` | `true` | Active l'indentation automatique à 4 espaces |
| `daily_reminder_enabled` | `Boolean` | `true` | Notification locale de maintien du *streak* |
| `last_opened_chapter_id` | `String` | `"ch_var_01"` | Raccourci "Reprendre le cours" sur le Dashboard |
