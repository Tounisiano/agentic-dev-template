# /test-gen — Génération de tests

Génère des tests complets pour un fichier ou une fonction existante.

## Utilisation

```
/test-gen <fichier ou endpoint>
/test-gen src/services/payment.service.ts
/test-gen backend/app/routers/users.py
/test-gen "POST /api/orders"
```

---

## Étapes

### 1 — Lire le fichier cible et les patterns de test existants

- Lire le fichier passé en argument
- Trouver les fichiers de tests existants pour comprendre les patterns du projet
- Identifier le framework de test utilisé (pytest, Jest, JUnit, etc.)
- Identifier les fixtures/helpers disponibles

### 2 — Identifier les cas à couvrir

Pour chaque fonction/endpoint/composant :

| Catégorie | Description |
|-----------|-------------|
| ✅ Happy path | Le cas nominal, tout se passe bien |
| ❌ Erreurs métier | Ressource absente, règle métier violée |
| 🔒 Contrôle d'accès | Non authentifié, permissions insuffisantes |
| 🔲 Cas limites | Liste vide, valeurs null/undefined, limites numériques |
| ⚡ Performance | Seulement si la feature a des contraintes temps réel |

### 3 — Générer les tests

Respecter strictement les patterns existants dans le projet (framework, structure, nommage).

**Principes :**
- Tests déterministes — jamais de `Math.random()` ou de dates dynamiques sans mock
- Tests indépendants — chaque test peut s'exécuter seul
- Un test = une assertion principale (les autres peuvent être des vérifications secondaires)
- Noms explicites : `test_create_user_returns_409_when_email_already_exists`

**À éviter :**
- Mocker la base de données si une base in-memory/test est disponible
- Tester les fonctions privées directement
- Dupliquer la logique métier dans les tests

### 4 — Indiquer où ajouter les tests

Préciser :
- Le fichier de test cible (créer ou compléter ?)
- La position dans le fichier (après quelle suite de tests ?)
- La commande pour exécuter uniquement ces tests
