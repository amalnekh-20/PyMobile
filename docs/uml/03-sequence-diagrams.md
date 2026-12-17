# Diagrammes de Séquence — PyMobile

## Séquence 1 : Exécution de code Python (avec protection boucle infinie & traduction `stderr`)

```mermaid
sequenceDiagram
    autonumber
    actor User as Apprenant
    participant UI as EditorScreen (Compose)
    participant VM as EditorViewModel
    participant UC as ExecutePythonCodeUseCase
    participant Engine as ChaquopyPythonEngine
    participant Py as runner.py (sys.settrace)
    participant Trans as PythonErrorTranslator

    User->>UI: Clique sur "Exécuter ▶"
    UI->>VM: onRunClicked()
    VM-->>UI: uiState(isRunning = true)
    VM->>UC: invoke(userCode)
    UC->>Engine: run(userCode, timeoutMs = 3000)

    Note over Engine,Py: Exécution sur Dispatchers.Default (hors MainThread)
    Engine->>Py: exec_with_watchdog(userCode, max_sec = 3.0)

    alt Succès (< 3s)
        Py-->>Engine: stdout, stderr = ""
        Engine-->>UC: ExecutionResult(isSuccess = true)
    else Erreur Python (SyntaxError, IndentationError...)
        Py-->>Engine: rawStderr
        Engine->>Trans: translate(rawStderr)
        Trans-->>Engine: message pédagogique en français
        Engine-->>UC: ExecutionResult(isSuccess = false, stderrFriendly)
    else Boucle infinie (> 3s)
        Py->>Py: sys.settrace lève PyMobileTimeoutError
        Py-->>Engine: Timeout intercepté
        Engine-->>UC: ExecutionResult(isTimeout = true)
    end

    UC-->>VM: ExecutionResult
    VM-->>UI: uiState(isRunning = false, result)
    UI-->>User: Affiche la sortie console ou l'aide contextuelle
```

---

## Séquence 2 : Validation d'un défi par tests cachés & déblocage progressif

```mermaid
sequenceDiagram
    autonumber
    actor User as Apprenant
    participant UI as ExerciseScreen
    participant VM as EditorViewModel
    participant UC as ValidateExerciseUseCase
    participant CurRepo as CurriculumRepository (Room)
    participant PyRepo as PythonRepository (Chaquopy)
    participant ProgRepo as ProgressRepository (Room)

    User->>UI: Clique sur "Valider le défi ✓"
    UI->>VM: onValidateClicked(exerciseId)
    VM->>UC: invoke(exerciseId, userCode)

    UC->>CurRepo: getTestCases(exerciseId)
    CurRepo-->>UC: List<TestCase> (visibles + cachés)

    UC->>PyRepo: runAssertions(userCode, testCases)
    PyRepo-->>UC: ValidationResult(passedCount, totalCount)

    alt Tous les tests réussis (allPassed == true)
        UC->>ProgRepo: markExerciseCompleted(exerciseId, xpReward)
        UC->>ProgRepo: refreshDailyStreak()
        UC->>ProgRepo: checkAndAwardBadges()
        UC->>ProgRepo: unlockNextChapterIfReady(chapterId)
        ProgRepo-->>UC: Mise à jour persistée (sync_status = PENDING_SYNC)
    end

    UC-->>VM: ValidationResult
    VM-->>UI: Affiche succès (+XP, badge) ou détail des tests échoués
```
