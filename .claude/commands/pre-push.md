# /pre-push — Checklist avant push

Vérifie tous les points qui peuvent faire échouer la CI ou introduire une régression en production.

## Utilisation

```
/pre-push
```

---

## Étapes

Lis les fichiers pertinents et réponds à chaque point par **✅ OK**, **⚠️ À vérifier**, ou **❌ Bloquant**.

---

### 1 — Secrets et sécurité

- Y a-t-il des fichiers `.env`, `*.key`, `*.pem`, `*secret*`, `*password*` dans le staging area ?
- Y a-t-il des chaînes ressemblant à des tokens (`sk-`, `ghp_`, `AKIA`, `-----BEGIN`) dans le diff ?
- Les variables d'environnement sensibles ont-elles une valeur par défaut dans le code (`os.environ.get("KEY", "valeur")`) ?
- Appeler `/security-check` sur les fichiers modifiés.

### 2 — Tests

- Y a-t-il du code nouveau sans test correspondant ?
- Les tests existants passent-ils ? (lire les fichiers de test, pas exécuter)
- La couverture des nouvelles fonctions est-elle ≥ 85% ?

### 3 — Migrations de base de données

*[À adapter selon votre ORM/outil de migration]*

- Y a-t-il de nouveaux champs dans les modèles sans migration correspondante ?
- La migration est-elle réversible (down/rollback défini) ?
- Y a-t-il un risque de lock table en production (migration sur table volumineuse) ?

### 4 — Documentation

- Si un endpoint a été modifié → `docs/API.md` est-il à jour ?
- Si l'architecture a changé → `docs/DESIGN.md` est-il à jour ?
- Si une feature est terminée → `docs/ROADMAP.md` coche-t-elle l'item ?
- Si une décision non évidente a été prise → `docs/DECISIONS.md` est-il à jour ?

### 5 — Qualité du code

- Le code respecte-t-il les conventions de `docs/CONVENTIONS.md` ?
- Y a-t-il du code commenté laissé par erreur (`// TODO`, `# FIXME`, `console.log`, `print()`de debug) ?
- Les noms de variables/fonctions sont-ils explicites ?

### 6 — Commits

- Les messages de commit suivent-ils le format `type(scope): description` ?
- Y a-t-il un commit "WIP" ou "fix fix fix" à squasher avant de pousser ?
- La branche est-elle à jour avec `main`/`master` ?

---

## Rapport final

```
| Point           | Statut | Détail |
|-----------------|--------|--------|
| Secrets         |   ✅   |        |
| Tests           |   ✅   |        |
| Migrations      |   N/A  |        |
| Documentation   |   ⚠️   | API.md à mettre à jour |
| Qualité code    |   ✅   |        |
| Commits         |   ✅   |        |
```

**Si tous les points sont ✅** → `git push origin <branche>`

**Si des points sont ❌** → corrections obligatoires avant push.

**Si des points sont ⚠️** → signaler, laisser le développeur décider.
