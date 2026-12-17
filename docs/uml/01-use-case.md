# Diagramme de Cas d'Utilisation — PyMobile

```mermaid
flowchart LR
    Student(["👤 Apprenant (Étudiant)"])
    Chaquopy(["⚙️ Moteur Python (Chaquopy)"])
    Cloud(["☁️ Service Cloud Sync"])

    subgraph PyMobile["Système PyMobile (Android Offline-First)"]
        direction TB
        subgraph Parcours["Parcours & Cours"]
            UC1["UC1 : Consulter modules & chapitres"]
            UC2["UC2 : Lire une leçon hors-ligne"]
            UC3["UC3 : Débloquer chapitre suivant"]
        end

        subgraph Editeur["Éditeur & Exécution Python"]
            UC4["UC4 : Écrire code (coloration, Tab, raccourcis)"]
            UC5["UC5 : Exécuter code (stdout / stderr traduit)"]
            UC6["UC6 : Stopper boucle infinie (Timeout 3s)"]
        end

        subgraph Eval["Évaluation & Validation"]
            UC7["UC7 : Résoudre défi (tests unitaires cachés)"]
            UC8["UC8 : Passer QCM fin de chapitre"]
        end

        subgraph Gamif["Gamification & Profil"]
            UC9["UC9 : Consulter Dashboard (%, streaks, badges)"]
            UC10["UC10 : Préférences (Mode sombre, police)"]
            UC11["UC11 : Synchroniser progression Cloud"]
        end
    end

    Student --> UC1
    Student --> UC2
    Student --> UC4
    Student --> UC5
    Student --> UC7
    Student --> UC8
    Student --> UC9
    Student --> UC10

    UC1 -.->|include| UC2
    UC5 -.->|include| UC4
    UC6 -.->|"extend [t > 3s]"| UC5
    UC7 -.->|include| UC5
    UC3 -.->|"extend [défi réussi]"| UC7
    UC3 -.->|"extend [QCM >= 70%]"| UC8
    UC11 -.->|"extend [réseau actif]"| UC9

    UC5 --> Chaquopy
    UC7 --> Chaquopy
    UC11 --> Cloud
```

## Matrice des Acteurs et Cas d'Utilisation Critiques

| ID | Cas d'utilisation | Priorité | Mode Hors-Ligne | Critère d'acceptation principal |
| :--- | :--- | :---: | :---: | :--- |
| **UC2** | Lire une leçon structurée | Haute | Oui | Affichage instantané depuis Room avec blocs de code formatés |
| **UC4** | Éditer du code sur mobile | Haute | Oui | Indentation auto (4 espaces), numéros de lignes, barre `: ( ) Tab` |
| **UC5 / UC6** | Exécuter & gérer Timeout | Critique | Oui | Retour `stdout` / erreur traduite en < 150ms ; arrêt garanti à 3s |
| **UC7** | Valider par tests cachés | Critique | Oui | Exécution isolée des assertions cachées + feedback cas par cas |
| **UC9** | Suivi streaks & badges | Moyenne | Oui | Calcul local du streak journalier et attribution automatique des badges |
