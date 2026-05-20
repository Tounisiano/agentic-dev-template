# /debug — Débogage structuré

Analyse et résout un bug de manière systématique : reproduction → isolation → correction → test.

## Utilisation

```
/debug "description du bug"
/debug "500 sur POST /api/orders quand le panier est vide"
/debug "les emails de confirmation ne partent pas en prod"
/debug "TypeError: Cannot read property 'id' of undefined sur UserCard"
```

---

## Étapes

### 1 — Caractériser le symptôme

Avant de toucher au code, répondre à :
- Quand se produit-il ? (toujours / parfois / sous certaines conditions)
- Depuis quand ? (comparer avec les derniers commits — `git log --oneline -20`)
- Quel est le message d'erreur **exact** et la stack trace complète ?
- Comportement attendu vs comportement observé ?

### 2 — Reproduire de manière minimale

Un bug non reproductible est non fixable.

- Identifier les conditions minimales : input, état, environnement
- Écrire un test qui **échoue** → ce test validera le fix

```python
# Ce test doit échouer AVANT le fix, passer APRÈS
def test_order_creation_empty_cart():
    response = client.post("/api/orders", json={"items": []})
    assert response.status_code == 400  # pas 500
```

### 3 — Isoler la cause racine

Remonter la chaîne d'appel jusqu'à la source :

1. Lire la stack trace complète de bas en haut
2. Identifier la ligne où ça explose
3. Remonter couche par couche (UI → Controller → Service → Repository → DB)
4. Appliquer la règle de la cause la plus simple en premier

**Ne pas corriger le symptôme. Corriger la cause.**

Heuristiques utiles :
- Bug apparu après un commit récent → `git bisect` ou lire le diff
- Bug en prod seulement → différence de config, variable d'env manquante, donnée réelle vs test
- Bug intermittent → condition de course, état partagé, timeout

### 4 — Corriger

Avec la cause racine identifiée :

1. Le test qui reproduit le bug échoue ✅ (validation de la reproduction)
2. Modifier le code — correction minimale et ciblée
3. Le test passe ✅
4. Les tests existants passent ✅

### 5 — Documenter si le bug était subtil

- Commentaire dans le code expliquant **pourquoi** cette ligne est nécessaire
- Si edge case récurrent → `docs/DECISIONS.md`
- Si faille de sécurité → `docs/SECURITY.md`

### 6 — Rapport de debug

```
RAPPORT DE DEBUG
────────────────────────────────────
Symptôme     : [description du comportement erroné]
Cause racine : [où et pourquoi ça cassait]
Fix appliqué : [fichier:ligne — ce qui a changé]
Test ajouté  : [nom du test qui couvre le cas]
Prévention   : [comment éviter ce type de bug à l'avenir]
```
