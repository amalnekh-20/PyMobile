# Design System Material 3 — PyMobile

## 1. Identité Visuelle & Palette (Light & Dark Mode)

La charte associe la rigueur technique d'un IDE mobile moderne à l'identité visuelle de Python (*Python Blue* & *Python Gold*), avec un contraste conforme aux standards **WCAG AA**.

| Rôle Material 3 | Light Mode | Dark Mode (Défaut Éditeur) | Usage |
| :--- | :---: | :---: | :--- |
| `primary` | `#2B6CB0` | `#63B3ED` | Boutons CTA, onglet actif, barre de progression |
| `onPrimary` | `#FFFFFF` | `#0B1F33` | Texte/icônes sur `primary` |
| `secondary` | `#D69E2E` | `#FFD43B` | Badges XP, streaks, accent Python Gold |
| `background` | `#F8FAFC` | `#0F172A` | Arrière-plan global des écrans |
| `surface` | `#FFFFFF` | `#1E293B` | Cartes de modules, QCM, modales |
| `surfaceVariant` | `#E2E8F0` | `#334155` | Champs secondaires, chips, bordures |
| `onSurface` | `#0F172A` | `#F1F5F9` | Titres et corps de texte |
| `onSurfaceVariant` | `#475569` | `#94A3B8` | Sous-titres, durées, métadonnées |
| `success` | `#16A34A` | `#4ADE80` | Tests réussis, chapitres terminés |
| `error` | `#DC2626` | `#F87171` | Erreurs `stderr`, échecs de tests |
| `warning` | `#D97706` | `#FBBF24` | Alerte Timeout (boucle infinie) |

### Coloration Syntaxique (Éditeur Python)
- **Mots-clés** (`def`, `if`, `elif`, `else`, `for`, `while`, `return`, `class`) : `#C084FC` (Dark) / `#7C3AED` (Light)
- **Chaînes** (`"..."`, `'...'`, `f"..."`) : `#4ADE80` (Dark) / `#15803D` (Light)
- **Nombres & Booléens** : `#FB923C` (Dark) / `#C2410C` (Light)
- **Fonctions intégrées** (`print`, `len`, `range`, `input`) : `#38BDF8` (Dark) / `#0369A1` (Light)
- **Commentaires** (`# ...`) : `#64748B` (italique)

---

## 2. Typographie

| Style | Police | Taille / Interligne | Usage |
| :--- | :--- | :---: | :--- |
| `HeadlineMedium` | Plus Jakarta Sans (Bold) | `24sp / 32sp` | Titres d'écrans, Dashboard |
| `TitleMedium` | Plus Jakarta Sans (SemiBold) | `16sp / 24sp` | Titres de cartes modules & chapitres |
| `BodyLarge` | Inter (Regular) | `15sp / 22sp` | Corps des leçons et énoncés |
| `CodeEditor` | JetBrains Mono (Medium) | `14sp / 21sp` | Éditeur de code, numéros de ligne, console |
| `LabelMedium` | Inter (SemiBold) | `12sp / 16sp` | Badges, pills XP, barre de raccourcis |

---

## 3. Ergonomie Mobile de l'Éditeur (Critère Jury 20 %)

Sur smartphone, la saisie de caractères spéciaux Python sur un clavier virtuel standard est lente et source d'erreurs. PyMobile intègre :
1. **Barre de raccourcis persistante** juste au-dessus du clavier : `Tab (4 espaces)`, `:`, `(`, `)`, `=`, `"`, `'`, `[`, `]`, `_`, `#`.
2. **Zones tactiles minimales** : `48dp × 48dp` pour les actions principales (`Exécuter ▶`, `Valider ✓`, `Effacer`) et `40dp × 44dp` pour les touches de raccourcis horizontales.
3. **Numérotation des lignes fixe** à gauche (`36dp`), défilement synchronisé.
4. **Auto-indentation intelligente** : un retour à la ligne après `:` insère automatiquement +4 espaces (ou conserve le niveau d'indentation courant).
5. **Console repliable (*Bottom Sheet* ou panneau inférieur)** : affiche clairement `stdout`, temps d'exécution (`ms`), et l'encadré pédagogique en français en cas de `stderr` ou de timeout.
