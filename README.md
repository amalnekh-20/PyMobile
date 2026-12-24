# PyMobile — Application Android d'Apprentissage Interactif de Python

> **ENSA Khouribga** — Cycle Ingénieur 3ème Année Génie Informatique (**GI3-TALIS**)  
> **Année Universitaire :** 2026–2027  
> **Encadrant :** Pr. SAADI Mostafa  
> **Module :** Développement Mobile Android

---

## 1. Présentation du Projet

**PyMobile** est une application Android native (*Offline-First*) permettant aux débutants et étudiants d'apprendre la programmation Python directement sur smartphone. Elle combine :

1. **Parcours de formation progressif** : 5 modules thématiques (*Variables*, *Structures de contrôle*, *Fonctions*, *POO*, *Manipulation de données*) avec déblocage séquentiel des chapitres.
2. **Éditeur et interpréteur Python embarqué** : coloration syntaxique, numérotation des lignes, indentation automatique, barre de raccourcis ergonomique (`:`, `(`, `)`, `Tab`, etc.), exécution hors-ligne via **Chaquopy** avec gestion de timeout (anti-boucles infinies) et traduction pédagogique des erreurs (`stderr`).
3. **Validation automatique & QCM** : défis de code vérifiés par tests unitaires cachés et quiz adaptatifs de fin de chapitre.
4. **Gamification & Suivi** : tableau de bord (avancement global, *streaks* quotidiens, badges de compétences) avec persistance locale **Room / DataStore** et synchronisation Cloud.

---

## 2. Stack Technique & Architecture

| Composant | Technologie retenue | Justification |
| :--- | :--- | :--- |
| **Langage & UI** | Kotlin + Jetpack Compose (Material Design 3) | UI déclarative moderne, support natif *Light/Dark Mode*. |
| **Architecture** | Clean Architecture + MVVM (`domain`, `data`, `presentation`) | Respect des principes SOLID, testabilité et maintenabilité. |
| **Moteur Python** | **Chaquopy SDK** (Option A - Offline-First) | Interpréteur Python embarqué dans l'APK, aucune latence réseau. |
| **Persistance** | Room (SQLite) + Preferences DataStore | Stockage structuré hors-ligne + préférences utilisateur réactives. |
| **Asynchronisme** | Kotlin Coroutines + `StateFlow` / `Flow` | Flux unidirectionnel réactif et exécution non-bloquante. |
| **Injection de Dépendances** | Dagger Hilt | Injection standard Android par scopes (`Singleton`, `ViewModel`). |
| **Tests** | JUnit 5, MockK, Compose UI Testing | Couverture unitaire sur `domain` / `ViewModels` et tests UI. |

---

## 3. Structure du Dépôt (Sprint 1 — Conception)

```text
PyMobile/
├── README.md
├── CONTRIBUTING.md                     # Convention GitFlow & Conventional Commits
├── .gitignore
└── docs/
    ├── architecture/
    │   └── architecture-technique.md   # Clean Architecture, MVVM, Chaquopy & Timeout
    ├── uml/
    │   ├── 01-use-case.puml            # Diagramme de Cas d'Utilisation (PlantUML)
    │   ├── 01-use-case.md              # Diagramme de Cas d'Utilisation (Mermaid)
    │   ├── 02-class-diagram.puml       # Diagramme de Classes Domain/Data/UI
    │   ├── 02-class-diagram.md         # Diagramme de Classes (Mermaid)
    │   ├── 03-sequence-diagrams.puml   # Séquences : Exécution Python & Validation
    │   ├── 03-sequence-diagrams.md     # Séquences (Mermaid)
    │   └── 04-navigation-state.md      # Graphe de Navigation & États UI
    ├── database/
    │   ├── room-erd.puml               # Modèle Entité-Association (PlantUML)
    │   ├── room-erd.md                 # Modèle Entité-Association (Mermaid)
    │   ├── schema_v1.sql               # DDL SQLite complet (Tables, FK, Index)
    │   ├── room-entities-spec.md       # Spécification Entités Room, DAOs & DataStore
    │   └── seed_curriculum_v1.json     # Jeu de données initial (5 modules Python)
    └── design/
        ├── design-system.md            # Material 3 Light/Dark, Typographie, Composants
        ├── tokens.json                 # Design Tokens (compatibles Figma Tokens Studio)
        ├── figma-specs.md              # Spécifications détaillées des 7 écrans Figma
        └── prototype/
            ├── index.html              # Prototype mobile interactif (Light/Dark + Éditeur)
            ├── styles.css
            └── app.js
```

---

## 4. Planification des Sprints (8 Semaines)

- [x] **Sprint 1 (Semaines 1–2) — Conception** : Architecture Clean/MVVM, diagrammes UML, schéma Room/DataStore, maquettes Figma & prototype UI/UX, dépôt GitFlow (`v0.1.0-sprint1`).
- [ ] **Sprint 2 (Semaines 3–4) — Socle & Cours** : Setup projet Android/Gradle/Hilt, couche `domain` & `data` (Room), navigation Compose, lecteur de cours & profil utilisateur.
- [ ] **Sprint 3 (Semaines 5–6) — Moteur Python** : Intégration Chaquopy, éditeur de code ergonomique, exécution sécurisée avec timeout, tests cachés & QCM.
- [ ] **Sprint 4 (Semaines 7–8) — Finition & Tests** : Synchronisation Cloud, tests JUnit5/MockK/Compose, optimisation, rapport technique & APK signé.

---

## 5. Workflow Git (GitFlow)

Ce dépôt suit strictement le modèle **GitFlow** (voir [CONTRIBUTING.md](CONTRIBUTING.md)) :
- `main` : versions stables et jalons validés (tagués par sprint, ex. `v0.1.0-sprint1`).
- `develop` : branche d'intégration continue des fonctionnalités.
- `feature/<nom>` : développement isolé d'un module ou livrable.
- `release/<version>` : préparation et stabilisation d'un jalon de sprint.

---

## 6. Lancer le projet

### Prérequis
- **Android Studio** récent (AGP 9.4), JDK 17+ (le JBR fourni avec Android Studio suffit).
- **Android SDK 37** (Platform `android-37.0`) installé via *SDK Manager*.
- Connexion Internet au **premier** build (téléchargement des dépendances Gradle et du runtime Python de Chaquopy). Ensuite, l'application fonctionne **100 % hors-ligne**.

### Sur l'émulateur
1. *File › Open* → sélectionner le dossier racine `PyMobile/`.
2. Attendre la fin de **Gradle Sync** (barre de progression en bas).
3. *Device Manager* → créer/démarrer un émulateur (image **x86_64**, Android 7.0+).
4. Choisir la configuration **app** puis **Run ▶**.

En ligne de commande :
```bash
./gradlew assembleDebug      # APK : app/build/outputs/apk/debug/app-debug.apk
./gradlew test               # tests unitaires JUnit 5 (domain, ViewModels, traducteur d'erreurs, éditeur)
./gradlew connectedAndroidTest   # tests instrumentés (Room DAO + Compose UI), émulateur démarré
```

### Sur un téléphone Android réel
1. Sur le téléphone : *Paramètres › À propos du téléphone* → appuyer 7 fois sur **Numéro de build** pour activer les **Options pour les développeurs**.
2. *Options pour les développeurs* → activer **Débogage USB**.
3. Brancher le téléphone en USB et accepter l'empreinte RSA de l'ordinateur.
4. Dans Android Studio, sélectionner le téléphone dans la liste des appareils puis **Run ▶**.

Les ABI embarquées par Chaquopy sont `arm64-v8a`, `armeabi-v7a` (téléphones) et `x86_64` (émulateur) — voir `ndk.abiFilters` dans `app/build.gradle.kts`.

### Générer un APK release signé
1. *Build › Generate Signed App Bundle / APK…* → **APK**.
2. *Create new…* pour créer un keystore (`.jks`) — **à conserver hors du dépôt** (ignoré par `.gitignore`).
3. Choisir la variante **release** → *Create*. L'APK est généré dans `app/release/`.
4. Installer : `adb install app/release/app-release.apk` (ou copier l'APK sur le téléphone).

### Activer la synchronisation Firebase (optionnel, UC11)
Sans configuration, l'app utilise `NoOpSyncRepository` : la progression reste locale et le bouton *Synchroniser maintenant* affiche « Cloud non configuré ».
1. Créer un projet sur la [console Firebase](https://console.firebase.google.com) et ajouter une app Android `com.ensa.pymobile`.
2. Activer **Authentication › Anonyme** et **Cloud Firestore**.
3. Télécharger `google-services.json` et le placer dans `app/` (fichier ignoré par Git).
4. Re-synchroniser Gradle : le plugin `com.google.gms.google-services` est appliqué automatiquement, `FirebaseSyncRepository` remplace l'implémentation locale et `SyncWorker` (WorkManager, contrainte réseau) pousse les lignes `PENDING_SYNC` toutes les 6 h.

Règles Firestore minimales :
```
rules_version = '2';
service cloud.firestore {
  match /databases/{db}/documents {
    match /users/{uid}/{document=**} {
      allow read, write: if request.auth != null && request.auth.uid == uid;
    }
  }
}
```

### Architecture du code (Sprint 2–4)
```text
app/src/main/
├── java/com/ensa/pymobile/
│   ├── PyMobileApp.kt / MainActivity.kt
│   ├── di/            Modules Hilt (Database, DataStore, Repository, Python, Dispatchers)
│   ├── domain/        Kotlin pur : model/, repository/ (interfaces), usecase/ (règles métier)
│   ├── data/          local/db (Room, 11 tables, SeedLoader), local/datastore, python/ (Chaquopy),
│   │                  sync/ (NoOp, Firebase, SyncWorker), mapper/, repository/ (implémentations)
│   └── presentation/  theme/, navigation/, components/ (CodeEditor, ShortcutBar, ConsolePanel…), screens/
├── python/runner.py   Exécution isolée, capture stdout/stderr, timeout settrace 3 s
└── assets/seed_curriculum_v1.json   5 modules, 18 chapitres, 18 défis, 59 questions de QCM
```

### Limites connues
- **Timeout** : `sys.settrace` n'interrompt pas un appel C bloquant (`sum(range(10**12))`, très gros calcul natif). Le watchdog Kotlin (`withTimeoutOrNull`) rend tout de même la main à l'interface ; `time.sleep` est plafonné à 0,5 s par appel dans le bac à sable.
- **Sandbox** : `open`, `eval`, `exec`, `input` (renvoie une chaîne vide) et les modules système (`os`, `sys`, `subprocess`…) sont désactivés.
- **Polices** : Plus Jakarta Sans, Inter et JetBrains Mono (licence SIL OFL) sont embarquées dans `res/font` ; les icônes Material (Apache 2.0) dans `res/drawable/ic_*.xml`.
