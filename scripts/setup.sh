#!/usr/bin/env bash
# ─────────────────────────────────────────────────────────────────────────────
#  setup.sh — Setup initial du projet
#  Usage : ./scripts/setup.sh
#  À lancer une fois après avoir forké le template.
# ─────────────────────────────────────────────────────────────────────────────
set -euo pipefail

echo "═══════════════════════════════════════════════════════"
echo " Setup — Agentic Development Template"
echo "═══════════════════════════════════════════════════════"
echo ""

# ── Prérequis ─────────────────────────────────────────────────────────────────
check_command() {
    if ! command -v "$1" &>/dev/null; then
        echo "❌ $1 non trouvé — veuillez l'installer"
        exit 1
    fi
    echo "  ✅ $1 $(${1} --version 2>&1 | head -1)"
}

echo "── Vérification des prérequis ──────────────────────────"
check_command docker
check_command git
check_command node
check_command python3
echo ""

# ── Claude Code ───────────────────────────────────────────────────────────────
echo "── Claude Code ─────────────────────────────────────────"
if command -v claude &>/dev/null; then
    echo "  ✅ Claude Code $(claude --version 2>&1 | head -1)"
else
    echo "  ⚠️  Claude Code non trouvé"
    echo "     Installation : npm install -g @anthropic/claude-code"
    echo "     Documentation : https://claude.ai/code"
fi
echo ""

# ── Génération des secrets ────────────────────────────────────────────────────
echo "── Secrets ─────────────────────────────────────────────"
if [ -f ".env" ]; then
    echo "  ℹ️  .env existant trouvé — non écrasé"
else
    chmod +x scripts/generate-secrets.sh
    ./scripts/generate-secrets.sh --env
fi
echo ""

# ── Dépendances backend ───────────────────────────────────────────────────────
echo "── Backend (Python) ────────────────────────────────────"
if [ -f "backend/requirements.txt" ]; then
    cd backend
    python3 -m venv .venv 2>/dev/null || true
    .venv/bin/pip install -r requirements.txt -r requirements-test.txt -q
    echo "  ✅ Dépendances Python installées"
    cd ..
fi
echo ""

# ── Dépendances frontend ──────────────────────────────────────────────────────
echo "── Frontend (Node.js) ──────────────────────────────────"
if [ -f "frontend/package.json" ]; then
    cd frontend
    npm ci --silent
    echo "  ✅ Dépendances Node installées"
    cd ..
fi
echo ""

# ── Démarrage ─────────────────────────────────────────────────────────────────
echo "═══════════════════════════════════════════════════════"
echo " Setup terminé !"
echo ""
echo "  Démarrer : docker compose up --build"
echo "  Tests    : cd backend && pytest -v"
echo "  IDE      : claude  (puis /spec-to-code docs/SPEC.md)"
echo "═══════════════════════════════════════════════════════"
