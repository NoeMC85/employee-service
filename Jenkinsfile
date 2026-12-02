pipeline {
 agent any
 tools { maven 'Maven3'; jdk 'JDK17' }
 stages {
  stage('Build and test') { steps { sh 'mvn -B clean verify' } }
  stage('Dependency scan') { steps { withCredentials([string(credentialsId: 'nvd-api-key', variable: 'NVD_API_KEY')]) { sh 'mvn -B -Psecurity-scan verify' } } }
  stage('Container build') { steps { sh 'docker build -t employee-service:${BUILD_NUMBER} .' } }
 }
 post { always { junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml'; archiveArtifacts artifacts: 'target/site/jacoco/**,target/dependency-check-report.html', allowEmptyArchive: true } }
}
