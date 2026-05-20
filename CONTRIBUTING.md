# Contributing

This template evolves with real-world feedback from the field. Issues and PRs are welcome.

**[🇫🇷 Version française](#-contribuer)**

---

## Using the template for your project

Click **"Use this template"** on the GitHub page, or:

```bash
git clone https://github.com/Tounisiano/agentic-dev-template.git my-project
cd my-project
rm -rf .git && git init && git add . && git commit -m "chore: init from agentic-dev-template"
```

Then fill in the `[TO ADAPT]` sections in:
- `CLAUDE.md` — your project, your stack, your specific rules
- `docker-compose.yml` — your services
- `.env.example` — your environment variables

---

## Contributing to the template itself

### What we accept

- New slash commands (`.claude/commands/`) covering common workflows
- CI/CD improvements (GitHub Actions / Jenkins)
- New patterns in `docs/CONVENTIONS.md`
- Bug fixes in scripts
- Documentation improvements (including translations)

### What we don't accept

- Dependencies on a specific framework or language — the template must remain stack-agnostic
- Overly specialized slash commands (they belong in your fork)
- Changes that break the existing structure without a clear migration path

### Process

1. **Open an issue** before starting a significant change — alignment before code
2. Fork the repo and create a branch `feat/my-contribution`
3. Verify the template works out-of-the-box after your changes
4. Open a PR with a clear description of what changes and why

### Commit convention

```
type(scope): short description
```

Types: `feat`, `fix`, `docs`, `refactor`, `ci`, `chore`

Examples:
```
feat(commands): add /performance-check for profiling workflows
fix(ci): correct coverage check on frontend
docs(conventions): add feature-based architecture patterns
```

---

## Questions

Open an issue with the label `question`.

---

---

## 🇫🇷 Contribuer

Ce template évolue avec les retours terrain. Issues et PRs bienvenues.

---

### Utiliser le template pour votre projet

Cliquer sur **"Use this template"** sur la page GitHub, ou :

```bash
git clone https://github.com/Tounisiano/agentic-dev-template.git mon-projet
cd mon-projet
rm -rf .git && git init && git add . && git commit -m "chore: init from agentic-dev-template"
```

Ensuite, remplissez les sections `[À ADAPTER]` dans :
- `CLAUDE.md` — votre projet, votre stack, vos règles spécifiques
- `docker-compose.yml` — vos services
- `.env.example` — vos variables d'environnement

---

### Contribuer au template lui-même

**Ce qu'on accepte**

- Nouvelles slash commands (`.claude/commands/`) couvrant des workflows courants
- Améliorations des workflows CI/CD
- Nouveaux patterns dans `docs/CONVENTIONS.md`
- Corrections de bugs dans les scripts
- Améliorations de la documentation (y compris traductions)

**Ce qu'on n'accepte pas**

- Dépendances à un framework ou langage spécifique — le template est agnostique
- Slash commands trop spécialisées (elles ont leur place dans votre fork)
- Changements qui cassent la structure existante sans migration claire

**Process**

1. **Ouvrir une issue** avant de commencer un changement significatif
2. Forker le repo et créer une branche `feat/ma-contribution`
3. Vérifier que le template fonctionne out-of-the-box après vos modifications
4. Ouvrir une PR avec une description claire de ce qui change et pourquoi

**Convention de commits**

```
type(scope): description courte
```

Types : `feat`, `fix`, `docs`, `refactor`, `ci`, `chore`

Exemples :
```
feat(commands): ajout /performance-check pour le profiling
fix(ci): correction du check de coverage sur le frontend
docs(conventions): ajout patterns architecture feature-based
```

---

### Questions

Ouvrir une issue avec le label `question`.
