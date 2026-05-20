# Changelog

All notable changes to this template are documented here.

Format: [Keep a Changelog](https://keepachangelog.com/en/1.0.0/)

---

## [Unreleased]

### Added
- Bilingual README (English primary, French in details toggle)
- Bilingual CLAUDE.md with concrete FastAPI + React example
- `validate-template` CI job that always passes on the base template
- Conditional CI jobs (backend/frontend skip gracefully when directories don't exist)
- GitHub recommended settings section in README
- Star CTA and "Use this template" button instructions
- Bilingual issue templates and PR template

---

## [1.0.0] — 2025-05-19

### Added
- `CLAUDE.md` — project constitution template with non-negotiable rules
- 12 slash commands in `.claude/commands/`:
  - `/spec-to-code` — spec to production code
  - `/new-feature` — guided feature development
  - `/refactor` — guided refactoring
  - `/debug` — structured debugging
  - `/test-gen` — test generation
  - `/security-check` — OWASP Top 10 audit
  - `/code-review` — autonomous code review
  - `/pre-push` — pre-push checklist
  - `/db-migration` — safe database migration
  - `/incident` — production incident response
  - `/doc-sync` — documentation sync
  - `/adr` — architecture decision record
- GitHub Actions workflows: `ci.yml`, `security.yml`, `deploy.yml`
- Jenkins pipelines: CI, security, deploy
- Pre-commit hooks: secret detection (gitleaks), quality checks
- Documentation templates: `SPEC.md`, `DESIGN.md`, `CONVENTIONS.md`, `DECISIONS.md`, `API.md`, `SECURITY.md`, `ROADMAP.md`
- `docker-compose.yml` for local development
- `.env.example` with all required variables
- `scripts/setup.sh` and `scripts/generate-secrets.sh`
- MIT License
