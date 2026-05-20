#!/usr/bin/env groovy
// ─────────────────────────────────────────────────────────────────────────────
//  Pipeline Déploiement — Staging & Production
//  Adapté de : Agentic Development Template
//
//  Prérequis :
//  - Agent Jenkins avec kubectl + helm
//  - Secret Jenkins 'kubeconfig-staging' et 'kubeconfig-prod'
//  - Registry Docker configuré
//
//  [À ADAPTER]
//  - DEPLOY_HOSTNAME, NS, REGISTRY
//  - Noms des secrets Jenkins
//  - Helm values si vous utilisez Helm
//  - Commande de migration si ce n'est pas Alembic
// ─────────────────────────────────────────────────────────────────────────────

pipeline {
    agent {
        kubernetes {
            inheritFrom 'jenkins-agent-kubectl'  // [À ADAPTER]
        }
    }

    parameters {
        choice(
            name: 'TARGET_ENV',
            choices: ['staging', 'production'],
            description: 'Environnement cible'
        )
        string(
            name: 'IMAGE_TAG',
            defaultValue: 'latest',
            description: 'Tag Docker à déployer (SHA ou version)'
        )
        booleanParam(
            name: 'RUN_MIGRATIONS',
            defaultValue: true,
            description: 'Exécuter les migrations de base de données'
        )
        booleanParam(
            name: 'SKIP_SMOKE_TEST',
            defaultValue: false,
            description: '[DANGER] Passer le smoke test (débogage uniquement)'
        )
    }

    environment {
        TARGET_ENV = "${params.TARGET_ENV}"
        IMAGE_TAG  = "${params.IMAGE_TAG}"
        // [À ADAPTER]
        NS         = "${params.TARGET_ENV}"
        REGISTRY   = "registry.monentreprise.fr/monapp"
        HOSTNAME   = "${params.TARGET_ENV == 'production' ? 'monapp.fr' : 'staging.monapp.fr'}"
    }

    options {
        ansiColor('xterm')
        timestamps()
        timeout(time: 15, unit: 'MINUTES')
        buildDiscarder(logRotator(numToKeepStr: '30'))
        // Un seul déploiement à la fois par environnement
        lock(resource: "deploy-${params.TARGET_ENV}")
    }

    stages {

        // ── 1 — Vérification pré-déploiement ─────────────────────────────
        stage('Pré-déploiement') {
            steps {
                container('kubectl') {
                    sh '''
                        echo "═══════════════════════════════════════════"
                        echo " DÉPLOIEMENT — $TARGET_ENV | Tag: $IMAGE_TAG"
                        echo "═══════════════════════════════════════════"

                        echo "── État actuel ──────────────────────────────"
                        kubectl get pods -n "$NS" -o wide 2>/dev/null \
                          || echo "  (namespace vide ou inaccessible)"

                        echo ""
                        echo "── Version actuelle déployée ────────────────"
                        kubectl get deploy -n "$NS" \
                            -o jsonpath='{range .items[*]}{.metadata.name}{" → "}{.spec.template.spec.containers[0].image}{"\n"}{end}' \
                            2>/dev/null || echo "  (aucun déploiement)"
                    '''
                }
            }
        }

        // ── 2 — Migrations ────────────────────────────────────────────────
        stage('Migrations') {
            when { expression { params.RUN_MIGRATIONS } }
            steps {
                container('kubectl') {
                    sh '''
                        echo "═══════════════════════════════════════════"
                        echo " MIGRATIONS — alembic upgrade head"
                        echo "═══════════════════════════════════════════"

                        # [À ADAPTER] Job de migration one-shot
                        kubectl run alembic-upgrade-$(date +%s) \
                            --namespace="$NS" \
                            --image="${REGISTRY}/backend:${IMAGE_TAG}" \
                            --restart=Never \
                            --rm --attach \
                            --timeout=300s \
                            -- alembic upgrade head
                    '''
                }
            }
        }

        // ── 3 — Déploiement Helm ──────────────────────────────────────────
        stage('Helm Upgrade') {
            steps {
                container('helm') {
                    sh '''
                        echo "═══════════════════════════════════════════"
                        echo " HELM UPGRADE — $TARGET_ENV"
                        echo "═══════════════════════════════════════════"

                        # [À ADAPTER] Adaptez les --set à votre chart Helm
                        helm upgrade --install monapp ./helm/monapp \
                            --namespace "$NS" \
                            --create-namespace \
                            -f "./helm/monapp/values-${TARGET_ENV}.yaml" \
                            --set image.backend.tag="$IMAGE_TAG" \
                            --set image.frontend.tag="$IMAGE_TAG" \
                            --set secrets.existingSecret=monapp-secrets \
                            --set ingress.host="$HOSTNAME" \
                            --wait \
                            --timeout 10m

                        echo "✅ Helm upgrade terminé"
                    '''
                }
            }
        }

        // ── 4 — Vérification du rollout ───────────────────────────────────
        stage('Rollout Status') {
            steps {
                container('kubectl') {
                    sh '''
                        echo "═══════════════════════════════════════════"
                        echo " ROLLOUT — attente pods Ready"
                        echo "═══════════════════════════════════════════"

                        # [À ADAPTER] Noms de vos deployments
                        for deploy in backend frontend; do
                            echo "── Rollout : $deploy ──"
                            kubectl rollout status deployment/$deploy \
                                -n "$NS" \
                                --timeout=5m \
                              && echo "  ✅ $deploy : Ready" \
                              || echo "  ❌ $deploy : Timeout"
                        done

                        echo ""
                        echo "── État final ────────────────────────────────"
                        kubectl get pods -n "$NS" -o wide
                    '''
                }
            }
        }

        // ── 5 — Smoke test ────────────────────────────────────────────────
        stage('Smoke Test') {
            when { expression { !params.SKIP_SMOKE_TEST } }
            steps {
                container('kubectl') {
                    sh '''
                        echo "═══════════════════════════════════════════"
                        echo " SMOKE TEST — $HOSTNAME"
                        echo "═══════════════════════════════════════════"

                        sleep 10  # Laisser le temps à l'ingress de se mettre à jour

                        # [À ADAPTER] Votre endpoint de health check
                        HTTP_STATUS=$(curl -sf -o /dev/null -w "%{http_code}" \
                            "https://$HOSTNAME/health/ready" 2>/dev/null || echo "000")

                        if [ "$HTTP_STATUS" = "200" ]; then
                            echo "✅ Smoke test OK — HTTP $HTTP_STATUS"
                        else
                            echo "❌ Smoke test FAILED — HTTP $HTTP_STATUS"
                            echo "   → Vérifier : kubectl logs -n $NS -l app=backend --tail=50"
                            exit 1
                        fi
                    '''
                }
            }
        }

    }

    post {
        success {
            script {
                def emoji = params.TARGET_ENV == 'production' ? '🚀' : '✅'
                echo "${emoji} Déploiement ${params.TARGET_ENV} réussi — tag: ${params.IMAGE_TAG}"
                // [À ADAPTER] Notification de succès
            }
        }
        failure {
            script {
                echo "❌ Déploiement ${params.TARGET_ENV} ÉCHOUÉ — rollback recommandé"
                echo "   helm rollback monapp -n ${env.NS}"
                // [À ADAPTER] Notification d'échec urgente
            }
        }
    }
}
