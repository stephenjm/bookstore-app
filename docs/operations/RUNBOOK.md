# Operational Runbook

## Quick Reference

### Start Development
```bash
./start-dev.sh
```

### Stop Development
```bash
./stop-dev.sh
```

### Reset Database
```bash
./scripts/db-reset.sh
./gradlew clean build
./gradlew bootRun
```

### View Logs
```bash
# Application logs
docker logs -f bookstore-app

# Database logs
docker logs -f bookstore-mysql
```

---

## **Common Issues & Solutions**

### Issue 1: "Cannot start MySQL container"

**Symptoms:**
```
Error: docker: Error response from daemon: Conflict
```

**Resolution:**
```bash
./scripts/db-reset.sh
```

**Root Cause:** Leftover container or volume from previous run.

---

### Issue 2: "Flyway migration failed"

**Symptoms:**
```
Migration checksum mismatch
```

**Resolution:**
1. Identify failed migration:
   ```bash
   docker exec bookstore-mysql mysql -u root -ppassword bookstore \
     -e "SELECT * FROM flyway_schema_history;"
   ```

2. Reset and retry:
   ```bash
   ./scripts/db-reset.sh
   ./gradlew bootRun
   ```

**Root Cause:** Migration file was modified after execution.

---

### Issue 3: "Port 3306 already in use"

**Symptoms:**
```
Error: Port 3306 already in use
```

**Resolution:**
```bash
# Kill existing MySQL
docker kill bookstore-mysql
docker rm bookstore-mysql

# Start fresh
./scripts/db-reset.sh
```

---

### Issue 4: "Application fails to connect to database"

**Symptoms:**
```
com.mysql.cj.jdbc.exceptions.CommunicationsException: Communications link failure
```

**Checklist:**
1. Is MySQL running?
   ```bash
   docker ps | grep mysql
   ```

2. Is database initialized?
   ```bash
   docker exec bookstore-mysql mysql -u root -ppassword bookstore \
     -e "SHOW TABLES;"
   ```

3. Check application configuration:
   ```bash
   cat src/main/resources/application.yml | grep -A5 datasource
   ```

**Resolution:**
```bash
./scripts/db-reset.sh
./start-dev.sh
```

---

## **Monitoring Commands**

### Check Application Health
```bash
curl http://localhost:8080/actuator/health | jq .
```

### Check Database
```bash
docker exec bookstore-mysql mysql -u root -ppassword bookstore \
  -e "SELECT COUNT(*) as table_count FROM information_schema.tables WHERE table_schema='bookstore';"
```

### View Migration History
```bash
docker exec bookstore-mysql mysql -u root -ppassword bookstore \
  -e "SELECT version, description, success FROM flyway_schema_history ORDER BY installed_rank;"
```

### Check Application Logs
```bash
docker logs bookstore-app --tail=50 -f
```

---

## **Maintenance Tasks**

### Weekly
- [ ] Review application logs for errors
- [ ] Monitor disk usage
- [ ] Verify backups are running

### Monthly
- [ ] Update dependencies
- [ ] Review security advisories
- [ ] Test disaster recovery procedure

### Quarterly
- [ ] Full system health audit
- [ ] Performance optimization review
- [ ] Security penetration testing

---

## **Escalation Path**

1. **Check logs** → `docker logs bookstore-app`
2. **Try restart** → `./stop-dev.sh && ./start-dev.sh`
3. **Reset database** → `./scripts/db-reset.sh`
4. **Full reset** → Delete all containers and volumes, restart
5. **Escalate** → Contact DevOps team if issue persists

---

## **Contact Information**

- **On-Call Engineer:** [To be assigned]
- **DevOps Team:** [Contact info]
- **Database Administrator:** [Contact info]
- **Incident Channel:** #incidents (Slack)
