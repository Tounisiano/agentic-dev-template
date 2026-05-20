# Spec Driven Development — Template de spécification

> Copiez ce fichier pour chaque nouvelle feature (`docs/specs/nom-feature.md`).
> Une spec complète = un agent plus précis = un code plus juste du premier coup.

---

## Pourquoi écrire une spec avant de coder ?

L'IA génère du code à partir de ce qu'elle comprend. Plus la spec est précise, moins il y a d'allers-retours. Une spec de 30 minutes économise 3 heures de corrections.

---

## Template

```markdown
# Spec — [Nom de la feature]

**Date** : YYYY-MM-DD
**Auteur** : [Votre nom]
**Priorité** : Critique / Haute / Normale / Basse
**Statut** : Brouillon | Validée | En cours | Terminée

---

## Contexte et problème

[Décrivez le problème que cette feature résout.
Qui est impacté ? Quelle est la fréquence du problème ?
Pourquoi maintenant ?]

## Comportement attendu

[Décrivez ce que l'utilisateur/système doit pouvoir faire après la feature.
Utilisez des phrases du type "l'utilisateur peut...", "le système doit...", "quand X alors Y".]

### Exemple concret
[Un cas d'usage complet, étape par étape, du point de vue utilisateur.]

## Ce que ça n'est PAS

[Délimitez explicitement la scope — ce qui sera fait dans une prochaine itération.]

## Contraintes techniques

- **Performance** : [ex: réponse < 200ms au p95, pas de requête N+1]
- **Sécurité** : [ex: authentification requise, chiffrement des données au repos]
- **Compatibilité** : [ex: ne pas casser l'API v1, support IE11 non requis]
- **Scalabilité** : [ex: doit tenir avec 10 000 utilisateurs simultanés]

## Cas limites et erreurs

| Situation | Comportement attendu |
|-----------|---------------------|
| [Input vide/null] | [Message d'erreur explicite, code 400] |
| [Ressource inexistante] | [404 avec message clair] |
| [Utilisateur non autorisé] | [403, pas de fuite d'information] |
| [Service externe indisponible] | [Dégradation gracieuse, message utilisateur] |
| [Concurrence / double soumission] | [Idempotence ou erreur explicite] |

## Critères d'acceptation

- [ ] [Test 1 : vérifiable objectivement]
- [ ] [Test 2 : comportement observable]
- [ ] [Test 3 : cas limite couvert]
- [ ] Tests automatisés couvrant le happy path et les cas d'erreur principaux
- [ ] Documentation API mise à jour (si endpoint modifié)

## Impact sur l'existant

[Quels modules/endpoints/tables sont touchés ?
Y a-t-il un risque de régression sur des fonctionnalités existantes ?]

## Migration de données

[Faut-il une migration de base de données ?
Y a-t-il des données existantes à transformer ?
La migration est-elle réversible ?]

## Questions ouvertes

- [ ] [Question 1 qui nécessite une décision]
- [ ] [Question 2 à clarifier avec le PO/client]
```

---

## Exemple rempli

```markdown
# Spec — Export des conversations en PDF

**Date** : 2024-03-15
**Auteur** : Hassen M.
**Priorité** : Normale
**Statut** : Validée

## Contexte et problème

Les utilisateurs veulent archiver leurs conversations pour les partager
en réunion ou les conserver hors plateforme. Demandé par 12 clients.

## Comportement attendu

L'utilisateur peut exporter n'importe quelle conversation dont il est
propriétaire en PDF en cliquant "Exporter" dans le menu d'une session.
Le PDF doit contenir tous les messages, horodatés, avec le nom du modèle utilisé.

### Exemple concret
1. Utilisateur ouvre la session "Analyse contrat fournisseur"
2. Clique sur "..." → "Exporter en PDF"
3. Téléchargement déclenché : `conversation-2024-03-15.pdf`
4. Le PDF contient tous les échanges, lisibles sans la plateforme

## Ce que ça n'est PAS
- Pas d'export en masse (toutes les conversations d'un coup) — v2
- Pas de partage de lien public — v2
- Pas d'inclusion des pièces jointes/images — v2

## Contraintes techniques
- Performance : génération < 3s pour une conversation de 100 messages
- Sécurité : vérifier que l'utilisateur est propriétaire de la session
- Pas de dépendance à un service externe (génération côté serveur)

## Cas limites
| Situation | Comportement attendu |
|-----------|---------------------|
| Conversation vide | PDF avec message "Aucun message" |
| Session d'un autre utilisateur | 403 |
| Conversation de 1000+ messages | Génération async avec notification |

## Critères d'acceptation
- [ ] GET /api/chat/sessions/{id}/export retourne un PDF valide
- [ ] 403 si l'utilisateur n'est pas propriétaire
- [ ] PDF contient tous les messages dans l'ordre chronologique
- [ ] Temps de génération < 3s pour < 200 messages
```
