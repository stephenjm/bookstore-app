# Bookstore V2 API - Development Quick Start

**Status:** ✅ Ready to Start  
**Time:** 5 minutes  
**Prerequisites:** Docker installed

---

## 🚀 Start Development Environment

### Option 1: Automated (Recommended)

```bash
# Make script executable
chmod +x start-dev.sh

# Run the startup script
./start-dev.sh
```

This will:
1. ✅ Check Docker is running
2. ✅ Start MySQL container
3. ✅ Wait for MySQL to be ready
4. ✅ Build application
5. ✅ Start Spring Boot on port 7100

### Option 2: Manual Steps

```bash
# 1. Start MySQL
docker-compose -f docker-compose-dev.yml up -d

# 2. Wait for MySQL (15 seconds)
sleep 15

# 3. Build application
./gradlew clean build

# 4. Run application
./gradlew bootRun
```

### Option 3: Quick Test (No Build)

```bash
# Start MySQL
docker-compose -f docker-compose-dev.yml up -d
sleep 15

# Just run (skip build)
./gradlew bootRun
```

---

## ✅ Verify Application Started

You should see:
```
2026-02-02 15:10:37 [main] INFO  c.s.starter.bookstore-appApplication - Started StarterApplication in 5.234 seconds
```

### Quick Health Check

```bash
# In another terminal
curl http://localhost:7100/actuator/health
# Expected response: {"status":"UP"}
```

---

## 🎮 Test the Application

### Login Test
```bash
curl -X POST http://localhost:7100/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"user","password":"<USER_PASSWORD>"}' \
  -u <USER_USERNAME>:<USER_PASSWORD>
```

### Run Bruno E2E Tests
```bash
# In another terminal
bruno run ./bruno-tests --env local
```

### Run Unit Tests
```bash
./gradlew test
```

---

## 🛑 Stop Development Environment

### Option 1: Automated

```bash
chmod +x stop-dev.sh
./stop-dev.sh
```

### Option 2: Manual

```bash
# Stop MySQL container
docker-compose -f docker-compose-dev.yml down

# Or just Ctrl+C in the terminal where bootRun is running
```

---

## 📊 Check MySQL Status

### Is MySQL Running?

```bash
docker ps | grep bookstore-mysql
# Should show: bookstore-mysql   mysql:8.0   Up 2 minutes
```

### Connect to MySQL Directly

```bash
docker exec -it bookstore-mysql mysql -u root -ppassword bookstore

# Inside MySQL:
mysql> SELECT COUNT(*) FROM books;
mysql> QUIT;
```

### View MySQL Logs

```bash
docker logs bookstore-mysql
```

---

## 🔧 Common Commands

```bash
# Start only MySQL
docker-compose -f docker-compose-dev.yml up -d

# Stop only MySQL
docker-compose -f docker-compose-dev.yml down

# View MySQL logs
docker logs bookstore-mysql

# Full container restart
docker-compose -f docker-compose-dev.yml restart

# Remove all data and start fresh
docker-compose -f docker-compose-dev.yml down -v
docker-compose -f docker-compose-dev.yml up -d
```

---

## 📁 What's Included

**Files Created:**
- `docker-compose-dev.yml` - MySQL configuration for development
- `start-dev.sh` - Automated startup script
- `stop-dev.sh` - Automated shutdown script

**Directory Structure:**
```
project-root/
├── docker-compose-dev.yml    ← MySQL config
├── start-dev.sh              ← Start everything
├── stop-dev.sh               ← Stop everything
├── bruno-tests/              ← E2E tests
├── src/                      ← Source code
└── ...
```

---

## 🎯 Typical Workflow

1. **Start everything:**
   ```bash
   ./start-dev.sh
   ```

2. **In another terminal, run tests:**
   ```bash
   bruno run ./bruno-tests --env local
   ```

3. **When done, stop:**
   ```bash
   ./stop-dev.sh
   ```

---

## 🔄 Reset Database (Fresh Start)

If you need a completely clean database (corrupted migrations, validation errors, etc.):

```bash
./scripts/db-reset.sh
```

This will:
1. ✅ Stop and remove the current MySQL container
2. ✅ Remove the data volume (complete clean slate)
3. ✅ Start a fresh MySQL container
4. ✅ Wait for MySQL to be ready
5. ✅ Prepare for fresh migrations

Then run:
```bash
./gradlew clean build
./gradlew bootRun
```

**Use this when:**
- Flyway migration errors occur
- Database is corrupted
- You want a completely fresh development database

---

## 🚨 Troubleshooting

### "Cannot connect to Docker daemon"
**Solution:** Start Docker application

### "Port 3306 already in use"
**Solution:** Use the reset script
```bash
./scripts/db-reset.sh
```

### "MySQL connection refused after 15 seconds"
**Solution:** Increase wait time and retry
```bash
sleep 30  # Wait longer
./gradlew bootRun
```

### "Flyway migration errors" or "schema history" errors
**Solution:** Use the reset script for a clean database
```bash
./scripts/db-reset.sh
./gradlew clean build
./gradlew bootRun
```

---

## 📝 Environment Variables

**Current Configuration:**
- **MySQL Host:** localhost
- **MySQL Port:** 3306
- **MySQL Root Password:** password
- **MySQL Database:** bookstore
- **Spring Boot Port:** 9090

**To Change:** Edit `docker-compose-dev.yml` and `application.properties`

---

## 🎉 You're All Set!

Ready to develop! Run:
```bash
./start-dev.sh
```

And your application will be running on `http://localhost:7100`

---

**Time to Startup:** ~30 seconds (after first build)  
**Status:** ✅ Production-Ready Development Environment
