# /code-review — Review de code autonome

Effectue une review complète du diff actuel ou d'un fichier spécifique.

## Utilisation

```
/code-review
/code-review src/services/payment.service.ts
/code-review "PR #42"
```

Sans argument : review du diff depuis le dernier commit.

---

## Ce qu'une bonne review vérifie

### Correctness — Le code fait-il ce qu'il prétend faire ?
- La logique est-elle correcte pour tous les cas (pas seulement le happy path) ?
- Les cas limites sont-ils gérés (null, vide, overflow, concurrence) ?
- Y a-t-il des race conditions ou des problèmes de concurrence ?
- Les erreurs sont-elles propagées correctement ?

### Sécurité
- Appeler `/security-check` sur les fichiers concernés.

### Performance
- Y a-t-il des requêtes N+1 (boucle avec requête DB à l'intérieur) ?
- Y a-t-il des opérations coûteuses dans des boucles évitables ?
- Les ressources sont-elles libérées correctement (connexions, fichiers, streams) ?

### Lisibilité et maintenabilité
- Les noms sont-ils explicites ? Un futur développeur comprend-il sans commenter ?
- La fonction fait-elle une seule chose ? (principe de responsabilité unique)
- Y a-t-il de la duplication qui devrait être extraite ?
- Les abstractions sont-elles au bon niveau ? (ni trop, ni trop peu)

### Architecture
- Le nouveau code respecte-t-il l'architecture définie dans `docs/DESIGN.md` ?
- La logique est-elle dans la bonne couche (router vs service vs repository) ?
- Les dépendances vont-elles dans le bon sens (pas de dépendance cyclique) ?

### Tests
- Les tests couvrent-ils les cas identifiés dans la review ?
- Les assertions sont-elles significatives (pas juste `assert response is not None`) ?

---

## Format de rapport

```
## Review — [fichiers analysés]

### Problèmes critiques (bloquants)
[Code qui peut planter en prod, faille de sécurité, perte de données]

### Problèmes importants (à corriger avant merge)
[Logique incorrecte, performance significativement dégradée, violation d'architecture]

### Suggestions (non bloquantes)
[Lisibilité, refactoring optionnel, améliorations futures]

### Points positifs
[Ce qui est bien fait — important pour l'apprentissage]

### Verdict
[ ] Approuvé
[ ] Approuvé avec suggestions mineures
[ ] Modifications requises
```
