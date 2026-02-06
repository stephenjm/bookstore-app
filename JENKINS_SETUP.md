# Jenkins CI/CD Setup Guide

## Overview

This project includes a fully configured Jenkins CI/CD pipeline that builds and deploys the Bookstore application in Docker containers.

## Architecture

The setup includes:
- **Jenkins Server**: Running in Docker with Docker-in-Docker (DinD) capability
- **Docker CLI**: Installed in Jenkins (v27.0.3) for building and deploying containers
- **Pipeline**: Automated build, test, and deployment using Jenkinsfile
- **Network Integration**: Jenkins connects to the application's Docker network

## Quick Start

### 1. Start All Services

```bash
# Start with docker-compose (basic setup)
docker compose up -d --build

# OR start with monitoring stack
docker-compose -f docker-compose-monitoring.yml up -d --build
```

### 2. Access Jenkins

- **URL**: http://localhost:7000
- **Note**: Setup wizard is disabled for quick start

### 3. Create Jenkins Pipeline Job

1. Open Jenkins at http://localhost:7000
2. Click "New Item"
3. Enter job name (e.g., "bookstore-pipeline")
4. Select "Pipeline" and click OK
5. In the Pipeline section:
   - **Definition**: Pipeline script from SCM
   - **SCM**: Git
   - **Repository URL**: `/workspace` (mounted project directory)
   - **Branch**: `*/main` (or your branch)
   - **Script Path**: `Jenkinsfile`
6. Click "Save"

### 4. Run the Pipeline

1. Click "Build Now" on your pipeline job
2. Watch the build progress in the console output
3. The pipeline will:
   - Checkout code
   - Build with Gradle
   - Run tests
   - Build Docker image
   - Deploy to Docker
   - Run health checks

## Jenkinsfile Overview

The pipeline includes these stages:

### 1. Checkout
Pulls the latest code from the repository.

### 2. Build
Runs `./gradlew clean build -x test` to compile the application.

### 3. Test
Executes unit tests with `./gradlew test -x integrationTest`.

### 4. Build Docker Image
Creates a Docker image tagged as `bookstore-app:latest`.

### 5. Deploy
- Stops and removes any existing container
- Starts a new container with:
  - Connection to the MySQL database
  - Proper network configuration
  - Port mapping (7100:8080)

### 6. Health Check
Verifies the deployed application responds at the health endpoint.

## Docker-in-Docker Setup

Jenkins is configured with Docker-in-Docker capability:

```yaml
volumes:
  - /var/run/docker.sock:/var/run/docker.sock  # Mount Docker socket
  - .:/workspace                                 # Mount project directory
```

This allows Jenkins to:
- Build Docker images
- Run Docker containers
- Manage the application deployment

## Network Configuration

Jenkins connects to the Docker network `starter_default`, allowing it to:
- Access the MySQL database container
- Deploy application containers
- Connect deployed services

## Customizing the Pipeline

### Environment Variables

The Jenkinsfile uses these environment variables:

```groovy
environment {
    APP_IMAGE = 'bookstore-app'
    APP_CONTAINER = 'bookstore-app'
    DOCKER_NETWORK = 'bookstore-app_default'
}
```

Modify these to match your setup.

### Deployment Configuration

Update the deployment stage to customize:
- Port mappings
- Environment variables
- Database connection strings
- Spring profiles

Example:
```groovy
sh """
    docker run -d \
        --name ${APP_CONTAINER} \
        --network ${DOCKER_NETWORK} \
        -p 7100:8080 \
        -e SPRING_PROFILES_ACTIVE=prod \
        -e CUSTOM_ENV_VAR=value \
        ${APP_IMAGE}:latest
"""
```

## Troubleshooting

### Jenkins Container Won't Start

**Check logs:**
```bash
docker logs bookstore-jenkins
```

**Common issues:**
- Docker socket not accessible: Ensure `/var/run/docker.sock` exists
- Port 7000 already in use: Change port mapping in docker-compose.yml

### Pipeline Build Fails

**Docker not found:**
```bash
# Verify Docker is installed in Jenkins
docker exec bookstore-jenkins docker --version
```

**Permission denied:**
```bash
# Ensure Jenkins user has access to Docker socket
docker exec bookstore-jenkins ls -la /var/run/docker.sock
```

### Application Won't Deploy

**Check Docker network:**
```bash
docker network ls | grep bookstore-app
```

**Check database connectivity:**
```bash
docker exec bookstore-jenkins docker run --rm --network bookstore-app_default mysql:8.0 \
  mysql -h mysql -u root -ppassword -e "SELECT 1"
```

### Health Check Fails

**Verify application is running:**
```bash
curl http://localhost:7100/api/actuator/health
```

**Check application logs:**
```bash
docker logs bookstore-app
```

## Advanced Configuration

### Installing Jenkins Plugins

Since the setup wizard is disabled, install plugins via Jenkins UI:

1. Go to "Manage Jenkins" → "Manage Plugins"
2. Install recommended plugins:
   - Docker Pipeline
   - Pipeline: Stage View
   - Git
   - Workflow Aggregator

### Configuring Webhooks

For automatic builds on code changes:

1. Go to your pipeline job configuration
2. Enable "Poll SCM" or "GitHub hook trigger"
3. Configure your Git repository to send webhooks to Jenkins

### Multi-Branch Pipeline

For advanced workflows:

1. Create a "Multibranch Pipeline" job
2. Configure SCM to scan branches
3. Jenkins will automatically create pipelines for each branch with a Jenkinsfile

## Security Considerations

### Production Deployment

For production environments:

1. **Enable Jenkins Security:**
   - Remove `-Djenkins.install.runSetupWizard=false`
   - Configure authentication (LDAP, OAuth, etc.)
   - Set up authorization strategy

2. **Secure Docker Socket:**
   - Use Docker TLS or restrict socket access
   - Consider using Jenkins agents instead of direct Docker access

3. **Use Secrets Management:**
   - Store credentials in Jenkins Credentials Store
   - Use environment variables for sensitive data
   - Never commit secrets to Jenkinsfile

## Monitoring Pipeline Execution

### Build History
- View build history on the pipeline job page
- Check console output for detailed logs
- Review test reports and artifacts

### Prometheus Metrics
If using the monitoring stack, Jenkins build metrics can be exported:
- Build duration
- Success/failure rates
- Queue times

## Backup and Recovery

### Backing Up Jenkins Data

```bash
# Jenkins home is persisted in a Docker volume
docker volume inspect bookstore-app_jenkins_home

# Backup the volume
docker run --rm \
  -v bookstore-app_jenkins_home:/data \
  -v $(pwd):/backup \
  alpine tar czf /backup/jenkins-backup.tar.gz /data
```

### Restoring Jenkins Data

```bash
# Restore from backup
docker run --rm \
  -v bookstore-app_jenkins_home:/data \
  -v $(pwd):/backup \
  alpine sh -c "cd /data && tar xzf /backup/jenkins-backup.tar.gz --strip 1"
```

## Files Structure

```
.
├── Jenkinsfile                    # Pipeline definition
├── jenkins.Dockerfile             # Custom Jenkins image with Docker CLI
├── docker-compose.yml             # Docker Compose with Jenkins
├── docker-compose-monitoring.yml  # Full stack with monitoring + Jenkins
└── JENKINS_SETUP.md              # This file
```

## Additional Resources

- [Jenkins Documentation](https://www.jenkins.io/doc/)
- [Jenkins Docker Plugin](https://plugins.jenkins.io/docker-workflow/)
- [Jenkinsfile Syntax](https://www.jenkins.io/doc/book/pipeline/syntax/)
- [Docker-in-Docker Best Practices](https://jpetazzo.github.io/2015/09/03/do-not-use-docker-in-docker-for-ci/)

## Support

For issues with the Jenkins setup:
1. Check the troubleshooting section above
2. Review Jenkins logs: `docker logs bookstore-jenkins`
3. Verify Docker setup: `docker exec bookstore-jenkins docker ps`
4. Check application logs: `docker logs bookstore-app`

---

**Last Updated**: February 4, 2026
**Jenkins Version**: LTS
**Docker CLI Version**: 27.0.3
