# Deployment Guide

## Prerequisites
- Docker and Docker Compose installed
- Java 17+ installed
- Gradle installed
- MySQL 8.0 (via Docker)

## Local Development Deployment

### 1. Start Infrastructure
```bash
./start-dev.sh
```

This will:
- Start MySQL container
- Initialize database with Flyway migrations
- Start Spring Boot application

### 2. Verify Deployment
```bash
curl http://localhost:8080/actuator/health
```

Expected response:
```json
{
  "status": "UP"
}
```

### 3. Stop Services
```bash
./stop-dev.sh
```

## Staging Deployment

### 1. Build Application
```bash
./gradlew clean build -Penv=staging
```

### 2. Build Docker Image
```bash
docker build -t bookstore:staging .
```

### 3. Deploy with Docker Compose
```bash
docker-compose -f docker-compose-staging.yml up -d
```

### 4. Run Migrations
Migrations run automatically on startup via Flyway.

### 5. Verify Health
```bash
curl https://staging-api.bookstore.com/actuator/health
```

## Production Deployment

### 1. Build Release
```bash
./gradlew clean build -Penv=prod
```

### 2. Build Production Image
```bash
docker build -t bookstore:latest -t bookstore:$(date +%Y%m%d-%H%M%S) .
```

### 3. Push to Registry
```bash
docker push bookstore:latest
```

### 4. Deploy
```bash
docker-compose -f docker-compose-prod.yml up -d
```

### 5. Health Checks
```bash
curl https://api.bookstore.com/actuator/health
```

## Database Migrations

### Automatic (Recommended)
Flyway runs migrations automatically on application startup.

### Manual (If Needed)
```bash
./gradlew flywayMigrate
```

### Verify Migrations
```bash
./scripts/db-check-migrations.sh
```

## Rollback Procedure

### 1. Stop Current Version
```bash
docker-compose down
```

### 2. Revert to Previous Image
```bash
docker-compose -f docker-compose-prod.yml up -d  # Uses previous tag
```

### 3. Verify
```bash
curl https://api.bookstore.com/actuator/health
```

## Monitoring Post-Deployment

### Logs
```bash
docker logs bookstore-app
```

### Database
```bash
./scripts/db-status.sh
```

### Application Metrics
```bash
curl http://localhost:8080/actuator/metrics
```

## Troubleshooting

### Application Won't Start
1. Check logs: `docker logs bookstore-app`
2. Verify database: `./scripts/db-status.sh`
3. Check migrations: `./scripts/db-check-migrations.sh`

### Database Connection Failed
1. Reset database: `./scripts/db-reset.sh`
2. Verify MySQL: `docker ps | grep mysql`
3. Check network: `docker network ls`

### Port Already in Use
```bash
# Find process using port 8080
lsof -i :8080

# Change port in application-prod.yml
server.port=8081
```

## Rollback Timeline
- Last 5 versions kept in registry
- Rollback possible within 24 hours
- For older versions: rebuild from git tag
