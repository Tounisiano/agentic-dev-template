# /incident — Réponse à un incident de production

Protocole structuré pour diagnostiquer, contenir et résoudre un incident. Priorité : réduire l'impact utilisateur d'abord, corriger la cause ensuite.

## Utilisation

```
/incident "description de l'incident"
/incident "API retourne 503 depuis 10 minutes"
/incident "base de données en lecture seule"
/incident "pics de latence à 5s sur tous les endpoints"
```

---

## Niveaux de sévérité

| Niveau | Critère | Temps de réponse cible |
|--------|---------|----------------------|
| P0 — Critique | Service totalement indisponible, perte de données | Immédiat |
| P1 — Majeur | Dégradation sévère, feature principale cassée | < 15 min |
| P2 — Modéré | Dégradation partielle, workaround possible | < 1h |
| P3 — Mineur | Impact limité, pas d'urgence | Prochaine release |

---

## Étapes

### 1 — Évaluer (2 minutes max)

- Quel est l'impact utilisateur ? (% de requêtes en erreur, features touchées)
- Depuis quand ? (comparer avec les derniers déploiements — `git log --oneline -10`)
- Est-ce que ça empire, se stabilise, ou s'améliore ?

Décider le niveau de sévérité. Ne pas traiter un P3 comme un P0.

### 2 — Contenir avant de corriger (P0/P1 uniquement)

Mitigation rapide pour réduire l'impact **pendant** qu'on cherche la cause :

- Rollback du dernier déploiement si le timing correspond
- Désactiver la feature cassée via feature flag si disponible
- Basculer sur une instance de secours
- Page de maintenance si nécessaire

**Contenir ≠ corriger.** Ne pas passer du temps à chercher la cause si les utilisateurs sont bloqués.

### 3 — Diagnostiquer

Collecter les signaux dans cet ordre :

1. **Logs d'erreur** des 30 dernières minutes
2. **Métriques** : CPU, mémoire, latence, taux d'erreur, connexions DB
3. **Derniers déploiements** : code, config, migrations
4. **Changements d'infrastructure** : scaling, certificats, DNS

### 4 — Corriger

Appliquer la correction en utilisant `/debug`. En production :
- Préférer un fix minimal et ciblé plutôt qu'un refactoring complet
- Tester sur staging si le temps le permet
- Déployer et monitorer pendant 10 minutes avant de déclarer résolu

### 5 — Postmortem (dans les 48h suivant la résolution)

Documenter dans `docs/DECISIONS.md` :

```
POSTMORTEM — [YYYY-MM-DD] — [titre court]
──────────────────────────────────────────────────
Sévérité   : P0 / P1 / P2
Durée      : [début] → [résolution] = [durée totale]
Impact     : [% users touchés, features impactées, données perdues ?]

Cause racine : [description technique précise]

Timeline :
  HH:MM — Première alerte / détection
  HH:MM — Diagnostic identifié
  HH:MM — Mitigation appliquée
  HH:MM — Fix déployé
  HH:MM — Incident résolu

Fix appliqué : [commit / PR]

Actions préventives :
  - [ ] [action concrète] — [responsable] — [deadline]
  - [ ] [action concrète] — [responsable] — [deadline]
```

Un postmortem sans action items est un postmortem inutile.
