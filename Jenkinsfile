pipeline {
    agent any
    
    environment {
        // Docker image name for the application
        APP_IMAGE = 'bookstore-app'
        APP_CONTAINER = 'bookstore-app'
        DOCKER_NETWORK = 'bookstore-app_default'
    }
    
    stages {
        stage('Checkout') {
            steps {
                echo 'Checking out code...'
                checkout scm
            }
        }
        
        stage('Build') {
            steps {
                echo 'Building project with Gradle...'
                sh './gradlew clean build -x test'
            }
        }
        
        stage('Test') {
            steps {
                echo 'Running tests...'
                sh './gradlew test -x integrationTest'
            }
        }
        
        stage('Build Docker Image') {
            steps {
                echo 'Building Docker image...'
                sh "docker build -t ${APP_IMAGE}:latest ."
            }
        }
        
        stage('Deploy') {
            steps {
                echo 'Deploying application...'
                script {
                    // Stop and remove existing container if it exists
                    sh """
                        docker stop ${APP_CONTAINER} || true
                        docker rm ${APP_CONTAINER} || true
                    """
                    
                    // Run the new container
                    sh """
                        docker run -d \
                            --name ${APP_CONTAINER} \
                            --network ${DOCKER_NETWORK} \
                            -p 7100:8080 \
                            -e SPRING_PROFILES_ACTIVE=prod \
                            -e SPRING_DATASOURCE_URL=jdbc:mysql://mysql:3306/bookstore \
                            -e SPRING_DATASOURCE_USERNAME=root \
                            -e SPRING_DATASOURCE_PASSWORD=password \
                            ${APP_IMAGE}:latest
                    """
                }
            }
        }
        
        stage('Health Check') {
            steps {
                echo 'Checking application health...'
                script {
                    // Wait for the application to start
                    sleep 30
                    
                    // Check health endpoint
                    sh """
                        curl -f http://localhost:7100/api/actuator/health || exit 1
                    """
                }
            }
        }
    }
    
    post {
        success {
            echo 'Pipeline completed successfully!'
        }
        failure {
            echo 'Pipeline failed!'
        }
        always {
            echo 'Cleaning up...'
            cleanWs()
        }
    }
}
