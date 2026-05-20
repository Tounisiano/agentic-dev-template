# /doc-sync — Synchronisation de la documentation

Met à jour toute la documentation après une feature ou un fix. La doc devient du code.

## Utilisation

```
/doc-sync
/doc-sync "ajout endpoint POST /api/orders"
/doc-sync "refactoring du module d'authentification"
```

Sans argument : analyse le diff depuis le dernier commit et met à jour en conséquence.

---

## Principe

La documentation n'est pas un wiki externe. C'est une source de vérité lue par Claude à chaque session. Une doc à jour = un agent plus précis = moins d'erreurs = moins de dette.

**Règle d'or** : une feature est terminée quand le code ET la doc sont à jour.

---

## Étapes

### 1 — Analyser ce qui a changé

Lire le diff (`git diff HEAD~1` ou le diff fourni) et identifier :
- Nouveaux endpoints / routes
- Nouveaux modèles de données / schémas
- Changements d'architecture
- Décisions prises pendant l'implémentation
- Items de roadmap terminés

### 2 — Mettre à jour chaque document concerné

#### `docs/API.md`
Si un endpoint a été ajouté ou modifié :
- Ajouter/modifier la section correspondante
- Format : méthode, URL, auth requise, body, réponses (200, 4xx, 5xx), exemple

#### `docs/DESIGN.md`
Si l'architecture a changé :
- Mettre à jour les diagrammes de flux (texte/ASCII)
- Mettre à jour les descriptions de composants
- Mettre à jour le modèle de données si des tables/collections ont changé

#### `docs/ROADMAP.md`
Pour chaque item livré :
- `[ ]` → `[x]` avec la date
- Ajouter les nouveaux items découverts pendant l'implémentation

#### `docs/DECISIONS.md`
Si une décision non évidente a été prise :
- Documenter avec le format ADR : contexte, décision, conséquences
- Exemples : "pourquoi ce pattern plutôt qu'un autre", "pourquoi cette dépendance"

#### `docs/SECURITY.md`
Si des changements impactent la sécurité :
- Nouvelles variables d'env sensibles
- Nouveaux endpoints avec auth particulière
- Nouvelles règles CORS ou CSP

### 3 — Vérifier la cohérence

- Les exemples dans `docs/API.md` correspondent au code réel ?
- Les schémas dans `docs/DESIGN.md` reflètent l'architecture actuelle ?
- Les commandes dans `CLAUDE.md` sont toujours valides ?

---

## Ce que ce skill ne fait pas

- Ne modifie pas le code
- Ne réécrit pas entièrement la doc — seulement les sections concernées
- Ne supprime pas d'information historique dans `docs/DECISIONS.md`
