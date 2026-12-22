pipeline {
    agent any

    triggers {
        pollSCM('H/2 * * * *')
    }

    options {
        disableConcurrentBuilds()
    }

    environment {
        APP = 'shopcalc-184'
        PORT = '8184'
        REG_NO = 'FA23-BSE-184'
    }

    stages {
        stage('Build') {
            steps {
                sh 'mvn -B clean compile'
            }
        }
        stage('Test') {
            steps {
                sh 'mvn -B test'
            }
            post {
                always {
                    junit 'target/surefire-reports/*.xml'
                }
            }
        }
        stage('Package') {
            steps {
                sh 'mvn -B package -DskipTests'
                archiveArtifacts artifacts: 'target/shopcalc.jar', fingerprint: true
            }
        }
        stage('Docker Image') {
            steps {
                sh 'docker build -t $APP:$BUILD_NUMBER .'
            }
        }
        stage('Approval') {
            steps {
                timeout(time: 10, unit: 'MINUTES') {
                    input message: "Deploy build ${env.BUILD_NUMBER}?", ok: 'Deploy'
                }
            }
        }
        stage('Deploy') {
            steps {
                sh '''
                    docker rm -f $APP || true
                    docker run -d --name $APP --restart unless-stopped -e REG_NO=$REG_NO -p $PORT:8080 $APP:$BUILD_NUMBER
                '''
            }
        }
        stage('Smoke Test') {
            steps {
                sh '''
                    test "$(curl -fsS --retry 10 --retry-delay 2 --retry-all-errors "http://localhost:$PORT/score?x=5")" = "32"
                    test "$(curl -fsS "http://localhost:$PORT/score?x=10")" = "62"
                '''
            }
        }
    }

    post {
        success {
            echo "SUCCESS: build ${env.BUILD_NUMBER} is deployed on port ${env.PORT}"
        }
        failure {
            echo "FAILURE: build ${env.BUILD_NUMBER} failed, check the console output"
        }
        always {
            sh 'docker image prune -af'
        }
    }
}
