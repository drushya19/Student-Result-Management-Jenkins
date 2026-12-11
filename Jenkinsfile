
pipeline {
    agent any

    tools {
        jdk 'jdk21'
        maven 'maven'
    }

    options {
        timestamps()
        disableConcurrentBuilds()
    }

    stages {

        stage('SCM Checkout') {
            steps {
                echo 'Checking out source code from GitHub...'
                checkout scm
            }
        }

        stage('Maven Version') {
            steps {
                bat 'java -version'
                bat 'mvn -version'
            }
        }

        stage('Clean and Compile') {
            steps {
                echo 'Cleaning and compiling the Java application...'
                bat 'mvn -B clean compile'
            }
        }

        stage('Unit Tests') {
            steps {
                echo 'Running JUnit test cases...'
                bat 'mvn -B test'
            }
            post {
                always {
                    junit allowEmptyResults: false,
                          testResults: 'target/surefire-reports/*.xml'
                }
            }
        }

        stage('Package JAR') {
            steps {
                echo 'Packaging the application...'
                bat 'mvn -B package -DskipTests'
            }
        }

        stage('SonarQube Analysis') {
            steps {
                echo 'Starting SonarQube code analysis...'

                withSonarQubeEnv('SonarQube') {
                    bat '''
                        mvn -B org.sonarsource.scanner.maven:sonar-maven-plugin:5.1.0.4751:sonar ^
                        -Dsonar.projectKey=Student-Result-Management
                    '''
                }
            }
        }

        stage('Quality Gate') {
            steps {
                timeout(time: 5, unit: 'MINUTES') {
                    script {
                        def qualityGate = waitForQualityGate()

                        echo "SonarQube Quality Gate: ${qualityGate.status}"

                        if (qualityGate.status != 'OK') {
                            error "Quality Gate failed: ${qualityGate.status}"
                        }
                    }
                }
            }
        }

        stage('Archive Artifact') {
            steps {
                archiveArtifacts artifacts: 'target/*.jar',
                                 fingerprint: true
            }
        }
    }

    post {
        success {
            echo 'SUCCESS: Student Result Management CI + SonarQube pipeline completed.'
        }

        failure {
            echo 'FAILED: Check the Console Output for the first error.'
        }

        always {
            echo 'Jenkins pipeline execution finished.'
        }
    }
}
