# /security-check — Audit sécurité

Vérifie les fichiers modifiés contre les vulnérabilités OWASP Top 10 et les règles de sécurité du projet.

## Utilisation

```
/security-check
/security-check src/routes/auth.ts
/security-check backend/app/routers/
```

Sans argument : analyse tous les fichiers modifiés depuis le dernier commit.

---

## Ce que ce skill vérifie

### A01 — Contrôle d'accès
- [ ] Chaque endpoint/action vérifie l'authentification
- [ ] Les rôles/permissions sont vérifiés côté serveur (jamais uniquement côté client)
- [ ] Les IDs dans les URLs sont validés (l'utilisateur A ne peut pas accéder aux ressources de B)
- [ ] Les actions admin sont protégées par un rôle distinct

### A02 — Échecs cryptographiques
- [ ] Aucun secret, mot de passe, clé API en dur dans le code
- [ ] Aucun `os.environ.get("KEY", "valeur_par_defaut_secrete")`
- [ ] Mots de passe hashés avec bcrypt/argon2 (pas MD5, pas SHA1, pas SHA256 seul)
- [ ] Communications chiffrées (HTTPS/TLS) pour tout appel externe
- [ ] Tokens JWT avec expiration

### A03 — Injection
- [ ] Requêtes SQL paramétrées (pas de concaténation de chaînes avec des inputs utilisateur)
- [ ] Pas de `eval()` ou exécution dynamique de code utilisateur
- [ ] Pas de commandes shell construites depuis des inputs utilisateur
- [ ] Validation et sanitisation des inputs aux frontières du système

### A04 — Design non sécurisé
- [ ] Pas de logique de sécurité côté client uniquement
- [ ] Rate limiting sur les endpoints sensibles (auth, reset mot de passe)
- [ ] Pas d'informations sensibles dans les messages d'erreur retournés à l'utilisateur

### A05 — Mauvaise configuration
- [ ] CORS configuré explicitement (pas `*` en production)
- [ ] Headers de sécurité présents (Content-Security-Policy, X-Frame-Options, etc.)
- [ ] Pas de credentials dans les logs
- [ ] Variables d'environnement requises sans valeur par défaut (fail-fast)

### A06 — Composants vulnérables
- [ ] Pas de `TODO: upgrade this later` sur des dépendances avec CVE connues
- [ ] Dépendances avec des CVE critiques signalées

### A07 — Authentification défaillante
- [ ] Sessions invalidées à la déconnexion
- [ ] Pas de tokens sans expiration
- [ ] Pas d'exposition de tokens dans les URLs (query params)

### A08 — Intégrité logicielle
- [ ] Validation des webhooks (signature/secret)
- [ ] Pas de deserialisation d'objets non vérifiés

### A09 — Logs et monitoring
- [ ] Les erreurs sont loguées (pour le monitoring) mais pas exposées à l'utilisateur
- [ ] Pas de données PII dans les logs (emails, mots de passe, tokens)

### A10 — SSRF
- [ ] Les URLs fournies par l'utilisateur sont validées (liste blanche de domaines si possible)
- [ ] Pas de requêtes vers des IPs internes déclenchables par un utilisateur

---

## Format de rapport

```
## Audit sécurité — [date]

### Fichiers analysés
[liste]

### Vulnérabilités trouvées

| Sévérité | Catégorie | Fichier:Ligne | Description |
|----------|-----------|---------------|-------------|
| CRITIQUE | A02 | auth.py:45 | Clé API en dur |
| ÉLEVÉE | A03 | users.py:12 | Concaténation SQL |
| MOYENNE | A01 | orders.py:78 | Pas de vérification de propriété |

### Aucun problème détecté dans
[liste des catégories OK]

### Recommandations
[actions correctives prioritaires]
```
