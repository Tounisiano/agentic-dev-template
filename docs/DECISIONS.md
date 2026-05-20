# Decisions — Architecture Decision Records (ADR)

> Chaque décision non évidente est documentée ici avec son contexte et ses alternatives.
> Utilisez `/adr "votre décision"` pour générer un ADR automatiquement.
> Le but : comprendre POURQUOI le code est écrit comme il est, 6 mois plus tard.

---

## Format ADR

```
## ADR-XXX — Titre court

**Date** : YYYY-MM-DD
**Statut** : Acceptée | En discussion | Remplacée par ADR-YYY

### Contexte
[Pourquoi cette décision était nécessaire]

### Options considérées
1. Option retenue
2. Option écartée

### Décision
[Ce qui a été choisi et pourquoi]

### Conséquences
Positives / Négatives / Points de vigilance
```

---

## ADR-001 — [Exemple : JWT stateless plutôt que sessions serveur]

**Date** : [À remplir]
**Statut** : Acceptée

### Contexte
L'application doit supporter plusieurs instances backend (scalabilité horizontale).
Les sessions serveur nécessiteraient un store partagé (Redis sticky sessions).

### Options considérées
1. **JWT stateless** — token signé côté client, validé sans appel DB
2. **Sessions Redis** — session ID côté client, état côté serveur dans Redis
3. **Sessions DB** — session stockée en base de données

### Décision
JWT stateless choisi pour :
- Pas de dépendance à un store de sessions partagé
- Scalabilité horizontale native (n'importe quelle instance peut valider)
- Standard largement adopté, librairies matures

### Conséquences
**Positives** : scalabilité, pas d'infra supplémentaire pour les sessions

**Négatives** : révocation immédiate impossible sans blacklist
(→ mitigation : access token court — 1h, refresh token révocable — 7j)

**Points de vigilance** : ne jamais mettre de données sensibles dans le payload JWT (décodable sans clé)

---

## ADR-002 — [Exemple : PostgreSQL comme seule base de données]

**Date** : [À remplir]
**Statut** : Acceptée

### Contexte
Le projet a besoin de stockage relationnel (users, sessions) ET de recherche vectorielle (RAG).
Deux bases séparées complexifient l'opérationnel (backup, migrations, monitoring).

### Options considérées
1. **PostgreSQL + pgvector** — une seule base, extension vectorielle
2. **PostgreSQL + Qdrant** — deux bases spécialisées
3. **PostgreSQL + Elasticsearch** — pour la recherche full-text + vectorielle

### Décision
PostgreSQL + pgvector : une seule base pour simplifier l'opérationnel.
pgvector couvre les besoins vectoriels jusqu'à ~1M vecteurs.

### Conséquences
**Positives** : un seul système à opérer, transactions ACID entre données relationnelles et vectorielles

**Négatives** : performances vectorielles inférieures à Qdrant à très grande échelle

**Point de vigilance** : si le volume vectoriel dépasse 5M vecteurs, réévaluer Qdrant

---

## [Ajoutez vos ADR ici avec `/adr "description"`]
