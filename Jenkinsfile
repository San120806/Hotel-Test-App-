pipeline {
    agent any

    options {
        timestamps()
        buildDiscarder(logRotator(numToKeepStr: '10'))
    }

    environment {
        PATH = "/opt/homebrew/bin:/usr/local/bin:${env.PATH}"
        HEADLESS = 'true'
    }

    stages {
        stage('1. Environment Check') {
            steps {
                sh '''
                    echo "Checking required QA toolchain..."
                    java -version
                    mvn -version
                    node -v
                    npm -v
                    jmeter --version
                '''
            }
        }

        stage('2. Selenium POM Suite & Extent Report') {
            steps {
                sh '''
                    mvn -f selenium-framework/pom.xml clean test -Dheadless=${HEADLESS}
                '''
            }
        }

        stage('3. Cypress E2E Automation') {
            steps {
                sh '''
                    unset ELECTRON_RUN_AS_NODE
                    if [ ! -d cypress-tests/node_modules ]; then
                        npm --prefix cypress-tests install
                    fi
                    npm --prefix cypress-tests run cy:run
                '''
            }
        }

        stage('4. JMeter Load Tests (3 Scenarios)') {
            steps {
                sh '''
                    chmod +x jmeter-tests/run-all.sh
                    ./jmeter-tests/run-all.sh
                '''
            }
        }
    }

    post {
        always {
            junit allowEmptyResults: true, testResults: 'selenium-framework/target/surefire-reports/*.xml'

            archiveArtifacts artifacts: '''
                selenium-framework/reports/**,
                selenium-framework/logs/**,
                cypress-tests/cypress/videos/**,
                cypress-tests/cypress/screenshots/**,
                jmeter-tests/results/**,
                jmeter-tests/reports/**,
                docs/**
            ''', allowEmptyArchive: true, fingerprint: true
        }
        success {
            echo 'All Hearthstay HMS QA stages (Selenium, Cypress, JMeter) completed successfully!'
        }
        failure {
            echo 'One or more pipeline stages failed. Inspect archived ExtentReport, logs, screenshots, and JMeter dashboards.'
        }
    }
}
