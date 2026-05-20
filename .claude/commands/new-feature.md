# /new-feature — Nouvelle feature guidée

Implémente une feature pas à pas en respectant l'architecture et les conventions du projet.

## Utilisation

```
/new-feature <description courte>
/new-feature "Authentification OAuth2 avec Google"
/new-feature "Export des données utilisateur au format CSV"
```

## Différence avec /spec-to-code

- `/spec-to-code` : part d'un fichier de spec formel (recommandé pour les features complexes)
- `/new-feature` : part d'une description inline (features simples à moyennes)

---

## Étapes

### 1 — Clarification (si nécessaire)

Si la description est ambiguë, poser **au maximum 3 questions** avant de commencer :
- Quel est le comportement exact attendu ?
- Qui peut déclencher cette action (tous les utilisateurs ? admins seulement ?) ?
- Y a-t-il des contraintes de performance ou de compatibilité ?

Ne pas poser de questions évidentes. Ne pas demander ce qui peut être inféré du contexte existant.

### 2 — Lire le contexte

Identifier et lire les fichiers les plus proches de la feature demandée :
- Les fichiers du même domaine fonctionnel
- `docs/CONVENTIONS.md` pour les patterns à reproduire
- `docs/DESIGN.md` pour l'architecture existante

### 3 — Plan (toujours présenter avant de coder)

```
Fichiers à créer    :
Fichiers à modifier :
Migration DB        : oui / non
Nouveaux endpoints  : oui / non
Dépendances         : aucune / [liste]
Effort estimé       : petit / moyen / grand
```

### 4 — Implémenter

Dans l'ordre :
1. Données (modèles, migrations si besoin)
2. Logique métier (services)
3. Interface (routes / composants)
4. Tests

### 5 — Checklist finale

- [ ] Secrets : aucune valeur en dur
- [ ] Tests : cas nominal + erreurs + edge cases
- [ ] Types : schémas d'entrée/sortie typés
- [ ] Doc : API.md et ROADMAP.md à jour
