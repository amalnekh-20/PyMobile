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
