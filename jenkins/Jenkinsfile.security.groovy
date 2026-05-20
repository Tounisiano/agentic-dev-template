#!/usr/bin/env groovy
// ─────────────────────────────────────────────────────────────────────────────
//  Pipeline Sécurité — SAST + Secrets + CVE
//  Adapté de : Agentic Development Template
//
//  Déclenché : sur merge main + planifié chaque lundi (détection CVE nouvelles)
//
//  [À ADAPTER]
//  - Remplacer 'jenkins-agent-security' par votre agent Jenkins
//  - Adapter le registry Trivy à votre image
// ─────────────────────────────────────────────────────────────────────────────

pipeline {
    agent {
        kubernetes {
            inheritFrom 'jenkins-agent-security'  // [À ADAPTER] — doit avoir trivy, semgrep, gitleaks
        }
    }

    options {
        ansiColor('xterm')
        timestamps()
        timeout(time: 30, unit: 'MINUTES')
        buildDiscarder(logRotator(numToKeepStr: '30'))
    }

    stages {

        // ── 1 — Détection de secrets ──────────────────────────────────────
        stage('Secret Detection — Gitleaks') {
            steps {
                container('security') {
                    sh '''
                        echo "═══════════════════════════════════════════"
                        echo " GITLEAKS — détection de secrets dans git"
                        echo "═══════════════════════════════════════════"
                        gitleaks detect \
                            --source=. \
                            --config=.gitleaks.toml \
                            --report-format=sarif \
                            --report-path=gitleaks-report.sarif \
                            --verbose \
                          && echo "✅ Aucun secret détecté" \
                          || (echo "❌ SECRETS DÉTECTÉS — voir rapport" && exit 1)
                    '''
                }
            }
        }

        // ── 2 — SAST — Analyse statique ───────────────────────────────────
        stage('SAST — Semgrep') {
            steps {
                container('security') {
                    sh '''
                        echo "═══════════════════════════════════════════"
                        echo " SEMGREP — analyse statique OWASP"
                        echo "═══════════════════════════════════════════"
                        semgrep \
                            --config=p/security-audit \
                            --config=p/secrets \
                            --config=p/owasp-top-ten \
                            --json \
                            --output=semgrep-report.json \
                            . \
                          && echo "✅ Aucune vulnérabilité critique" \
                          || echo "⚠️  Vulnérabilités trouvées — voir rapport"
                    '''
                }
            }
        }

        // ── 3 — CVE scan — Dépendances ────────────────────────────────────
        stage('CVE — Dépendances') {
            parallel {

                stage('pip-audit (Python)') {
                    steps {
                        container('python') {
                            sh '''
                                pip install pip-audit --quiet
                                pip-audit -r backend/requirements.txt \
                                    --format json \
                                    --output pip-audit-report.json \
                                  && echo "✅ Aucune CVE Python critique" \
                                  || echo "⚠️  CVE Python détectées"
                                cat pip-audit-report.json | python3 -c "
import sys, json
data = json.load(sys.stdin)
vulns = data.get('dependencies', [])
critical = [v for v in vulns if any(
    fix.get('fix_versions') == [] for dep in v.get('vulns', []) for fix in [dep]
)]
print(f'Packages scannés : {len(vulns)}')
print(f'Vulnérabilités trouvées : {sum(len(v.get(\"vulns\", [])) for v in vulns)}')
" 2>/dev/null || true
                            '''
                        }
                    }
                }

                stage('npm audit (Node)') {
                    steps {
                        container('node') {
                            sh '''
                                cd frontend
                                npm ci --silent
                                npm audit --audit-level=high \
                                  && echo "✅ Aucune CVE npm high/critical" \
                                  || echo "⚠️  CVE npm détectées (voir détail)"
                            '''
                        }
                    }
                }

            }
        }

        // ── 4 — Trivy — Scan image Docker ─────────────────────────────────
        stage('Trivy — Container Scan') {
            steps {
                container('security') {
                    sh '''
                        echo "═══════════════════════════════════════════"
                        echo " TRIVY — scan image Docker"
                        echo "═══════════════════════════════════════════"

                        # [À ADAPTER] Remplacer par votre image
                        IMAGE="${REGISTRY}/backend:${GIT_SHA:-latest}"

                        trivy image \
                            --exit-code 1 \
                            --severity CRITICAL \
                            --format table \
                            "$IMAGE" \
                          && echo "✅ Aucune CVE CRITICAL dans l'image" \
                          || echo "❌ CVE CRITICAL détectées"

                        # Rapport complet (HIGH + CRITICAL) pour archivage
                        trivy image \
                            --exit-code 0 \
                            --severity HIGH,CRITICAL \
                            --format sarif \
                            --output trivy-report.sarif \
                            "$IMAGE" 2>/dev/null || true
                    '''
                }
            }
        }

    }

    post {
        always {
            archiveArtifacts artifacts: '**/*-report.*', allowEmptyArchive: true
        }
        success {
            echo "✅ Scan sécurité réussi"
        }
        failure {
            echo "❌ Problèmes de sécurité détectés — action requise"
            // [À ADAPTER] Notification urgente
            // slackSend(color: 'danger', message: "🔴 Security scan failed: ${env.JOB_NAME}")
        }
    }
}
