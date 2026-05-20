# Roadmap

> Ce fichier est la source de vérité du projet. Cochez les items avec `/doc-sync` après chaque livraison.
> Hors scope = décision délibérée, pas un oubli.

---

## Statut actuel

**Version** : 0.1.0
**Phase** : [Initialisation / MVP / Production / Croissance]
**Dernière mise à jour** : [date]

---

## Phase 1 — Fondations [En cours]

### Infrastructure
- [ ] Environnement local Docker Compose
- [ ] Pipeline CI (lint + tests + build)
- [ ] Pipeline CD (déploiement automatique sur merge)
- [ ] Scan sécurité automatisé (SAST + dépendances)
- [ ] Monitoring basique (uptime + erreurs)

### Backend
- [ ] Setup projet + structure clean architecture
- [ ] Base de données + migrations
- [ ] Authentification (register, login, JWT, logout)
- [ ] Modèle de données principal
- [ ] Endpoints CRUD de base
- [ ] Tests — couverture ≥ 80%

### Frontend
- [ ] Setup projet + routing
- [ ] Authentification (login, logout, refresh token)
- [ ] Page principale
- [ ] Composants de base (boutons, inputs, modals, toasts)

---

## Phase 2 — MVP [À faire]

### Fonctionnalités core
- [ ] [Feature principale 1]
- [ ] [Feature principale 2]
- [ ] [Feature principale 3]

### Qualité
- [ ] Couverture de tests ≥ 85%
- [ ] Accessibilité WCAG AA
- [ ] Performance : LCP < 2.5s, TTI < 3.5s
- [ ] Internationalisation (FR + EN minimum)

---

## Phase 3 — Production [Futur]

- [ ] [Feature avancée 1]
- [ ] [Feature avancée 2]
- [ ] Monitoring avancé (métriques business)
- [ ] Alerting (PagerDuty / OpsGenie)
- [ ] Backup automatisé + test de restauration

---

## Hors scope (délibérément)

Ces items ne seront pas traités dans les phases planifiées :

| Item | Raison |
|------|--------|
| [Feature X] | [Complexité disproportionnée vs valeur ajoutée] |
| [Feature Y] | [Hors cible utilisateur] |
| [Feature Z] | [Dépendance externe non maîtrisée] |

---

## Backlog non priorisé

> Ideas à évaluer — pas de commitment de livraison.

- [ ] [Idée 1]
- [ ] [Idée 2]

---

## Historique des livraisons

| Version | Date | Changements majeurs |
|---------|------|---------------------|
| 0.1.0 | [date] | Setup initial, authentification |
