#!/usr/bin/env groovy
// ─────────────────────────────────────────────────────────────────────────────
//  Pipeline CI — Tests & Quality
//  Adapté de : Agentic Development Template
//
//  [À ADAPTER]
//  - Remplacer 'jenkins-agent-python' par votre agent Jenkins
//  - Adapter les commandes de test à votre stack
//  - Ajuster les variables d'env pour vos services de test
// ─────────────────────────────────────────────────────────────────────────────

pipeline {
    agent {
        kubernetes {
            inheritFrom 'jenkins-agent-python'  // [À ADAPTER]
        }
    }

    environment {
        GIT_SHA = sh(script: 'git rev-parse --short HEAD', returnStdout: true).trim()
        // [À ADAPTER] Variables d'env pour les tests
        DATABASE_URL = "postgresql+asyncpg://test:test@postgres:5432/testdb"
        REDIS_URL    = "redis://redis:6379"
        SECRET_KEY   = "test-secret-key-minimum-32-characters-long-for-testing"
    }

    options {
        ansiColor('xterm')
        timestamps()
        timeout(time: 20, unit: 'MINUTES')
        buildDiscarder(logRotator(numToKeepStr: '20'))
    }

    stages {

        // ── 1 — Lint ──────────────────────────────────────────────────────
        stage('Lint') {
            parallel {

                stage('Backend Lint') {
                    steps {
                        container('python') {  // [À ADAPTER]
                            sh '''
                                cd backend
                                pip install ruff --quiet
                                ruff check . --output-format=github
                            '''
                        }
                    }
                }

                stage('Frontend Lint') {
                    steps {
                        container('node') {  // [À ADAPTER]
                            sh '''
                                cd frontend
                                npm ci --silent
                                npm run lint
                                npx tsc --noEmit
                            '''
                        }
                    }
                }

            }
        }

        // ── 2 — Tests ─────────────────────────────────────────────────────
        stage('Tests') {
            parallel {

                stage('Backend Tests') {
                    steps {
                        container('python') {  // [À ADAPTER]
                            sh '''
                                cd backend
                                pip install -r requirements.txt -r requirements-test.txt --quiet

                                # [À ADAPTER] Votre commande de test
                                pytest -v \
                                    --cov=app \
                                    --cov-report=xml:coverage.xml \
                                    --cov-report=term-missing \
                                    --cov-fail-under=85 \
                                    --junit-xml=test-results.xml
                            '''
                        }
                    }
                    post {
                        always {
                            junit 'backend/test-results.xml'
                            publishHTML([
                                allowMissing: true,
                                reportDir: 'backend',
                                reportFiles: 'coverage.xml',
                                reportName: 'Coverage Report'
                            ])
                        }
                    }
                }

                stage('Frontend Tests') {
                    steps {
                        container('node') {  // [À ADAPTER]
                            sh '''
                                cd frontend
                                npm ci --silent
                                npm run test -- --coverage --passWithNoTests
                            '''
                        }
                    }
                }

            }
        }

        // ── 3 — Build ─────────────────────────────────────────────────────
        stage('Build Docker Images') {
            when {
                anyOf {
                    branch 'main'
                    branch 'develop'
                }
            }
            parallel {

                stage('Build Backend') {
                    steps {
                        container('docker') {  // [À ADAPTER]
                            sh '''
                                docker build \
                                    -t ${REGISTRY}/backend:${GIT_SHA} \
                                    -t ${REGISTRY}/backend:latest \
                                    ./backend
                                docker push ${REGISTRY}/backend:${GIT_SHA}
                                docker push ${REGISTRY}/backend:latest
                            '''
                        }
                    }
                }

                stage('Build Frontend') {
                    steps {
                        container('docker') {  // [À ADAPTER]
                            sh '''
                                docker build \
                                    -t ${REGISTRY}/frontend:${GIT_SHA} \
                                    -t ${REGISTRY}/frontend:latest \
                                    ./frontend
                                docker push ${REGISTRY}/frontend:${GIT_SHA}
                                docker push ${REGISTRY}/frontend:latest
                            '''
                        }
                    }
                }

            }
        }

        // ── 4 — Migrations check ──────────────────────────────────────────
        stage('Migrations Check') {
            // [À ADAPTER ou supprimer si vous n'utilisez pas Alembic]
            steps {
                container('python') {
                    sh '''
                        cd backend
                        pip install -r requirements.txt --quiet
                        alembic upgrade head
                        alembic check
                    '''
                }
            }
        }

    }

    post {
        success {
            echo "✅ CI réussie — SHA: ${env.GIT_SHA}"
        }
        failure {
            echo "❌ CI échouée — consulter les logs"
            // [À ADAPTER] Notification Slack/Teams/email
            // slackSend(color: 'danger', message: "CI failed: ${env.JOB_NAME} #${env.BUILD_NUMBER}")
        }
    }
}
