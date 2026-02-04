# Bruno E2E Testing - CI/CD Integration Guide

**Version:** 1.0  
**Purpose:** Integrate Bruno API tests into CI/CD pipelines

---

## GitHub Actions Integration

### Setup

1. Create `.github/workflows/e2e-tests.yml`:

```yaml
name: E2E API Tests with Bruno

on:
  push:
    branches: [ main, develop ]
  pull_request:
    branches: [ main, develop ]

jobs:
  e2e-tests:
    runs-on: ubuntu-latest
    
    services:
      mysql:
        image: mysql:8.0
        env:
          MYSQL_ROOT_PASSWORD: root
          MYSQL_DATABASE: bookstore
        options: >-
          --health-cmd="mysqladmin ping"
          --health-interval=10s
          --health-timeout=5s
          --health-retries=3
        ports:
          - 3306:3306
    
    steps:
      - name: Checkout code
        uses: actions/checkout@v3
      
      - name: Set up Java 17
        uses: actions/setup-java@v3
        with:
          java-version: '17'
          distribution: 'temurin'
          cache: gradle
      
      - name: Build application
        run: ./gradlew build -x test
      
      - name: Start Spring Boot application
        run: |
          ./gradlew bootRun > /tmp/app.log 2>&1 &
          sleep 20
          cat /tmp/app.log | head -50
        env:
          SPRING_DATABASE_PRIMARY_URL: jdbc:mysql://localhost:3306/bookstore
          SPRING_DATABASE_PRIMARY_USERNAME: root
          SPRING_DATABASE_PRIMARY_PASSWORD: root
      
      - name: Install Node.js
        uses: actions/setup-node@v3
        with:
          node-version: '18'
      
      - name: Install Bruno CLI
        run: npm install -g @usebruno/cli
      
      - name: Wait for application startup
        run: |
          for i in {1..30}; do
            curl -s http://localhost:7100/actuator/health && break
            echo "Waiting for app to start... ($i/30)"
            sleep 2
          done
      
      - name: Run E2E Tests
        run: bruno run ./bruno-tests --env local
      
      - name: Upload test results
        if: always()
        uses: actions/upload-artifact@v3
        with:
          name: bruno-test-results
          path: ./bruno-tests/
      
      - name: Test Summary
        if: always()
        run: |
          echo "## E2E Test Results" >> $GITHUB_STEP_SUMMARY
          echo "✅ Bruno API tests completed" >> $GITHUB_STEP_SUMMARY
```

2. Push to GitHub
3. Tests run automatically on PR and push

### Monitor Results

- **View in GitHub:** Actions > E2E API Tests with Bruno
- **Artifacts:** Download test results after run

---

## GitLab CI Integration

### Setup

1. Create `.gitlab-ci.yml`:

```yaml
stages:
  - build
  - test

variables:
  DOCKER_IMAGE: docker:latest
  MYSQL_ROOT_PASSWORD: root
  MYSQL_DATABASE: bookstore

build:
  stage: build
  image: eclipse-temurin:17-jdk
  script:
    - ./gradlew build -x test
  artifacts:
    paths:
      - build/libs/
    expire_in: 1 day

e2e-tests:
  stage: test
  image: eclipse-temurin:17-jdk
  services:
    - mysql:8.0
  before_script:
    - apt-get update && apt-get install -y nodejs npm curl
    - npm install -g @usebruno/cli
  script:
    # Start application
    - ./gradlew bootRun > /tmp/app.log 2>&1 &
    - sleep 20
    
    # Wait for startup
    - |
      for i in {1..30}; do
        curl -s http://localhost:7100/actuator/health && break
        echo "Waiting for app... ($i/30)"
        sleep 2
      done
    
    # Run tests
    - bruno run ./bruno-tests --env local
  artifacts:
    paths:
      - bruno-tests/
    expire_in: 1 week
  only:
    - main
    - develop
    - merge_requests
```

2. Push to GitLab
3. Tests run in pipeline

---

## Jenkins Integration

### Setup

1. Create `Jenkinsfile`:

```groovy
pipeline {
    agent any
    
    environment {
        JAVA_HOME = '/usr/lib/jvm/java-17-openjdk'
        SPRING_DATABASE_PRIMARY_URL = 'jdbc:mysql://mysql:3306/bookstore'
        SPRING_DATABASE_PRIMARY_USERNAME = 'root'
        SPRING_DATABASE_PRIMARY_PASSWORD = 'root'
    }
    
    stages {
        stage('Build') {
            steps {
                sh './gradlew build -x test'
            }
        }
        
        stage('Start App') {
            steps {
                sh '''
                    ./gradlew bootRun > /tmp/app.log 2>&1 &
                    sleep 20
                '''
            }
        }
        
        stage('Install Bruno') {
            steps {
                sh 'npm install -g @usebruno/cli'
            }
        }
        
        stage('E2E Tests') {
            steps {
                sh '''
                    # Wait for app
                    for i in {1..30}; do
                        curl -s http://localhost:7100/actuator/health && break
                        sleep 2
                    done
                    
                    # Run tests
                    bruno run ./bruno-tests --env local
                '''
            }
        }
        
        stage('Cleanup') {
            steps {
                sh 'pkill -f gradlew || true'
            }
        }
    }
    
    post {
        always {
            archiveArtifacts artifacts: 'bruno-tests/**', allowEmptyArchive: true
            junit 'bruno-tests/results/*.xml' || true
        }
    }
}
```

2. Create Jenkins job with GitHub/GitLab integration
3. Tests run on webhook

---

## Docker Integration

### Dockerfile for Testing

Create `Dockerfile.test`:

```dockerfile
FROM eclipse-temurin:17-jdk

WORKDIR /app

# Install dependencies
RUN apt-get update && apt-get install -y \
    curl \
    nodejs \
    npm && \
    npm install -g @usebruno/cli && \
    rm -rf /var/lib/apt/lists/*

# Copy project
COPY . .

# Build application
RUN ./gradlew build -x test

# Health check
HEALTHCHECK --interval=5s --timeout=3s --start-period=20s --retries=3 \
    CMD curl -f http://localhost:7100/actuator/health || exit 1

# Run tests
CMD ["sh", "-c", "./gradlew bootRun & sleep 20 && bruno run ./bruno-tests --env local"]
```

### Run Tests in Docker

```bash
# Build
docker build -t bookstore-e2e -f Dockerfile.test .

# Run with MySQL
docker-compose -f docker-compose.test.yml up --abort-on-container-exit

# View results
docker logs bookstore-e2e
```

---

## Docker Compose for Testing

Create `docker-compose.test.yml`:

```yaml
version: '3.8'

services:
  mysql:
    image: mysql:8.0
    environment:
      MYSQL_ROOT_PASSWORD: root
      MYSQL_DATABASE: bookstore
    ports:
      - "3306:3306"
    healthcheck:
      test: mysqladmin ping -h localhost
      interval: 10s
      timeout: 5s
      retries: 5

  app:
    build:
      context: .
      dockerfile: Dockerfile.test
    depends_on:
      mysql:
        condition: service_healthy
    environment:
      SPRING_DATABASE_PRIMARY_URL: jdbc:mysql://mysql:3306/bookstore
      SPRING_DATABASE_PRIMARY_USERNAME: root
      SPRING_DATABASE_PRIMARY_PASSWORD: root
    ports:
      - "7100:9090"
```

Run with:
```bash
docker-compose -f docker-compose.test.yml up --abort-on-container-exit
```

---

## GitHub Actions - Advanced Example

For more control, use this advanced workflow:

```yaml
name: E2E Tests with Reporting

on:
  push:
    branches: [ main, develop ]
  pull_request:
    branches: [ main ]
  schedule:
    - cron: '0 2 * * *'  # Daily at 2 AM UTC

jobs:
  e2e:
    runs-on: ubuntu-latest
    
    strategy:
      matrix:
        java-version: ['17']
        environment: ['local']
    
    services:
      mysql:
        image: mysql:8.0
        env:
          MYSQL_ROOT_PASSWORD: root
          MYSQL_DATABASE: bookstore
        options: >-
          --health-cmd="mysqladmin ping"
          --health-interval=10s
          --health-timeout=5s
          --health-retries=3
        ports:
          - 3306:3306
    
    steps:
      - uses: actions/checkout@v3
      
      - name: Set up Java ${{ matrix.java-version }}
        uses: actions/setup-java@v3
        with:
          java-version: ${{ matrix.java-version }}
          distribution: 'temurin'
          cache: gradle
      
      - name: Build
        run: ./gradlew build -x test
      
      - name: Start Application
        run: |
          ./gradlew bootRun > app.log 2>&1 &
          sleep 20
        env:
          SPRING_DATABASE_PRIMARY_URL: jdbc:mysql://localhost:3306/bookstore
          SPRING_DATABASE_PRIMARY_USERNAME: root
          SPRING_DATABASE_PRIMARY_PASSWORD: root
      
      - name: Setup Node
        uses: actions/setup-node@v3
        with:
          node-version: '18'
      
      - name: Install Bruno
        run: npm install -g @usebruno/cli
      
      - name: Health Check
        run: |
          for i in {1..30}; do
            curl -f http://localhost:7100/actuator/health && exit 0
            sleep 2
          done
          exit 1
      
      - name: Run Tests
        run: bruno run ./bruno-tests --env ${{ matrix.environment }}
      
      - name: Collect Results
        if: always()
        run: |
          mkdir -p test-results
          cp -r bruno-tests test-results/ || true
      
      - name: Upload Results
        if: always()
        uses: actions/upload-artifact@v3
        with:
          name: e2e-results-${{ matrix.java-version }}
          path: test-results/
      
      - name: Comment on PR
        if: github.event_name == 'pull_request' && always()
        uses: actions/github-script@v6
        with:
          script: |
            github.rest.issues.createComment({
              issue_number: context.issue.number,
              owner: context.repo.owner,
              repo: context.repo.repo,
              body: '✅ E2E API tests completed - Check artifacts for results'
            })
```

---

## Environment-Specific Testing

### Test Multiple Environments

```bash
# In CI/CD pipeline
for env in local dev
do
  echo "Testing $env..."
  bruno run ./bruno-tests --env $env
done
```

### Conditional Testing by Environment

Modify `.github/workflows/e2e-tests.yml`:

```yaml
jobs:
  e2e-tests:
    runs-on: ubuntu-latest
    strategy:
      matrix:
        environment: ['local', 'dev']
    steps:
      - ...
      - name: Run Tests
        run: bruno run ./bruno-tests --env ${{ matrix.environment }}
```

---

## Reporting & Notifications

### Slack Notification

Add to GitHub Actions:

```yaml
      - name: Slack Notification
        if: always()
        uses: 8398a7/action-slack@v3
        with:
          status: ${{ job.status }}
          text: 'E2E Tests: ${{ job.status }}'
          webhook_url: ${{ secrets.SLACK_WEBHOOK }}
```

### Email Notification

```yaml
      - name: Send Email
        if: failure()
        uses: dawidd6/action-send-mail@v3
        with:
          server_address: smtp.gmail.com
          server_port: 465
          username: ${{ secrets.EMAIL_USERNAME }}
          password: ${{ secrets.EMAIL_PASSWORD }}
          subject: 'E2E Tests Failed'
          body: 'Check GitHub Actions for details'
```

---

## Troubleshooting CI/CD

### Application Takes Too Long to Start

Increase wait time:
```bash
sleep 30  # instead of sleep 20
```

### MySQL Connection Issues

Check environment variables:
```yaml
env:
  SPRING_DATABASE_PRIMARY_URL: jdbc:mysql://localhost:3306/bookstore
  SPRING_DATABASE_PRIMARY_USERNAME: root
  SPRING_DATABASE_PRIMARY_PASSWORD: root
```

### Bruno CLI Not Found

Ensure Node.js is installed:
```yaml
      - uses: actions/setup-node@v3
        with:
          node-version: '18'
      
      - run: npm install -g @usebruno/cli
```

---

## Best Practices

✅ **Cache dependencies** - Use Gradle cache in GitHub Actions  
✅ **Parallel testing** - Use matrix strategy for multiple environments  
✅ **Health checks** - Always wait for app to start before testing  
✅ **Artifact retention** - Keep test results for debugging  
✅ **Notifications** - Alert team on failures  
✅ **Scheduled runs** - Daily smoke tests on production  

---

**Status:** ✅ Ready to integrate  
**Last Updated:** February 2, 2026
