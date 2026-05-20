# /refactor — Refactoring guidé

Améliore la qualité interne du code sans changer son comportement observable. Aucune feature ajoutée, aucun bug introduit.

## Utilisation

```
/refactor <fichier ou dossier>
/refactor src/services/user.service.ts
/refactor backend/app/services/
/refactor "la classe OrderService fait trop de choses"
```

---

## Étapes

### 1 — Lire avant de toucher

Lire le code cible et identifier précisément :
- Ce qui fonctionne bien → ne pas toucher
- Les problèmes concrets : duplication, couplage fort, responsabilités mixées, noms obscurs
- Les tests existants → ils doivent **tous passer** après le refactor

Si la couverture de tests est insuffisante : **écrire les tests d'abord**, refactorer ensuite. Un refactor sans tests n'est pas un refactor, c'est un risque.

### 2 — Présenter le plan avant de modifier

```
PLAN DE REFACTORING
────────────────────
Problème identifié : [description précise — pas "le code est mauvais"]
Transformation     : [ce qui va changer concrètement]
Fichiers touchés   : [liste]
Risque             : [ce qui pourrait casser]
Tests impactés     : [liste]
```

Ne jamais modifier sans présenter le plan et attendre confirmation.

### 3 — Refactorer par étapes atomiques

Une transformation à la fois. Vérifier que les tests passent entre chaque étape.

1. Renommer → tests verts ✅
2. Extraire → tests verts ✅
3. Déplacer → tests verts ✅

Ne jamais mélanger plusieurs types de transformations dans un même commit.

### 4 — Patterns courants

| Problème observé | Transformation |
|-----------------|----------------|
| Fonction > 50 lignes | Extract Function |
| Code dupliqué identique | Extract Helper / Shared Utility |
| `if/elif` long sur un type | Strategy / Polymorphisme |
| Dépendance directe sur implémentation | Extract Interface / Injection |
| Classe avec > 3 responsabilités | Extract Class |
| Noms obscurs (`data`, `tmp`, `res`) | Rename |
| Paramètres primitifs groupés | Introduce Parameter Object |

### 5 — Règles non négociables

- Les tests passent avant ET après — c'est la définition d'un refactoring
- Pas d'ajout de fonctionnalité, même si c'est tentant
- Pas de changement d'interface publique sans discussion explicite
- Respecter les patterns de `docs/CONVENTIONS.md`

### 6 — Checklist finale

- [ ] Tous les tests passent
- [ ] Comportement observable identique (même inputs → mêmes outputs)
- [ ] Conventions de `docs/CONVENTIONS.md` respectées
- [ ] Aucun `TODO`/`FIXME` laissé sans issue créée
- [ ] Diff lisible — chaque commit fait une seule chose
