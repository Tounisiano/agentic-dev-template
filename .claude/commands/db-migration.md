# /db-migration — Génération de migration sûre

Génère une migration de base de données versionnée et réversible depuis un changement de modèle.

## Utilisation

```
/db-migration "description du changement"
/db-migration "ajout colonne stripe_customer_id sur users"
/db-migration "création table subscriptions"
/db-migration "renommage colonne user_name → display_name sur profiles"
```

## Prérequis

L'outil de migration doit être défini dans `CLAUDE.md` (Alembic, Flyway, Liquibase, Prisma, Drizzle…).
Les modèles doivent être à jour **avant** de générer la migration.

---

## Étapes

### 1 — Analyser le changement

Lire les modèles modifiés et identifier exactement :
- Quelle table est affectée
- Type d'opération : `CREATE TABLE` / `ADD COLUMN` / `ALTER COLUMN` / `DROP` / `RENAME` / `INDEX`
- Des données existantes sont-elles impactées (backfill nécessaire ?)

### 2 — Évaluer le risque en production

| Opération | Risque | Stratégie sûre |
|-----------|--------|----------------|
| `ADD COLUMN NOT NULL` sans DEFAULT | 🔴 Lock table + erreur | Ajouter nullable → backfill → `NOT NULL` |
| `DROP COLUMN` | 🔴 Irréversible | Rendre nullable → déployer le code → DROP |
| `RENAME COLUMN` | 🟠 Casse le code en live | Double-write → migrer les lectures → supprimer l'ancien |
| `ADD INDEX` sur table volumineuse | 🟡 Lock long | `CREATE INDEX CONCURRENTLY` (PostgreSQL) |
| `CREATE TABLE` | 🟢 Aucun | Génération directe |
| `ADD COLUMN nullable` | 🟢 Aucun | Génération directe |

### 3 — Générer le fichier de migration

Nommage : `YYYYMMDDHHMMSS_description_courte` (ex: `20240315143022_add_stripe_id_to_users`)

Le fichier doit toujours contenir :
- `upgrade()` — le changement
- `downgrade()` — l'inverse exact (obligatoire)

### 4 — Vérifier la migration

- [ ] `downgrade()` défini et fonctionnel
- [ ] Les données existantes sont préservées (pas de perte silencieuse)
- [ ] Pas de lock risqué sur une table volumineuse
- [ ] Compatibilité avec un déploiement blue/green (le code peut tourner avec l'ancien ET le nouveau schéma pendant quelques minutes)

### 5 — Checklist avant commit

- [ ] Migration testée sur une copie de la base de développement (`upgrade` puis `downgrade` puis `upgrade`)
- [ ] Aucun `create_all()` / `drop_all()` dans le code applicatif
- [ ] Migration commitée dans le même PR que le code qui en dépend
- [ ] Mentionné dans `/pre-push` lors de la vérification des migrations
