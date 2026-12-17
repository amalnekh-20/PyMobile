# Modèle Entité-Association (Room SQLite) — PyMobile

```mermaid
erDiagram
    MODULES ||--|{ CHAPTERS : "contient"
    CHAPTERS ||--|{ LESSONS : "comporte"
    CHAPTERS ||--o{ CODE_EXERCISES : "propose"
    CHAPTERS ||--o{ QUIZ_QUESTIONS : "évalue via"
    CODE_EXERCISES ||--|{ TEST_CASES : "validé par"

    USER_PROFILES ||--o{ CHAPTER_PROGRESS : "suit"
    CHAPTERS ||--o{ CHAPTER_PROGRESS : "mesuré dans"

    USER_PROFILES ||--o{ EXERCISE_ATTEMPTS : "soumet"
    CODE_EXERCISES ||--o{ EXERCISE_ATTEMPTS : "historise"

    USER_PROFILES ||--o{ USER_BADGES : "gagne"
    BADGES ||--o{ USER_BADGES : "attribué via"

    MODULES {
        TEXT id PK
        TEXT title
        TEXT description
        INTEGER order_index
        TEXT icon_name
    }

    CHAPTERS {
        TEXT id PK
        TEXT module_id FK
        TEXT title
        INTEGER order_index
        INTEGER estimated_minutes
        INTEGER is_unlocked_by_default
    }

    LESSONS {
        TEXT id PK
        TEXT chapter_id FK
        TEXT title
        TEXT markdown_content
        TEXT code_example
        INTEGER order_index
    }

    CODE_EXERCISES {
        TEXT id PK
        TEXT chapter_id FK
        TEXT title
        TEXT prompt
        TEXT starter_code
        TEXT solution_hint
        TEXT difficulty
        INTEGER xp_reward
    }

    TEST_CASES {
        TEXT id PK
        TEXT exercise_id FK
        TEXT description
        TEXT assertion_code
        INTEGER is_hidden
        INTEGER order_index
    }

    QUIZ_QUESTIONS {
        TEXT id PK
        TEXT chapter_id FK
        TEXT question_text
        TEXT options_json
        INTEGER correct_option_index
        TEXT explanation
        INTEGER order_index
    }

    USER_PROFILES {
        TEXT id PK
        TEXT display_name
        INTEGER total_xp
        INTEGER current_streak
        INTEGER longest_streak
        INTEGER last_active_epoch_day
        TEXT sync_status
        INTEGER updated_at
    }

    CHAPTER_PROGRESS {
        TEXT user_id PK,FK
        TEXT chapter_id PK,FK
        INTEGER is_unlocked
        INTEGER lesson_read
        INTEGER exercise_passed
        INTEGER best_quiz_score
        INTEGER completed_at
        TEXT sync_status
        INTEGER updated_at
    }

    EXERCISE_ATTEMPTS {
        TEXT id PK
        TEXT user_id FK
        TEXT exercise_id FK
        TEXT submitted_code
        INTEGER passed
        INTEGER passed_tests
        INTEGER total_tests
        INTEGER execution_time_ms
        INTEGER created_at
        TEXT sync_status
    }

    BADGES {
        TEXT id PK
        TEXT title
        TEXT description
        TEXT icon_name
        TEXT criteria_code
    }

    USER_BADGES {
        TEXT user_id PK,FK
        TEXT badge_id PK,FK
        INTEGER earned_at
        TEXT sync_status
    }
```

## Notes de Conception Room
- **Clés composites** : `chapter_progress(user_id, chapter_id)` et `user_badges(user_id, badge_id)` évitent les doublons et simplifient les requêtes `UPSERT` (`@Upsert`).
- **Support Offline-First & Cloud Sync** : Toutes les tables modifiées par l'apprenant incluent `sync_status` (`LOCAL_ONLY`, `PENDING_SYNC`, `SYNCED`) et un horodatage `updated_at` / `created_at` (epoch millis) pour la résolution de conflits (*Last-Write-Wins* ou fusion max XP/progression).
- **Indexation** : Toutes les colonnes `*_id` utilisées en clé étrangère sont indexées (`CREATE INDEX`) conformément aux bonnes pratiques Room (évite les avertissements `full table scan`).
