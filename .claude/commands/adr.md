# /adr — Architecture Decision Record

Documente une décision d'architecture dans `docs/DECISIONS.md`.

## Utilisation

```
/adr "Pourquoi Redis plutôt que Memcached pour le cache de session"
/adr "Choix de JWT stateless vs sessions serveur"
/adr "Abandon de GraphQL pour REST"
```

---

## Principe

Les décisions d'architecture prises aujourd'hui seront incompréhensibles dans 6 mois sans contexte.
Un ADR répond à **pourquoi**, pas à **quoi**. Le code dit déjà quoi.

---

## Format d'un ADR

```markdown
## ADR-XXX — [Titre court de la décision]

**Date** : YYYY-MM-DD
**Statut** : Acceptée | En discussion | Remplacée par ADR-YYY

### Contexte
[Quel problème avons-nous cherché à résoudre ? Quelles contraintes existaient ?
Pourquoi cette décision était nécessaire maintenant ?]

### Options considérées
1. **[Option retenue]** — [description courte]
2. **[Option écartée 1]** — [description courte]
3. **[Option écartée 2]** — [description courte]

### Décision
[Option retenue] a été choisie parce que :
- [Raison 1]
- [Raison 2]

### Conséquences
**Positives :**
- [Ce que ça apporte]

**Négatives / compromis :**
- [Ce qu'on sacrifie ou complique]

**Points de vigilance :**
- [Ce qu'il faudra surveiller]
```

---

## Étapes

1. Lire `docs/DECISIONS.md` pour trouver le prochain numéro d'ADR
2. Générer l'ADR avec le format ci-dessus basé sur la décision passée en argument
3. Ajouter l'ADR à la fin de `docs/DECISIONS.md`
4. Mentionner l'ADR dans un commentaire dans le code si c'est un choix d'implémentation non évident
