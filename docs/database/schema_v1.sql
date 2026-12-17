-- ============================================================================
-- PyMobile — Schéma SQLite / Room v1 (Offline-First + Sync Cloud Ready)
-- ENSA Khouribga — GI3-TALIS — Sprint 1 : Conception
-- ============================================================================

PRAGMA foreign_keys = ON;

-- 1. Contenu pédagogique (Pré-chargé hors-ligne)
CREATE TABLE IF NOT EXISTS modules (
    id TEXT NOT NULL PRIMARY KEY,
    title TEXT NOT NULL,
    description TEXT NOT NULL,
    order_index INTEGER NOT NULL UNIQUE,
    icon_name TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS chapters (
    id TEXT NOT NULL PRIMARY KEY,
    module_id TEXT NOT NULL,
    title TEXT NOT NULL,
    order_index INTEGER NOT NULL,
    estimated_minutes INTEGER NOT NULL DEFAULT 10,
    is_unlocked_by_default INTEGER NOT NULL DEFAULT 0 CHECK (is_unlocked_by_default IN (0, 1)),
    FOREIGN KEY (module_id) REFERENCES modules(id) ON DELETE CASCADE
);
CREATE INDEX IF NOT EXISTS idx_chapters_module_id ON chapters(module_id);
CREATE UNIQUE INDEX IF NOT EXISTS idx_chapters_module_order ON chapters(module_id, order_index);

CREATE TABLE IF NOT EXISTS lessons (
    id TEXT NOT NULL PRIMARY KEY,
    chapter_id TEXT NOT NULL,
    title TEXT NOT NULL,
    markdown_content TEXT NOT NULL,
    code_example TEXT NOT NULL,
    order_index INTEGER NOT NULL,
    FOREIGN KEY (chapter_id) REFERENCES chapters(id) ON DELETE CASCADE
);
CREATE INDEX IF NOT EXISTS idx_lessons_chapter_id ON lessons(chapter_id);

CREATE TABLE IF NOT EXISTS code_exercises (
    id TEXT NOT NULL PRIMARY KEY,
    chapter_id TEXT NOT NULL,
    title TEXT NOT NULL,
    prompt TEXT NOT NULL,
    starter_code TEXT NOT NULL,
    solution_hint TEXT NOT NULL,
    difficulty TEXT NOT NULL CHECK (difficulty IN ('BEGINNER', 'INTERMEDIATE', 'ADVANCED')),
    xp_reward INTEGER NOT NULL DEFAULT 50,
    FOREIGN KEY (chapter_id) REFERENCES chapters(id) ON DELETE CASCADE
);
CREATE INDEX IF NOT EXISTS idx_exercises_chapter_id ON code_exercises(chapter_id);

CREATE TABLE IF NOT EXISTS test_cases (
    id TEXT NOT NULL PRIMARY KEY,
    exercise_id TEXT NOT NULL,
    description TEXT NOT NULL,
    assertion_code TEXT NOT NULL,
    is_hidden INTEGER NOT NULL DEFAULT 1 CHECK (is_hidden IN (0, 1)),
    order_index INTEGER NOT NULL,
    FOREIGN KEY (exercise_id) REFERENCES code_exercises(id) ON DELETE CASCADE
);
CREATE INDEX IF NOT EXISTS idx_test_cases_exercise_id ON test_cases(exercise_id);

CREATE TABLE IF NOT EXISTS quiz_questions (
    id TEXT NOT NULL PRIMARY KEY,
    chapter_id TEXT NOT NULL,
    question_text TEXT NOT NULL,
    options_json TEXT NOT NULL, -- Liste JSON des 4 propositions
    correct_option_index INTEGER NOT NULL CHECK (correct_option_index BETWEEN 0 AND 3),
    explanation TEXT NOT NULL,
    order_index INTEGER NOT NULL,
    FOREIGN KEY (chapter_id) REFERENCES chapters(id) ON DELETE CASCADE
);
CREATE INDEX IF NOT EXISTS idx_quiz_chapter_id ON quiz_questions(chapter_id);

-- 2. Profil, Progression & Gamification
CREATE TABLE IF NOT EXISTS user_profiles (
    id TEXT NOT NULL PRIMARY KEY,
    display_name TEXT NOT NULL,
    email TEXT,
    total_xp INTEGER NOT NULL DEFAULT 0,
    current_streak INTEGER NOT NULL DEFAULT 0,
    longest_streak INTEGER NOT NULL DEFAULT 0,
    last_active_epoch_day INTEGER NOT NULL DEFAULT 0,
    sync_status TEXT NOT NULL DEFAULT 'LOCAL_ONLY' CHECK (sync_status IN ('LOCAL_ONLY', 'PENDING_SYNC', 'SYNCED')),
    updated_at INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS chapter_progress (
    user_id TEXT NOT NULL,
    chapter_id TEXT NOT NULL,
    is_unlocked INTEGER NOT NULL DEFAULT 0 CHECK (is_unlocked IN (0, 1)),
    lesson_read INTEGER NOT NULL DEFAULT 0 CHECK (lesson_read IN (0, 1)),
    exercise_passed INTEGER NOT NULL DEFAULT 0 CHECK (exercise_passed IN (0, 1)),
    best_quiz_score INTEGER NOT NULL DEFAULT 0 CHECK (best_quiz_score BETWEEN 0 AND 100),
    completed_at INTEGER,
    sync_status TEXT NOT NULL DEFAULT 'LOCAL_ONLY' CHECK (sync_status IN ('LOCAL_ONLY', 'PENDING_SYNC', 'SYNCED')),
    updated_at INTEGER NOT NULL,
    PRIMARY KEY (user_id, chapter_id),
    FOREIGN KEY (user_id) REFERENCES user_profiles(id) ON DELETE CASCADE,
    FOREIGN KEY (chapter_id) REFERENCES chapters(id) ON DELETE CASCADE
);
CREATE INDEX IF NOT EXISTS idx_chapter_progress_chapter_id ON chapter_progress(chapter_id);

CREATE TABLE IF NOT EXISTS exercise_attempts (
    id TEXT NOT NULL PRIMARY KEY,
    user_id TEXT NOT NULL,
    exercise_id TEXT NOT NULL,
    submitted_code TEXT NOT NULL,
    passed INTEGER NOT NULL CHECK (passed IN (0, 1)),
    passed_tests INTEGER NOT NULL,
    total_tests INTEGER NOT NULL,
    execution_time_ms INTEGER NOT NULL,
    created_at INTEGER NOT NULL,
    sync_status TEXT NOT NULL DEFAULT 'LOCAL_ONLY' CHECK (sync_status IN ('LOCAL_ONLY', 'PENDING_SYNC', 'SYNCED')),
    FOREIGN KEY (user_id) REFERENCES user_profiles(id) ON DELETE CASCADE,
    FOREIGN KEY (exercise_id) REFERENCES code_exercises(id) ON DELETE CASCADE
);
CREATE INDEX IF NOT EXISTS idx_attempts_user_exercise ON exercise_attempts(user_id, exercise_id);

CREATE TABLE IF NOT EXISTS badges (
    id TEXT NOT NULL PRIMARY KEY,
    title TEXT NOT NULL,
    description TEXT NOT NULL,
    icon_name TEXT NOT NULL,
    criteria_code TEXT NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS user_badges (
    user_id TEXT NOT NULL,
    badge_id TEXT NOT NULL,
    earned_at INTEGER NOT NULL,
    sync_status TEXT NOT NULL DEFAULT 'LOCAL_ONLY' CHECK (sync_status IN ('LOCAL_ONLY', 'PENDING_SYNC', 'SYNCED')),
    PRIMARY KEY (user_id, badge_id),
    FOREIGN KEY (user_id) REFERENCES user_profiles(id) ON DELETE CASCADE,
    FOREIGN KEY (badge_id) REFERENCES badges(id) ON DELETE CASCADE
);
CREATE INDEX IF NOT EXISTS idx_user_badges_badge_id ON user_badges(badge_id);
