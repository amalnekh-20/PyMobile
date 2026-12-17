# Graphe de Navigation & États UI — PyMobile

## 1. Architecture de Navigation (Jetpack Compose Navigation)

L'application utilise une `NavigationBar` Material 3 à 4 onglets principaux pour les écrans racines, et des routes dédiées (sans barre inférieure) pour la lecture de cours, l'éditeur de code et les quiz afin de maximiser l'espace vertical sur mobile.

```mermaid
flowchart TD
    Splash["Splash / Onboarding\n(Init Seed Room si 1er lancement)"] --> Home

    subgraph BottomNav["Barre de Navigation Principale (4 onglets)"]
        Home["🏠 Accueil / Dashboard\n(Progression %, Streak, Reprendre)"]
        Courses["📚 Parcours\n(5 Modules Python)"]
        Playground["💻 Sandbox Python\n(Éditeur libre)"]
        Profile["🏆 Profil & Badges\n(Badges, Paramètres, Dark Mode)"]
    end

    Courses --> Chapters["Liste des Chapitres\n(État : Verrouillé / En cours / Terminé)"]
    Chapters --> Lesson["📖 Lecteur de Leçon\n(Markdown + Exemples exécutables)"]
    Lesson -->|"Bouton : Essayer"| Playground
    Lesson -->|"Bouton : Défi Code"| Exercise["🧪 Défi de Code\n(Éditeur + Tests cachés)"]
    Exercise -->|"Défi validé"| Quiz["✅ QCM Fin de Chapitre"]
    Quiz -->|"Score >= 70%"| Reward["🎉 Écran Récompense\n(+XP, Badge, Chapitre suivant débloqué)"]
    Reward --> Chapters
```

---

## 2. États UI Unidirectionnels (UDF — Unidirectional Data Flow)

Chaque écran expose une `data class` ou `sealed interface` d'état via `StateFlow` :

```mermaid
stateDiagram-v2
    [*] --> Loading : Ouverture écran
    Loading --> Ready : Données Room chargées
    Ready --> Executing : Action "Exécuter" ou "Valider"
    Executing --> ResultSuccess : stdout / tests 100% OK
    Executing --> ResultError : stderr traduit ou test échoué
    Executing --> ResultTimeout : Dépassement 3000ms (boucle infinie)
    ResultSuccess --> Ready : Nouvelle édition
    ResultError --> Ready : Nouvelle édition
    ResultTimeout --> Ready : Correction boucle
```
