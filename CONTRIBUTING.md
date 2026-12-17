# Guide de Contribution & Workflow GitFlow — PyMobile

Ce document définit les règles de gestion de versions et de collaboration adoptées dès le **Sprint 1** afin de garantir un historique Git propre, lisible et conforme aux critères d'évaluation (*Tests, Git & Documentation*).

---

## 1. Stratégie de Branches (GitFlow)

| Branche | Rôle | Base | Fusionnée dans |
| :--- | :--- | :--- | :--- |
| `main` | Code de production / livrables validés de fin de sprint | — | — |
| `develop` | Branche d'intégration des sprints en cours | `main` | `release/*` |
| `feature/<scope>` | Développement d'une fonctionnalité ou d'un lot de conception | `develop` | `develop` (`--no-ff`) |
| `release/<x.y.z>` | Gel fonctionnel et vérification avant clôture d'un sprint | `develop` | `main` et `develop` |
| `hotfix/<scope>` | Correction critique sur une version livrée | `main` | `main` et `develop` |

---

## 2. Convention de Commits (*Conventional Commits*)

Format obligatoire :
```text
<type>(<scope>): <description courte à l'impératif>
```

### Types autorisés
- `feat` : ajout d'une nouvelle fonctionnalité ou d'un livrable applicatif
- `docs` : documentation, diagrammes UML, spécifications
- `design` : maquettes, design system, tokens UI/UX
- `refactor` : restructuration sans changement fonctionnel
- `test` : ajout ou mise à jour de tests unitaires / UI
- `chore` : configuration Gradle, Git, CI, dépendances

### Exemples appliqués à PyMobile
- `chore(git): initialize repository with gitignore and readme`
- `docs(uml): add use case, class, and sequence diagrams`
- `feat(db): define Room SQLite schema v1 and curriculum seed`
- `design(ui): create Material 3 design tokens and interactive prototype`
- `chore(release): tag sprint 1 conception milestone v0.1.0-sprint1`

---

## 3. Règles de Fusion & Qualité
1. Aucun commit direct de fonctionnalité sur `main`.
2. Toujours fusionner les branches `feature/*` avec `--no-ff` pour conserver la traçabilité du graphe GitFlow.
3. Chaque jalon de sprint validé donne lieu à un tag annoté (`v0.1.0-sprint1`, `v0.2.0-sprint2`, etc.).
