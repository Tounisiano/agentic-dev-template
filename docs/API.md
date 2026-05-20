# API Reference

> Mettez à jour ce fichier à chaque ajout ou modification d'endpoint.
> Utilisez `/doc-sync` pour une mise à jour automatique après une feature.

---

## Conventions générales

**Base URL** : `https://[votre-domaine]/api`

**Authentification** : Bearer token JWT dans le header `Authorization`
```
Authorization: Bearer <access_token>
```

**Format des erreurs** :
```json
{
  "detail": "Message d'erreur lisible",
  "code": "ERROR_CODE_MACHINE_READABLE"  // optionnel
}
```

**Codes HTTP utilisés** :
| Code | Usage |
|------|-------|
| 200 | Succès (GET, PUT) |
| 201 | Ressource créée (POST) |
| 204 | Succès sans contenu (DELETE) |
| 400 | Paramètres invalides |
| 401 | Non authentifié |
| 403 | Non autorisé (authentifié mais pas les droits) |
| 404 | Ressource introuvable |
| 409 | Conflit (doublon) |
| 422 | Validation échouée (corps invalide) |
| 429 | Rate limit dépassé |
| 500 | Erreur serveur |
| 503 | Service temporairement indisponible |

---

## Authentification

### POST /api/auth/login
Authentifie un utilisateur et retourne des tokens JWT.

**Body** :
```json
{
  "email": "user@example.com",
  "password": "motdepasse"
}
```

**Réponse 200** :
```json
{
  "access_token": "eyJ...",
  "refresh_token": "eyJ...",
  "token_type": "bearer",
  "expires_in": 3600
}
```

**Erreurs** :
- `401` — email ou mot de passe incorrect

---

### POST /api/auth/refresh
Renouvelle l'access token avec un refresh token valide.

**Body** :
```json
{ "refresh_token": "eyJ..." }
```

**Réponse 200** :
```json
{ "access_token": "eyJ...", "expires_in": 3600 }
```

---

### POST /api/auth/logout
Invalide le refresh token.

**Auth** : Requise

**Réponse 204** : No content

---

## [À COMPLÉTER — Vos endpoints]

### GET /api/[ressource]
[Description]

**Auth** : Requise / Admin uniquement / Publique

**Query params** :
| Paramètre | Type | Défaut | Description |
|-----------|------|--------|-------------|
| `page` | int | 1 | Numéro de page |
| `limit` | int | 20 | Éléments par page (max 100) |

**Réponse 200** :
```json
{
  "items": [...],
  "total": 42,
  "page": 1,
  "pages": 3
}
```

---

### POST /api/[ressource]
[Description]

**Auth** : Requise

**Body** :
```json
{
  "champ1": "valeur",
  "champ2": 42
}
```

**Réponse 201** :
```json
{
  "id": "uuid",
  "champ1": "valeur",
  "created_at": "2024-01-01T00:00:00Z"
}
```

**Erreurs** :
- `409` — [condition de conflit]
- `422` — champ1 requis

---

## Pagination

Tous les endpoints de liste suivent le même pattern :

```
GET /api/ressource?page=2&limit=20
```

```json
{
  "items": [...],
  "total": 150,
  "page": 2,
  "pages": 8,
  "has_next": true,
  "has_prev": true
}
```

---

## Rate limiting

| Endpoint | Limite |
|----------|--------|
| `POST /api/auth/login` | 10 req/min par IP |
| `POST /api/auth/reset-password` | 5 req/min par IP |
| Endpoints authentifiés | 100 req/min par utilisateur |
| Endpoints admin | 200 req/min par utilisateur |
