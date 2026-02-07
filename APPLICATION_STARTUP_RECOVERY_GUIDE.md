# Application Startup - Complete Recovery Guide

**Current Status:** Application won't start due to MySQL connection failure

**Time to Fix:** 5-10 minutes

---

## 🎯 Choose Your Path

### Path A: Start MySQL with Homebrew (macOS - 2 minutes)
**Best for:** macOS users with Homebrew

```bash
# 1. Start MySQL
brew services start mysql

# 2. Verify running
brew services list | grep mysql
# Should show: mysql started

# 3. Rebuild and run
cd .
./gradlew clean build
./gradlew bootRun

# 4. Look for success message
# "Started bookstore-app Application in X seconds"
```

---

### Path B: Start MySQL with Docker (Any OS - 3 minutes)
**Best for:** All platforms, most reliable

```bash
# 1. Create docker-compose file
cat > docker-compose-dev.yml << 'EOF'
version: '3.8'
services:
  mysql:
    image: mysql:8.0
    environment:
      MYSQL_ROOT_PASSWORD: password
      MYSQL_DATABASE: bookstore
    ports:
      - "3306:3306"
    healthcheck:
      test: mysqladmin ping -h localhost
      interval: 10s
      timeout: 5s
      retries: 5
volumes:
  mysql_data:
EOF

# 2. Start MySQL in Docker
docker-compose -f docker-compose-dev.yml up -d

# 3. Wait for MySQL to be ready (10-15 seconds)
sleep 15

# 4. Rebuild and run
./gradlew clean build
./gradlew bootRun

# 5. Look for success message
# "Started bookstore-app Application in X seconds"
```

---

### Path C: Use In-Memory H2 Database (Immediate - No MySQL needed)
**Best for:** Testing without external dependencies

#### Step 1: Update application.properties
```bash
# Backup original
cp src/main/resources/application.properties src/main/resources/application.properties.backup

# Create H2 version
cat > src/main/resources/application.properties << 'EOF'
spring.application.name=bookstore-app
server.port=7100

# Use H2 in-memory database (no MySQL needed)
spring.datasource.url=jdbc:h2:mem:bookstore
spring.datasource.driver-class-name=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=

# JPA/Hibernate configuration
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect

# H2 console (optional - for debugging)
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console

# Flyway configuration (skipped for H2 in-memory)
spring.flyway.enabled=false
EOF
```

#### Step 2: Rebuild and run
```bash
./gradlew clean build
./gradlew bootRun
```

#### Step 3: Access H2 console (optional)
```
http://localhost:7100/h2-console
JDBC URL: jdbc:h2:mem:bookstore
User: sa
Password: (leave blank)
```

---

## ✅ Verification Checklist

After starting the application, verify:

- [ ] See "Started bookstore-app Application" message
- [ ] No error messages in logs
- [ ] Application accessible at http://localhost:7100
- [ ] Can call API: `curl http://localhost:7100/books` (returns 401 Unauthorized - expected)

---

## 🔍 Diagnosis: Check Database Status

### Is MySQL Running?

```bash
# macOS with Homebrew
brew services list | grep mysql
# Expected: mysql started

# Docker
docker ps | grep mysql
# Expected: container running

# Linux
systemctl status mysql
# Expected: active (running)
```

### Is Port 3306 Accessible?

```bash
# Check what's listening on 3306
lsof -i :3306

# Or test connection
mysql -h localhost -u root -p
# Password: password
```

### Connection Test

```bash
# From command line
mysql -h localhost -u root -ppassword -e "SELECT 1;"
# Expected: 1

# Or in MySQL shell
mysql -h localhost -u root -p
mysql> SELECT 1;
mysql> QUIT;
```

---

## 📋 Decision Matrix

| Scenario | Recommendation | Time |
|----------|-----------------|------|
| Have MySQL installed | Path A (Homebrew) | 2 min |
| Don't have MySQL | Path B (Docker) | 3 min |
| Just testing locally | Path C (H2) | 1 min |
| Want simplest solution | Path B (Docker) | 3 min |
| Need persistent DB | Path B (Docker) | 3 min |

---

## 🚀 After Application Starts

### Test the Application

```bash
# Check application health
curl http://localhost:7100/actuator/health

# Try logging in
curl -X POST http://localhost:7100/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"user","password":"<USER_PASSWORD>"}' \
  -u <USER_USERNAME>:<USER_PASSWORD>
```

### Run Bruno Tests

```bash
# In new terminal
bruno run ./bruno-tests --env local
```

### Run Unit Tests

```bash
./gradlew test
```

---

## 🆘 Common Issues

### "Access denied for user 'root'@'localhost'"
**Solution:** Update password in `application.properties`
```properties
spring.database.primary.password=YOUR_ACTUAL_PASSWORD
```

### "Can't connect to MySQL server on 'localhost' (111)"
**Solution:** Start MySQL service
```bash
brew services start mysql          # macOS
docker-compose -f docker-compose-dev.yml up -d  # Docker
sudo systemctl start mysql         # Linux
```

### "Unknown database 'bookstore'"
**Solution:** Create database first
```bash
mysql -u root -ppassword -e "CREATE DATABASE IF NOT EXISTS bookstore;"
```

### "Table 'bookstore.books' doesn't exist"
**Solution:** Flyway migrations will run automatically after startup
```bash
# Check migration status
mysql -u root -ppassword bookstore -e "SELECT * FROM flyway_schema_history;"
```

---

## 📚 Next Steps

1. **Choose Path A, B, or C above** - Start MySQL
2. **Run:** `./gradlew clean build && ./gradlew bootRun`
3. **Verify:** Look for "Started bookstore-app Application" message
4. **Test:** Run Bruno tests with `bruno run ./bruno-tests --env local`

---

**Expected Duration:** 5-10 minutes  
**Success Indicator:** "Started bookstore-app Application in X seconds" message
