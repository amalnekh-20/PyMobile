# Diagramme de Classes (Clean Architecture & MVVM) — PyMobile

```mermaid
classDiagram
    direction TB

    namespace Domain_Models {
        class LearningModule {
            +String id
            +String title
            +String description
            +Int orderIndex
            +Int totalChapters
        }
        class Chapter {
            +String id
            +String moduleId
            +String title
            +Int orderIndex
            +Boolean isUnlocked
            +Boolean isCompleted
        }
        class Lesson {
            +String id
            +String chapterId
            +String title
            +String markdownContent
            +String codeExample
        }
        class CodeExercise {
            +String id
            +String chapterId
            +String title
            +String prompt
            +String starterCode
            +Int xpReward
        }
        class TestCase {
            +String id
            +String exerciseId
            +String description
            +String assertionCode
            +Boolean isHidden
        }
        class QuizQuestion {
            +String id
            +String chapterId
            +String questionText
            +List~String~ options
            +Int correctOptionIndex
        }
        class ExecutionResult {
            +String stdout
            +String stderrRaw
            +String stderrFriendly
            +Long executionTimeMs
            +Boolean isSuccess
            +Boolean isTimeout
        }
        class UserProfile {
            +String id
            +String displayName
            +Int totalXp
            +Int currentStreak
            +Int longestStreak
        }
        class Badge {
            +String id
            +String title
            +String criteriaCode
            +Long earnedAt
        }
    }

    namespace Domain_Contracts {
        class CurriculumRepository {
            <<interface>>
            +observeModules() Flow~List~LearningModule~~
            +observeChapters(moduleId) Flow~List~Chapter~~
            +getExerciseByChapter(chapterId) Flow~CodeExercise~
        }
        class PythonRepository {
            <<interface>>
            +executeCode(code, timeoutMs) ExecutionResult
            +validateExercise(exerciseId, code) ValidationResult
        }
        class ProgressRepository {
            <<interface>>
            +observeUserProfile() Flow~UserProfile~
            +markChapterCompleted(chapterId, xp)
            +unlockNextChapter(chapterId)
        }
        class ValidateExerciseUseCase {
            +invoke(exerciseId, userCode) ValidationResult
        }
    }

    namespace Data_Python {
        class ChaquopyPythonEngine {
            -PythonErrorTranslator translator
            +run(script, timeoutMs) ExecutionResult
        }
        class PythonErrorTranslator {
            +translate(rawStderr) String
        }
    }

    namespace Presentation {
        class EditorViewModel {
            +StateFlow~EditorUiState~ uiState
            +onCodeChanged(code)
            +onRunClicked()
            +onValidateClicked()
        }
        class EditorUiState {
            +String code
            +Boolean isRunning
            +ExecutionResult executionResult
        }
    }

    LearningModule "1" *-- "1..*" Chapter
    Chapter "1" *-- "1..*" Lesson
    Chapter "1" *-- "0..*" CodeExercise
    Chapter "1" *-- "0..*" QuizQuestion
    CodeExercise "1" *-- "1..*" TestCase
    ValidateExerciseUseCase --> PythonRepository
    ValidateExerciseUseCase --> ProgressRepository
    ChaquopyPythonEngine ..|> PythonRepository
    ChaquopyPythonEngine --> PythonErrorTranslator
    EditorViewModel --> ValidateExerciseUseCase
    EditorViewModel *-- EditorUiState
```

## Responsabilités par Couche
- **`domain`** : Modèles immutables (`data class`), contrats d'accès (`interface Repository`) et règles métier (`UseCase`). Aucune importation `android.*` ou `androidx.room.*`.
- **`data`** : Implémentations concrètes (`Room`, `DataStore`, `ChaquopyPythonEngine`), mappers `Entity -> Domain`, et gestion de l'état de synchronisation.
- **`presentation`** : Composables Jetpack Compose sans logique métier, pilotés par des `StateFlow<UiState>` exposés par les `ViewModel`.
