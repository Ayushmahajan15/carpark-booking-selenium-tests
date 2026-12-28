// Needs a JDK 17+ on the agent and Google Chrome.
pipeline {
    agent any
    options { timeout(time: 15, unit: 'MINUTES') }
    stages {
        stage('Test') {
            steps { sh './mvnw -B -ntp verify' }
        }
    }
    post {
        always { junit 'target/surefire-reports/*.xml' }
    }
}
