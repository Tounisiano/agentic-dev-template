# Design — Architecture du système

> À remplir avec votre architecture réelle. Ce fichier est lu par Claude Code à chaque session —
> plus il est précis, plus les suggestions de code seront cohérentes avec l'existant.

---

## Vue d'ensemble

```
[À ADAPTER — Insérez un diagramme ASCII ou texte de votre architecture]

Exemple :

┌─────────────┐     HTTPS      ┌──────────────┐     SQL      ┌──────────────┐
│   Frontend  │ ─────────────► │    Backend   │ ──────────►  │  PostgreSQL  │
│  React/Vue  │                │  FastAPI /   │              └──────────────┘
└─────────────┘                │  Node.js /   │
                               │  Spring Boot │     Redis    ┌──────────────┐
                               │              │ ──────────►  │    Cache /   │
                               └──────────────┘              │    Queue     │
                                      │                      └──────────────┘
                                      │ HTTP
                                      ▼
                               ┌──────────────┐
                               │  LLM / API   │
                               │  externe     │
                               └──────────────┘
```

---

## Composants principaux

### [Composant 1 — ex: Backend API]

**Rôle** : [Ce qu'il fait en une phrase]

**Stack** : [Technologies utilisées]

**Structure interne** :
```
[À ADAPTER]
src/
  routes/       ← Points d'entrée HTTP (validation + orchestration)
  services/     ← Logique métier
  repositories/ ← Accès aux données
  models/       ← Modèles de données
  schemas/      ← Validation entrée/sortie
```

**Règles d'architecture** :
- [Règle 1 — ex: les routes n'ont pas de logique métier]
- [Règle 2 — ex: les services ne connaissent pas HTTP]

---

### [Composant 2 — ex: Frontend]

**Rôle** : [Ce qu'il fait en une phrase]

**Stack** : [Technologies utilisées]

**Structure interne** :
```
[À ADAPTER]
src/
  pages/        ← Vues principales
  components/   ← Composants réutilisables
  services/     ← Appels API
  store/        ← État global (si applicable)
  i18n/         ← Traductions (si applicable)
```

---

### [Composant 3 — ex: Base de données]

**Schéma principal** :

```sql
-- [À ADAPTER — décrivez vos tables principales]

TABLE users (
  id          UUID PRIMARY KEY,
  email       VARCHAR UNIQUE NOT NULL,
  created_at  TIMESTAMP NOT NULL DEFAULT NOW()
);

TABLE [autre_table] (
  ...
);
```

**Index importants** :
- `[table].[colonne]` — utilisé pour [requête fréquente]

---

## Flux de données principaux

### [Flux 1 — ex: Authentification]

```
1. Client POST /api/auth/login {email, password}
2. Backend vérifie le hash bcrypt
3. Génère JWT (access: 1h, refresh: 7j)
4. Client stocke dans httpOnly cookie / localStorage
5. Chaque requête suivante : Authorization: Bearer <token>
6. Backend valide la signature + expiration
```

### [Flux 2 — ex: Requête principale]

```
1. [Étape 1]
2. [Étape 2]
3. [Étape 3]
```

---

## Décisions d'architecture transversales

### Authentification et autorisation
[Comment fonctionne l'auth dans votre système — JWT, sessions, OAuth, RBAC...]

### Gestion des erreurs
[Convention de retour d'erreurs — codes HTTP, format JSON, logging...]

### Performances
[Cache utilisé, stratégie de pagination, optimisations importantes...]

### Sécurité
[Voir `docs/SECURITY.md` pour le détail — résumez les choix structurants ici]

---

## Dépendances externes

| Service | Usage | Fallback si indisponible |
|---------|-------|--------------------------|
| [PostgreSQL] | Persistance principale | Fail-fast au démarrage |
| [Redis] | Cache, sessions | [Dégradation gracieuse / erreur] |
| [Service externe] | [Usage] | [Comportement] |

---

## Environnements

| Env | URL | Base de données | Notes |
|-----|-----|-----------------|-------|
| Local | localhost | SQLite / PostgreSQL local | `docker compose up` |
| Staging | staging.monapp.fr | PostgreSQL dédié | Déployé sur PR merge |
| Production | monapp.fr | PostgreSQL RDS/managed | Déployé sur tag |
