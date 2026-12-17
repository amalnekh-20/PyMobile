# Spécifications des Écrans (Maquettes Figma) — PyMobile

> **Format cible :** Android Compact (`390 × 844 dp`, grille 8dp, marges latérales `16dp`).  
> **Prototype interactif associé :** Ouvrir [prototype/index.html](prototype/index.html) dans un navigateur pour tester tous les écrans en Light & Dark Mode.

---

## Écran 1 — Tableau de Bord (`DashboardScreen`)
- **En-tête** : Salutation personnalisée (`Bonjour, Étudiant`), indicateur statut *Hors-ligne prêt* (pastille verte), toggle rapide Light/Dark Mode.
- **Carte Héro Gamification** :
  - Jauge circulaire d'avancement global (`%` des chapitres complétés).
  - Compteur **Streak** (ex. `🔥 5 jours consécutifs`) et total **XP** (`⭐ 420 XP`).
- **Carte "Reprendre votre parcours"** : Dernier chapitre ouvert avec bouton CTA `Continuer` -> ouvre directement la leçon ou le défi.
- **Aperçu des Modules & Badges récents** : Liste horizontale des derniers badges obtenus.

## Écran 2 — Parcours & Modules (`ModulesScreen` + `ChaptersScreen`)
- **5 Modules thématiques** affichés sous forme de cartes progressives :
  1. *Variables & Types*
  2. *Structures de Contrôle*
  3. *Fonctions & Portée*
  4. *Programmation Orientée Objet*
  5. *Manipulation de Données*
- Chaque module affiche sa barre de progression (`2/4 chapitres`) et ouvre la liste des chapitres avec 3 états visuels distincts :
  - **Terminé** (coche verte)
  - **Débloqué / En cours** (bordure `primary`, bouton `Ouvrir`)
  - **Verrouillé** (cadenas gris, message *"Complétez le chapitre précédent"*).

## Écran 3 — Lecteur de Leçon (`LessonReaderScreen`)
- Barre supérieure : retour, titre du chapitre, indicateur de progression de lecture.
- Contenu Markdown épuré : titres, encadrés *Astuce Python*, blocs de code avec coloration syntaxique et bouton **`Essayer ▶`** pour charger l'exemple directement dans l'éditeur.
- Pied de page fixe : bouton **`Passer au Défi de Code →`**.

## Écran 4 & 5 — Éditeur Python & Défi de Code (`EditorScreen` / `ExerciseScreen`)
- **Zone Énoncé repliable** (en mode Défi) : consigne claire + bouton `Indice` (*Hint*).
- **Zone Éditeur** :
  - Gouttière numérotée à gauche (`1, 2, 3...`).
  - Police monospace `JetBrains Mono` + coloration syntaxique.
  - Indentation automatique sur retour à la ligne après `:`.
- **Barre de raccourcis clavier mobile** (fixée juste au-dessus du clavier / bas d'éditeur) : `Tab` | `:` | `(` | `)` | `=` | `"` | `'` | `[` | `]` | `_`.
- **Barre d'actions** : `Réinitialiser`, `Exécuter ▶`, `Valider ✓` (en mode défi).
- **Console de sortie & Validation** :
  - Onglet `Sortie (stdout)` : texte brut + temps d'exécution en `ms`.
  - Encadré **Erreur traduite** (si `stderr` ou Timeout `> 3s`).
  - Liste des **Tests unitaires** (`Test 1 visible ✓`, `Test 2 caché ✓`, `Test 3 caché ✓`).

## Écran 6 — QCM de Fin de Chapitre (`QuizScreen`)
- Barre de progression (`Question 2/5`).
- Carte énoncé + extrait de code éventuel.
- 4 options cliquables (`A, B, C, D`) avec retour immédiat (vert/rouge) et explication pédagogique après validation.

## Écran 7 — Profil, Badges & Paramètres (`ProfileScreen`)
- Statistiques détaillées (Streak actuel, Record streak, XP total, Défis réussis).
- Grille des **Badges de compétences** (débloqués en couleur, verrouillés en niveaux de gris).
- Paramètres DataStore : Mode sombre, Taille de police éditeur (`12–20 sp`), Indentation automatique, Bouton de synchronisation Cloud manuelle.
