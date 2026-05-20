# /spec-to-code — Spec Driven Development

Transforme une spec en langage naturel en code complet : architecture, implémentation, tests, et documentation.

## Utilisation

```
/spec-to-code <chemin-vers-spec>
/spec-to-code docs/SPEC.md
/spec-to-code docs/specs/feature-paiement.md
```

## Ce que ce skill fait

C'est le point d'entrée du **Spec Driven Development**. Il lit la spec, comprend le contexte existant, propose une architecture, génère le code, et s'assure que tout est testé et documenté.

---

## Étapes

### 1 — Lire et comprendre la spec

Lis le fichier de spec passé en argument. Extrais :
- **Quoi** : le comportement attendu
- **Pourquoi** : le besoin métier
- **Contraintes** : performance, sécurité, compatibilité
- **Cas limites** : ce qui peut mal tourner

### 2 — Lire le contexte existant

Avant de générer quoi que ce soit, lire :
- `CLAUDE.md` — les règles du projet (déjà lu)
- `docs/DESIGN.md` — l'architecture existante
- `docs/CONVENTIONS.md` — les patterns à reproduire
- Les fichiers existants les plus proches de ce que la spec demande

**Ne jamais générer du code sans avoir lu le contexte.** Un code qui ne respecte pas les patterns existants crée de la dette.

### 3 — Proposer l'architecture

Avant de coder, présenter :

```
PLAN D'IMPLÉMENTATION
─────────────────────
Fichiers à créer    : [liste]
Fichiers à modifier : [liste]
Dépendances nouvelles : [oui/non — lesquelles]
Migration DB requise  : [oui/non]
Impact sur l'API      : [nouveaux endpoints / modifications]
Risques identifiés    : [liste]

Approche retenue : [explication courte]
Alternative écartée : [si pertinent — pourquoi]
```

**Attendre la validation avant de coder.** Si le plan n'est pas approuvé, l'ajuster.

### 4 — Implémenter dans l'ordre

1. **Modèles/Schémas de données** — la fondation
2. **Logique métier** (services/domaine) — le cœur
3. **Interface** (routes HTTP / UI / CLI) — l'exposition
4. **Tests** — en parallèle, pas après

Respecter strictement les patterns de `docs/CONVENTIONS.md`.

### 5 — Générer les tests

Pour chaque composant créé :
- ✅ Cas nominal (happy path)
- ❌ Cas d'erreur (inputs invalides, ressources absentes)
- 🔒 Contrôles d'accès (si applicable)
- 🔲 Cas limites (liste vide, valeurs nulles, concurrence)

Les tests s'écrivent **dans le même commit** que le code, jamais après.

### 6 — Vérifier les règles CLAUDE.md

Avant de présenter le résultat, vérifier :
- [ ] Aucun secret en dur
- [ ] Aucune valeur `os.environ.get("KEY", "fallback")` sur des secrets
- [ ] Schéma de sortie typé (pas de retour d'objet DB brut)
- [ ] Validation des entrées aux frontières
- [ ] Requêtes SQL paramétrées (si applicable)
- [ ] Couverture de tests ≥ 85%

### 7 — Mettre à jour la documentation

Après l'implémentation :
- `docs/API.md` — si un endpoint a été ajouté/modifié
- `docs/DESIGN.md` — si l'architecture a évolué
- `docs/ROADMAP.md` — cocher l'item correspondant
- `docs/DECISIONS.md` — documenter les choix non évidents

---

## Format de réponse attendu

```
## Compréhension de la spec
[Ce que j'ai compris — confirmer avant de continuer]

## Plan d'implémentation
[Tableau fichiers / actions]

## Implémentation
[Code généré fichier par fichier]

## Tests générés
[Tests correspondants]

## Documentation mise à jour
[Sections de doc modifiées]

## Points d'attention
[Ce qui nécessite une décision humaine ou une vérification manuelle]
```
