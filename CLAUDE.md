# CLAUDE.md — Project Constitution

> This file is read by Claude Code at every session. It defines non-negotiable rules,
> the tech stack, and conventions.
>
> **How to use this template**: fill in the `[TO ADAPT]` sections before starting.  
> The rest (security rules, TDD, doc rules) applies as-is to any project.
>
> 🇫🇷 *La version française de ce fichier suit la version anglaise.*

---

## Project

**[TO ADAPT]** Describe your project in 2–3 sentences:
- What problem does it solve?
- For whom?
- What is the main constraint (performance, security, scalability, UX)?

**Example (filled in):**
> Self-hosted task management API for engineering teams who want a private, on-premise alternative to Linear/Jira.
> Teams connect via a standard REST API. Main constraints: **response latency < 200ms p95** and **data never leaves the customer's infrastructure**.

---

## Tech stack

**[TO ADAPT]** List your actual stack:

```
Backend  : FastAPI (Python 3.12) + SQLAlchemy (async) + Alembic
Frontend : React 18 + TypeScript + Vite + Tailwind CSS
Database : PostgreSQL 16
Cache    : Redis 7
Infra    : Docker Compose (local) / Kubernetes (prod)
CI/CD    : GitHub Actions
Tests    : pytest + pytest-asyncio (backend) / Vitest + React Testing Library (frontend)
```

---

## Critical rules — never negotiated

These rules apply to **every line of generated code**.

### Security
- **No hardcoded secrets** in code. Always via environment variables or a secrets manager.
- **No `os.environ.get("KEY", "fallback_secret")`** — required secrets must fail-fast if absent.
- Validate all user input at the system boundary (not internally).
- SQL: always parameterized queries, never string concatenation.

### Architecture
**[TO ADAPT]** Adapt to your stack. Example for a REST API:
- **Routers/Controllers**: orchestration only (validation, service call, HTTP response format)
- **Business logic** → `services/`
- **Complex data access** (> 3 queries) → `repositories/`
- Never return a raw ORM/DB object without a typed output schema

### Tests
- **Mandatory TDD**: tests are written with the feature, not after.
- Minimum coverage: **≥ 85%** on new code.
- Always test: happy path, error cases, access control, edge cases.
- **No database mocking** unless absolutely impossible — integration tests on a real test DB catch more bugs.

### Documentation
- Every shipped feature = docs updated. Not "I'll do it later".
- `docs/API.md`: updated for every endpoint added/modified.
- `docs/DESIGN.md`: updated if the architecture changes.
- `docs/ROADMAP.md`: check off completed items.
- `docs/DECISIONS.md`: document every non-obvious decision (why, not what).

### Database migrations
**[TO ADAPT if applicable]**
- Auto `create_all()` / `sync()` / `migrate()` **forbidden in production**.
- Manual, versioned migrations only (Alembic, Flyway, Liquibase...).
- Every new field = new migration. Verify consistency before push.

### Frontend / UI
**[TO ADAPT if applicable]**
- **Internationalisation (i18n)**: all visible text goes through the i18n system. No hardcoded strings.
- **Accessibility**: `aria-label` attributes on interactive elements with no visible text.
- **No `window.confirm()`** or `alert()` — use custom modals.

---

## Quick commands

**[TO ADAPT]** Replace with your actual commands:

```bash
# Local start
docker compose up --build

# Backend tests
cd backend && pytest -v --cov=app --cov-fail-under=85

# Frontend tests
cd frontend && npm run test -- --coverage

# Linting
cd backend && ruff check . && cd ../frontend && npm run lint

# Type check
cd backend && mypy app/ && cd ../frontend && npx tsc --noEmit

# Build
docker build -t app-backend ./backend && docker build -t app-frontend ./frontend
```

---

## Folder structure

**[TO ADAPT]** Describe your actual structure so Claude knows where to look:

```
backend/
  app/
    routers/        ← HTTP endpoints (orchestration only)
    services/       ← Business logic
    models/         ← DB models (SQLAlchemy)
    schemas/        ← Input/output validation (Pydantic)
    repositories/   ← Complex DB queries (> 3 queries)
  tests/
    unit/
    integration/    ← Tests against a real test DB
  alembic/          ← Database migrations
  requirements.txt
  requirements-test.txt

frontend/
  src/
    features/             ← 1 folder = 1 business domain
      auth/
        components/       ← Components specific to this domain
        pages/            ← Pages/routes for this domain
        services/         ← API calls for this domain
        hooks/            ← React hooks for this domain
        store/            ← Local state (Zustand / Redux slice)
        types.ts          ← TS types for this domain
      dashboard/
      tasks/
      projects/
    shared/               ← Everything reused across features
      ui/                 ← Generic components (Button, Modal, Input…)
      utils/              ← Pure utility functions
      api/                ← Base HTTP client, interceptors, tokens
      types/              ← Shared global types
    app/                  ← Entry point, root routing, providers

docs/                     ← Documentation (read by Claude at each session)
```

**Feature-based rule**: a module in `features/auth/` cannot import from `features/tasks/`. Cross-feature dependencies must go through `shared/`.

---

## Naming conventions

**[TO ADAPT]** Examples:

- Files: `snake_case.py` (Python) / `kebab-case.ts` / `PascalCase.tsx`
- Variables: `camelCase` (JS/TS) / `snake_case` (Python)
- Commits: `type(scope): description` — types: `feat`, `fix`, `docs`, `refactor`, `test`, `ci`
- Branches: `feat/feature-name`, `fix/bug-description`, `chore/task-name`

---

## Detailed documentation

| File | Content |
|------|---------|
| [`docs/SPEC.md`](docs/SPEC.md) | Spec template — where everything starts |
| [`docs/DESIGN.md`](docs/DESIGN.md) | Architecture, data flows, decisions |
| [`docs/CONVENTIONS.md`](docs/CONVENTIONS.md) | Patterns to reproduce exactly |
| [`docs/DECISIONS.md`](docs/DECISIONS.md) | Why the code is written the way it is |
| [`docs/API.md`](docs/API.md) | Complete endpoint reference |
| [`docs/SECURITY.md`](docs/SECURITY.md) | Secrets, auth, CORS, environment variables |
| [`docs/ROADMAP.md`](docs/ROADMAP.md) | Done, to do, out of scope |

---

---

# CLAUDE.md — Constitution du projet (🇫🇷)

> Ce fichier est lu par Claude Code à chaque session. Il définit les règles non négociables,
> la stack, et les conventions. Remplissez les sections `[À ADAPTER]` avant de démarrer.

---

## Projet

**[À ADAPTER]** Décrivez votre projet en 2-3 phrases :
- Quel problème résout-il ?
- Pour qui ?
- Quelle est la contrainte principale (perf, sécurité, scalabilité, UX) ?

**Exemple (rempli) :**
> API de gestion de tâches self-hosted pour les équipes engineering qui veulent une alternative privée et on-premise à Linear/Jira.
> Les équipes se connectent via une API REST standard. Contraintes principales : **latence < 200ms p95** et **les données ne quittent jamais l'infrastructure client**.

---

## Stack technique

**[À ADAPTER]** Listez votre stack réelle :

```
Backend  : FastAPI (Python 3.12) + SQLAlchemy (async) + Alembic
Frontend : React 18 + TypeScript + Vite + Tailwind CSS
Base de données : PostgreSQL 16
Cache    : Redis 7
Infra    : Docker Compose (local) / Kubernetes (prod)
CI/CD    : GitHub Actions
Tests    : pytest + pytest-asyncio (backend) / Vitest + React Testing Library (frontend)
```

---

## Règles critiques — jamais négociées

Ces règles s'appliquent à **chaque ligne de code générée**.

### Sécurité
- **Jamais de secret en dur** dans le code. Toujours via variables d'environnement ou gestionnaire de secrets.
- **Jamais de `os.environ.get("KEY", "fallback_secret")`** — les secrets requis doivent faire fail-fast si absents.
- Valider toutes les entrées utilisateur à la frontière du système (pas en interne).
- SQL : toujours des requêtes paramétrées, jamais de concaténation de chaînes.

### Architecture
**[À ADAPTER]** Adaptez selon votre stack. Exemple pour une API REST :
- **Routers/Controllers** : orchestration uniquement (validation, appel services, format réponse HTTP)
- **Logique métier** → `services/`
- **Accès données complexe** (> 3 requêtes) → `repositories/`
- Jamais retourner un objet ORM/DB brut sans schéma de sortie typé

### Tests
- **TDD obligatoire** : les tests s'écrivent avec la feature, pas après.
- Couverture minimale : **≥ 85%** sur le code nouveau.
- Toujours tester : cas nominal, cas d'erreur, contrôles d'accès, cas limites.
- **Pas de mock de la base de données** sauf si absolument impossible — les tests d'intégration sur base réelle détectent plus de bugs.

### Documentation
- Toute feature livrée = doc à jour. Pas "je le ferai après".
- `docs/API.md` : mis à jour à chaque endpoint ajouté/modifié.
- `docs/DESIGN.md` : mis à jour si l'architecture change.
- `docs/ROADMAP.md` : cocher les items terminés.
- `docs/DECISIONS.md` : documenter toute décision non évidente (pourquoi, pas quoi).

### Migrations de base de données
**[À ADAPTER si applicable]**
- `create_all()` / `sync()` / `migrate()` auto **interdit en production**.
- Migrations manuelles et versionnées uniquement (Alembic, Flyway, Liquibase...).
- Tout nouveau champ = nouvelle migration. Vérifier la cohérence avant push.

### Frontend / UI
**[À ADAPTER si applicable]**
- **Internationalisation (i18n)** : tout texte visible passe par le système i18n. Pas de texte en dur.
- **Accessibilité** : attributs `aria-label` sur les éléments interactifs sans texte visible.
- **Pas de `window.confirm()`** ou `alert()` — utiliser des modals custom.

---

## Commandes rapides

**[À ADAPTER]** Remplacez par vos vraies commandes :

```bash
# Démarrage local
docker compose up --build

# Tests backend
cd backend && pytest -v --cov=app --cov-fail-under=85

# Tests frontend
cd frontend && npm run test -- --coverage

# Linting
cd backend && ruff check . && cd ../frontend && npm run lint

# Vérification des types
cd backend && mypy app/ && cd ../frontend && npx tsc --noEmit

# Build
docker build -t app-backend ./backend && docker build -t app-frontend ./frontend
```

---

## Structure des dossiers

**[À ADAPTER]** Décrivez votre structure réelle pour que Claude sache où chercher :

```
backend/
  app/
    routers/        ← endpoints HTTP (orchestration uniquement)
    services/       ← logique métier
    models/         ← modèles DB (SQLAlchemy)
    schemas/        ← validation entrée/sortie (Pydantic)
    repositories/   ← accès données complexe (> 3 requêtes)
  tests/
    unit/
    integration/    ← tests sur base de données de test réelle
  alembic/          ← migrations de base de données

frontend/
  src/
    features/             ← 1 dossier = 1 domaine métier
      auth/
        components/
        pages/
        services/
        hooks/
        store/
        types.ts
      dashboard/
      tasks/
      projects/
    shared/
      ui/
      utils/
      api/
      types/
    app/

docs/               ← documentation (lue par Claude à chaque session)
```

**Règle feature-based** : un module dans `features/auth/` ne peut pas importer depuis `features/tasks/`. Les dépendances croisées passent obligatoirement par `shared/`.

---

## Conventions de nommage

**[À ADAPTER]**

- Fichiers : `snake_case.py` / `kebab-case.ts` / `PascalCase.tsx`
- Variables : `camelCase` (JS/TS) / `snake_case` (Python)
- Commits : `type(scope): description` — types : `feat`, `fix`, `docs`, `refactor`, `test`, `ci`
- Branches : `feat/nom-feature`, `fix/description-bug`, `chore/tache`

---

## Documentation détaillée

| Fichier | Contenu |
|---------|---------|
| [`docs/SPEC.md`](docs/SPEC.md) | Template de spec — où tout commence |
| [`docs/DESIGN.md`](docs/DESIGN.md) | Architecture, flux de données, décisions |
| [`docs/CONVENTIONS.md`](docs/CONVENTIONS.md) | Patterns à reproduire exactement |
| [`docs/DECISIONS.md`](docs/DECISIONS.md) | Pourquoi le code est écrit comme il est |
| [`docs/API.md`](docs/API.md) | Référence complète des endpoints |
| [`docs/SECURITY.md`](docs/SECURITY.md) | Secrets, auth, CORS, variables d'env |
| [`docs/ROADMAP.md`](docs/ROADMAP.md) | Ce qui est fait, à faire, hors scope |
