# Dossier d'Architecture Technique — PyMobile

## 1. Choix Architecturaux : Clean Architecture + MVVM

Conformément aux exigences du cahier des charges (30 % de la note d'évaluation), **PyMobile** applique une séparation stricte en trois couches respectant la règle de dépendance (*Dependency Rule*) : les couches externes dépendent uniquement des abstractions de la couche `domain`.

```text
┌─────────────────────────────────────────────────────────────┐
│                   PRESENTATION LAYER                        │
│  Jetpack Compose UI (Material 3) ──▶ ViewModel (StateFlow)  │
└───────────────────────────────┬─────────────────────────────┘
                                │ appelle
                                ▼
┌─────────────────────────────────────────────────────────────┐
│                      DOMAIN LAYER                           │
│   UseCases (Logique métier) ──▶ Repository Interfaces       │
│   Domain Models (Kotlin pur, zéro dépendance Android)       │
└───────────────────────────────▲─────────────────────────────┘
                                │ implémente
┌───────────────────────────────┴─────────────────────────────┐
│                       DATA LAYER                            │
│  RepositoryImpl ──▶ Local (Room + DataStore)                │
│                 ──▶ PythonEngine (Chaquopy SDK)             │
│                 ──▶ Remote (Cloud Sync - Sprint 4)          │
└─────────────────────────────────────────────────────────────┘
```

### Structure des packages Kotlin (prévue pour le Sprint 2)
```text
com.ensa.pymobile/
├── PyMobileApp.kt                     # @HiltAndroidApp
├── di/                                # Modules Hilt (DatabaseModule, EngineModule, RepoModule)
├── domain/
│   ├── model/                         # Module, Chapter, Lesson, Exercise, TestCase, Quiz, UserStats, Badge
│   ├── repository/                    # Interfaces : CurriculumRepository, ProgressRepository, PythonRepository
│   └── usecase/                       # GetModulesUseCase, ExecutePythonCodeUseCase, ValidateExerciseUseCase...
├── data/
│   ├── local/
│   │   ├── db/                        # PyMobileDatabase, TypeConverters
│   │   ├── dao/                       # ModuleDao, ChapterDao, ProgressDao, BadgeDao
│   │   └── entity/                    # ModuleEntity, ChapterEntity, UserProgressEntity...
│   ├── datastore/                     # UserPreferencesManager (Dark mode, fontSize, streak)
│   ├── mapper/                        # Extension functions Entity <-> Domain
│   ├── python/                        # ChaquopyPythonEngine, ErrorTranslator, TestRunnerScript
│   └── repository/                    # Implémentations concrètes + logique Offline-First
└── presentation/
    ├── theme/                         # Color, Type, Theme (Light & Dark Material 3)
    ├── navigation/                    # PyMobileNavHost, Screen routes
    ├── components/                    # CodeEditorView, ShortcutBar, ConsoleOutput, BadgeCard
    └── screens/
        ├── dashboard/                 # DashboardScreen + DashboardViewModel + DashboardUiState
        ├── modules/                   # ModuleListScreen + ChapterListScreen
        ├── lesson/                    # LessonReaderScreen + LessonViewModel
        ├── editor/                    # Playground / ExerciseScreen + EditorViewModel
        ├── quiz/                      # QuizScreen + QuizViewModel
        └── profile/                   # ProfileSettingsScreen + ProfileViewModel
```

---

## 2. Respect des Principes SOLID

| Principe | Application concrète dans PyMobile |
| :--- | :--- |
| **S — Single Responsibility** | Chaque `UseCase` encapsule une seule action métier (`ExecutePythonCodeUseCase`, `EvaluateQuizUseCase`, `UpdateStreakUseCase`). L'`ErrorTranslator` ne s'occupe que de la traduction pédagogique des `stderr`. |
| **O — Open/Closed** | `PythonExecutionEngine` est une interface : on peut brancher `ChaquopyPythonEngine` (Option A) ou `PistonApiPythonEngine` (Option B) sans modifier les `UseCases`. |
| **L — Liskov Substitution** | Les implémentations locales/distantes de `CurriculumRepository` et `PythonExecutionEngine` sont interchangeables dans les tests unitaires via MockK/Fakes. |
| **I — Interface Segregation** | Séparation des dépôts : `CurriculumRepository` (lecture cours), `ProgressRepository` (avancement/streaks), `PythonExecutionEngine` (exécution). |
| **D — Dependency Inversion** | Les `ViewModel` et `UseCase` dépendent d'interfaces du package `domain`, injectées par **Hilt** (`@Binds`). |

---

## 3. Stratégie du Moteur Python (Option A : Chaquopy Offline-First)

### 3.1 Justification du choix
L'Option A (**Chaquopy SDK**) est retenue afin de respecter nativement l'exigence **Offline-First** :
- Exécution 100 % locale sans dépendance réseau ni quota d'API externe.
- Temps de réponse quasi instantané (< 100 ms après initialisation de la VM Python).
- Possibilité d'exécuter un *runner* de tests unitaires Python embarqué (`runner.py`) pour valider les défis de code hors connexion.

### 3.2 Gestion des boucles infinies (Timeout) & Sécurité
Le jury accorde une attention particulière à la **gestion des boucles infinies** (*Fonctionnalités & Moteur Python — 30 %*). Comme l'interpréteur CPython embarqué via Chaquopy tourne dans le processus Android, une boucle `while True: pass` bloquerait le thread indéfiniment sans garde-fou.

**Architecture de protection à 2 niveaux :**
1. **Niveau Kotlin (Coroutine Watchdog)** :
   - L'exécution tourne sur `Dispatchers.Default` (hors `MainThread`).
   - Encapsulation dans `withTimeoutOrNull(EXECUTION_TIMEOUT_MS)` (fixé à **3000 ms** par défaut).
   - En cas de dépassement, annulation coopérative + interruption du traceur Python.
2. **Niveau Python (`sys.settrace` Watchdog dans `runner.py`)** :
   - Avant d'exécuter le code de l'apprenant (`exec(user_code, safe_globals)`), un hook `sys.settrace` vérifie à chaque ligne/appel le temps écoulé (`time.monotonic() - start_time > max_seconds`) et un compteur maximal d'instructions/itérations.
   - Si le seuil est dépassé, une exception dédiée `PyMobileTimeoutError` est levée proprement à l'intérieur de Python, libérant immédiatement le thread natif sans crasher la JVM.
   - Restriction des fonctions dangereuses dans `safe_globals` (`open`, `os.system`, `eval` non autorisés hors contexte pédagogique, `input()` redirigé vers des entrées simulées pour les tests).

### 3.3 Traduction Pédagogique des Erreurs (`stderr`)
Les débutants sont souvent bloqués par les *tracebacks* anglais bruts. Le composant `PythonErrorTranslator` analyse le `stderr` / type d'exception Python et génère un message structuré en français :
- `SyntaxError` -> *"Erreur de syntaxe à la ligne X : vérifie les deux-points (`:`) ou les parenthèses manquantes."*
- `IndentationError` -> *"Problème d'indentation à la ligne X : en Python, les blocs après `if`, `for` ou `def` doivent être décalés de 4 espaces."*
- `NameError: name 'x' is not defined` -> *"La variable ou fonction `'x'` n'est pas encore définie avant son utilisation (ligne Y)."*
- `TypeError` / `ZeroDivisionError` / `IndexError` -> Explications simples + conseil correctif.

---

## 4. Stratégie Offline-First & Synchronisation Cloud

- **Source unique de vérité (*Single Source of Truth*)** : L'UI observe uniquement **Room** via `Flow<T>`.
- Le contenu pédagogique (modules, chapitres, leçons, exercices, QCM) est pré-embarqué au premier lancement via `RoomDatabase.Callback` (`seed_curriculum_v1.json`).
- Chaque progression utilisateur (`UserProgressEntity`, `AttemptEntity`, `UserBadgeEntity`) possède un champ `sync_status` (`LOCAL_ONLY`, `PENDING_SYNC`, `SYNCED`) et `updated_at` (epoch millis).
- En Sprint 4, un `WorkManager` périodique synchronisera les enregistrements `PENDING_SYNC` vers Firebase/Backend dès qu'une connexion réseau est disponible, sans jamais bloquer l'apprentissage hors-ligne.
