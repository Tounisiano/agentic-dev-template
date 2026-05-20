#!/usr/bin/env bash
# ─────────────────────────────────────────────────────────────────────────────
#  generate-secrets.sh — Génération des secrets du projet
#  Usage : ./scripts/generate-secrets.sh [--env] [--k8s] [--docker-compose]
#
#  --env             Génère un fichier .env
#  --k8s             Génère k8s/secret-generated.yaml (à appliquer puis supprimer)
#  --docker-compose  Génère .env pour docker compose
#  (sans argument)   Affiche les secrets générés dans le terminal
# ─────────────────────────────────────────────────────────────────────────────
set -euo pipefail

# ── Génération des valeurs ────────────────────────────────────────────────────
DB_PASSWORD=$(openssl rand -base64 32 | tr -d '/+=' | head -c 32)
REDIS_PASSWORD=$(openssl rand -base64 24 | tr -d '/+=' | head -c 24)
JWT_SECRET=$(openssl rand -hex 32)
ENCRYPTION_KEY=$(openssl rand -hex 32)
# [À ADAPTER] Ajoutez vos autres secrets ici
# SMTP_PASSWORD=$(openssl rand -base64 16)
# WEBHOOK_SECRET=$(openssl rand -hex 20)

# ── Affichage ────────────────────────────────────────────────────────────────
echo "═══════════════════════════════════════════════════════"
echo " Secrets générés — $(date '+%Y-%m-%dT%H:%M:%SZ')"
echo "═══════════════════════════════════════════════════════"
echo ""
echo "  DB_PASSWORD     : $DB_PASSWORD"
echo "  REDIS_PASSWORD  : $REDIS_PASSWORD"
echo "  JWT_SECRET      : $JWT_SECRET"
echo "  ENCRYPTION_KEY  : $ENCRYPTION_KEY"
echo ""

# ── Option --env : fichier .env ───────────────────────────────────────────────
if [[ "${1:-}" == "--env" || "${1:-}" == "--docker-compose" ]]; then
    TARGET="${PWD}/.env"
    cat > "$TARGET" << EOF
# Généré le $(date '+%Y-%m-%dT%H:%M:%SZ') — NE PAS COMMITER
# [À ADAPTER] Complétez avec vos variables spécifiques

# PostgreSQL
POSTGRES_DB=appdb
POSTGRES_USER=app
POSTGRES_PASSWORD=${DB_PASSWORD}

# Redis
REDIS_PASSWORD=${REDIS_PASSWORD}

# JWT (minimum 32 caractères)
SECRET_KEY=${JWT_SECRET}

# Chiffrement at-rest (32 bytes hex)
ENCRYPTION_KEY=${ENCRYPTION_KEY}

# [À ADAPTER] Autres variables
# SMTP_HOST=
# SMTP_PORT=587
# SMTP_USER=
# SMTP_PASSWORD=
EOF

    # .env ne doit JAMAIS être commité
    if ! grep -q "^\.env$" .gitignore 2>/dev/null; then
        echo ".env" >> .gitignore
        echo "⚠️  .env ajouté au .gitignore"
    fi

    echo "✅ .env généré : $TARGET"
fi

# ── Option --k8s : Secret Kubernetes ─────────────────────────────────────────
if [[ "${1:-}" == "--k8s" ]]; then
    TARGET="${PWD}/k8s/secret-generated.yaml"
    cat > "$TARGET" << EOF
# Généré le $(date '+%Y-%m-%dT%H:%M:%SZ')
# APPLIQUER puis SUPPRIMER IMMÉDIATEMENT :
#   kubectl apply -f k8s/secret-generated.yaml
#   rm k8s/secret-generated.yaml
apiVersion: v1
kind: Secret
metadata:
  name: monapp-secrets    # [À ADAPTER]
  namespace: production   # [À ADAPTER]
type: Opaque
stringData:
  db-password: "${DB_PASSWORD}"
  redis-password: "${REDIS_PASSWORD}"
  jwt-secret: "${JWT_SECRET}"
  encryption-key: "${ENCRYPTION_KEY}"
EOF

    echo "✅ Secret K8s généré : $TARGET"
    echo ""
    echo "  Appliquer et supprimer immédiatement :"
    echo "  kubectl apply -f k8s/secret-generated.yaml && rm k8s/secret-generated.yaml"
fi

echo "═══════════════════════════════════════════════════════"
echo " ⚠️  Ne partagez jamais ces valeurs — stockez-les dans"
echo "     un gestionnaire de secrets (Vault, AWS SM...)"
echo "═══════════════════════════════════════════════════════"
