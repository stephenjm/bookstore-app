# Alert Response Runbooks

**Purpose:** Step-by-step procedures for responding to each monitoring alert  
**Severity Levels:** CRITICAL (immediate action), WARNING (investigate within 15 min)

---

## 🚨 CRITICAL ALERTS (Requires Immediate Action)

### Alert 1: ApplicationDown

**Severity:** CRITICAL  
**On-Call Action:** Page immediately  
**Response Time SLA:** 5 minutes

#### **What It Means**
The Bookstore application is not responding to health checks for more than 1 minute. Users cannot access the service.

#### **Step-by-Step Response**

**Step 1: Verify the Alert (1 minute)**
```bash
# Check if app is actually down
curl -v http://localhost:7100/actuator/health

# If connection refused or timeout, app is down
# If returns JSON response, check status field
```

**Step 2: Check Container Status (2 minutes)**
```bash
# List all running containers
docker-compose -f docker-compose-monitoring.yml ps

# Look for bookstore-app status (should be "Up")
# If status is "Exited", the container crashed

# View recent logs
docker logs bookstore-app | tail -50
```

**Step 3: Diagnose the Problem (3 minutes)**

**If container is running but app not responding:**
- Check for Java errors in logs: `docker logs bookstore-app | grep -i exception`
- Check if database connection failed: `docker logs bookstore-app | grep -i database`
- Check memory issue: `docker logs bookstore-app | grep -i outofmemory`

**If container exited:**
- Full logs: `docker logs bookstore-app`
- Restart the app: `docker-compose -f docker-compose-monitoring.yml restart bookstore-app`
- Wait 30 seconds for app to start
- Test health endpoint again

**Step 4: Restart if Necessary (5 minutes)**
```bash
# Restart just the app
docker-compose -f docker-compose-monitoring.yml restart bookstore-app

# Wait for startup
sleep 30

# Verify it's back
curl http://localhost:7100/actuator/health
```

**Step 5: If Still Down - Escalate (5+ minutes)**
- Check database is running: `docker-compose -f docker-compose-monitoring.yml ps bookstore-mysql`
- Check database logs: `docker logs bookstore-mysql`
- If database is down, restart it: `docker-compose -f docker-compose-monitoring.yml restart bookstore-mysql`
- Then restart app: `docker-compose -f docker-compose-monitoring.yml restart bookstore-app`
- Check application logs for startup errors
- **Escalate to DevOps if issue persists**

#### **Root Causes to Check**
1. **Database connection failed** → Check MySQL is running and accessible
2. **Memory exhausted** → Check JVM heap memory usage
3. **Port conflict** → Check nothing else is using port 7000
4. **Dependency issue** → Check all services are running
5. **Code bug** → Check application logs for exceptions

#### **Follow-Up**
- [ ] Document what caused the issue
- [ ] Check if any alerts missed it before full outage
- [ ] Review application logs for warnings before the crash
- [ ] Schedule post-mortem if critical issue

---

### Alert 2: HighErrorRate

**Severity:** CRITICAL  
**On-Call Action:** Page immediately  
**Response Time SLA:** 5 minutes

#### **What It Means**
More than 5% of HTTP requests are returning 5xx (server) errors for the past 5 minutes. This indicates a systemic problem, not a transient issue.

#### **Step-by-Step Response**

**Step 1: Verify the Alert (1 minute)**
```bash
# Check error rate in Prometheus
# Visit: http://localhost:7200/graph
# Query: sum(rate(http_requests_total{status=~"5.."}[5m])) / sum(rate(http_requests_total[5m]))
# Should show value > 0.05 (>5%)
```

**Step 2: Identify Which Endpoints Are Failing (2 minutes)**
```bash
# Check which endpoints have the most 5xx errors
# In Prometheus, query:
# sum by (endpoint) (rate(http_requests_total{status=~"5.."}[5m]))
# This shows which endpoints are throwing errors
```

**Step 3: Check Application Logs (3 minutes)**
```bash
# View real-time logs
docker logs -f bookstore-app

# Or see recent logs
docker logs bookstore-app | tail -100 | grep -i error
docker logs bookstore-app | tail -100 | grep -i exception
```

**Step 4: Diagnose the Root Cause (4 minutes)**

**Check Common Issues:**
```bash
# 1. Is database accessible?
docker logs bookstore-mysql | tail -20

# 2. Is database running?
docker-compose -f docker-compose-monitoring.yml ps bookstore-mysql

# 3. Are there connection pool issues?
# Check in app logs for "Connection timeout" or "Pool exhausted"

# 4. Check available memory
docker exec bookstore-app jcmd $(docker inspect -f '{{.State.Pid}}' bookstore-app) VM.native_memory summary
```

**Step 5: Take Corrective Action (5 minutes)**

**If Database Issue:**
```bash
# Restart database
docker-compose -f docker-compose-monitoring.yml restart bookstore-mysql
sleep 10
docker-compose -f docker-compose-monitoring.yml restart bookstore-app
```

**If Memory Issue:**
```bash
# Check current memory usage
docker stats bookstore-app

# If near limit, restart app to clear memory
docker-compose -f docker-compose-monitoring.yml restart bookstore-app
```

**If Code Bug:**
- Check recent deployments in git history
- If new code deployed, consider rollback
- Contact development team
- Check if specific endpoint is causing the issue

#### **Follow-Up**
- [ ] Wait 5 minutes and verify error rate drops below 5%
- [ ] Document what caused the error spike
- [ ] Review if any preventive measures can be added
- [ ] Schedule code review if bug introduced

---

## ⚠️ WARNING ALERTS (Investigate Within 15 Minutes)

### Alert 3: HighResponseTime

**Severity:** WARNING  
**On-Call Action:** Investigate within 15 minutes  
**Response Time SLA:** 15 minutes

#### **What It Means**
95% of requests are taking longer than 1 second to respond for the past 5 minutes. Users are experiencing slow API performance.

#### **Step-by-Step Response**

**Step 1: Verify the Alert (2 minutes)**
```bash
# Check current P95 latency in Prometheus
# Visit: http://localhost:7200/graph
# Query: histogram_quantile(0.95, rate(http_server_requests_seconds_bucket[5m]))
# Should show value > 1.0 seconds
```

**Step 2: Check Resource Utilization (5 minutes)**
```bash
# Check CPU usage
docker stats bookstore-app --no-stream

# Check memory usage
docker exec bookstore-app jcmd 1 GC.heap_info

# Check if slow database queries
docker logs bookstore-app | grep -i "slow\|timeout"
```

**Step 3: Identify Slow Endpoints (7 minutes)**
```bash
# In Prometheus, query by endpoint:
# histogram_quantile(0.95, rate(http_server_requests_seconds_bucket[5m])) by (endpoint)
# This shows which endpoints are slowest
```

**Step 4: Check for Issues (10 minutes)**

**Common Causes:**
1. **High CPU** - Code inefficiency or DoS attack
2. **High Memory** - Potential memory leak
3. **Database Slow** - Slow queries or connection pool exhaustion
4. **Network** - External API calls timing out
5. **Traffic Spike** - Legitimate high volume

**Step 5: Take Action**

**If CPU is high:**
```bash
# Check if it's normal traffic or spike
# If spike, may need to scale horizontally
# If normal, may need code optimization
```

**If Memory is high:**
```bash
# Restart app to clear memory
docker-compose -f docker-compose-monitoring.yml restart bookstore-app
```

**If Database slow:**
```bash
# Check database performance
docker exec bookstore-mysql mysql -u root -ppassword -e "SHOW PROCESSLIST;"
# Look for long-running queries
```

#### **Follow-Up**
- [ ] Wait 10 minutes and verify latency improves
- [ ] If caused by code, schedule optimization review
- [ ] If caused by traffic, consider scaling strategy
- [ ] Document incident and root cause

---

### Alert 4: DatabaseConnectionPoolLow

**Severity:** WARNING  
**On-Call Action:** Investigate within 15 minutes  
**Response Time SLA:** 15 minutes

#### **What It Means**
Fewer than 2 database connections are available in the connection pool. If this exhausts completely (0 available), new requests will timeout.

#### **Step-by-Step Response**

**Step 1: Verify the Alert (2 minutes)**
```bash
# Check available connections in Prometheus
# Visit: http://localhost:7200/graph
# Query: hikaricp_connections_available
# Should show value < 2
```

**Step 2: Check Active Connections (3 minutes)**
```bash
# See how many connections are in use
# In Prometheus, query: hikaricp_connections_active
# Should be near 10 (default pool size)
```

**Step 3: Diagnose the Issue (5 minutes)**

**Possible Causes:**
1. **Long-running queries** - Database queries take too long
2. **Connection leak** - Connections not being returned to pool
3. **High traffic** - Legitimate high volume of requests
4. **Slow database** - Database is responding slowly

**Step 4: Check Database (7 minutes)**
```bash
# List active database connections
docker exec bookstore-mysql mysql -u root -ppassword -e "SHOW PROCESSLIST;"

# Look for:
# - Many "Sleep" connections (might be leaking)
# - Long running queries (Time column > 5 seconds)

# Show process limits
docker exec bookstore-mysql mysql -u root -ppassword -e "SHOW STATUS WHERE Variable_name IN ('Threads_connected', 'Max_connections');"
```

**Step 5: Take Action**

**If Long-Running Queries:**
```bash
# Kill slow queries (carefully)
# mysql> KILL QUERY <process_id>;

# Or restart MySQL to reset
docker-compose -f docker-compose-monitoring.yml restart bookstore-mysql
```

**If Connection Leak:**
```bash
# Restart the app to reset connections
docker-compose -f docker-compose-monitoring.yml restart bookstore-app
```

**If High Traffic:**
- Monitor if connections return to normal when traffic decreases
- Consider increasing pool size: modify Gradle datasource config
- Or scale database horizontally if possible

#### **Follow-Up**
- [ ] Wait 5 minutes and verify connections become available
- [ ] If recurring, consider increasing pool size from 10 to 20
- [ ] Review application code for connection leaks
- [ ] Monitor if issue reoccurs

---

### Alert 5: HighMemoryUsage

**Severity:** WARNING  
**On-Call Action:** Investigate within 15 minutes  
**Response Time SLA:** 15 minutes

#### **What It Means**
JVM heap memory usage is above 90% for the past 5 minutes. Only 10% buffer remains before OutOfMemoryError crash.

#### **Step-by-Step Response**

**Step 1: Verify the Alert (2 minutes)**
```bash
# Check memory percentage in Prometheus
# Query: jvm_memory_usage_percent
# Should show value > 90
```

**Step 2: Check Memory Details (3 minutes)**
```bash
# Get exact memory usage
docker exec bookstore-app jcmd 1 GC.heap_info

# Look for Heap Usage (used/max)
# If near 90%, need action soon
```

**Step 3: Determine if Normal or Abnormal (5 minutes)**

**Normal High Memory:**
- Just processed large batch operation
- Temporary spike during traffic spike
- Memory should decrease as garbage collection runs

**Abnormal High Memory:**
- Memory stays high (doesn't decrease)
- Memory was lower yesterday at same time
- Gradual increase over time (memory leak)

**Step 4: Check for Memory Leaks (7 minutes)**
```bash
# Monitor memory over time
# Take baseline: docker stats bookstore-app --no-stream
# Wait 5 minutes
# Take another: docker stats bookstore-app --no-stream
# If keeps increasing, likely memory leak

# Check for garbage collection
docker logs bookstore-app | grep -i "garbage collection\|full gc"
```

**Step 5: Take Action**

**If Temporary Spike:**
- Wait and monitor - memory should decrease
- If doesn't decrease in 10 minutes, likely leak

**If Memory Leak Suspected:**
```bash
# Restart the app
docker-compose -f docker-compose-monitoring.yml restart bookstore-app

# Monitor memory usage
docker stats bookstore-app --no-stream
docker stats bookstore-app --no-stream
# Wait 5 minutes, check again
# If quickly climbs again, likely code bug
```

**If Persistent High Memory:**
- Contact development team to review for memory leaks
- Consider increasing JVM heap size temporarily: `-Xmx2g` in Dockerfile
- Plan code review and optimization

#### **Follow-Up**
- [ ] Monitor memory for next 1 hour
- [ ] If memory leak confirmed, escalate to development
- [ ] Consider adding memory threshold alert at 80% (warning before crisis)
- [ ] Review memory usage trends over time

---

### Alert 6: HighCPUUsage

**Severity:** WARNING  
**On-Call Action:** Investigate within 15 minutes  
**Response Time SLA:** 15 minutes

#### **What It Means**
CPU usage is above 80% for the past 5 minutes. Little room for traffic spikes before performance degrades.

#### **Step-by-Step Response**

**Step 1: Verify the Alert (2 minutes)**
```bash
# Check CPU percentage in Prometheus
# Query: process_cpu_usage
# Should show value > 0.80 (80%)
```

**Step 2: Check Current CPU (3 minutes)**
```bash
# Real-time CPU usage
docker stats bookstore-app --no-stream

# Look at CPU % column
```

**Step 3: Determine the Cause (5 minutes)**

**Check for causes:**
```bash
# 1. Is there legitimate high traffic?
# In Prometheus: rate(http_requests_total[1m])
# If traffic normal but CPU high, might be inefficient code

# 2. Is there a runaway thread?
docker exec bookstore-app jcmd 1 Thread.print > /tmp/threads.txt
# Check for threads doing heavy work

# 3. Check top CPU consumers
docker stats bookstore-app --no-stream
```

**Step 4: Determine if Normal or Abnormal (7 minutes)**

**Normal High CPU:**
- During legitimate traffic spike
- Expected to decrease when traffic decreases
- Batch jobs or scheduled tasks running

**Abnormal High CPU:**
- High CPU during normal/low traffic
- CPU doesn't decrease with traffic decrease
- Consistent high CPU over time

**Step 5: Take Action**

**If Temporary (Traffic Spike):**
- Monitor and wait for traffic to decrease
- If sustained, may need to scale horizontally

**If Abnormal:**
```bash
# Restart app to see if helps
docker-compose -f docker-compose-monitoring.yml restart bookstore-app

# Monitor after restart
docker stats bookstore-app --no-stream
```

**If Still High After Restart:**
- Likely code inefficiency
- Consider restarting full stack: 
  ```bash
  docker-compose -f docker-compose-monitoring.yml down
  docker-compose -f docker-compose-monitoring.yml up -d
  ```
- If issue persists, escalate to development team

#### **Follow-Up**
- [ ] Monitor CPU for next 1 hour
- [ ] If causes by code, schedule optimization review
- [ ] Consider horizontal scaling if legitimate traffic increase
- [ ] Review for any inefficient queries or algorithms

---

### Alert 7: DiskSpaceRunningOut

**Severity:** WARNING  
**On-Call Action:** Investigate within 15 minutes  
**Response Time SLA:** 15 minutes

#### **What It Means**
Less than 10% of disk space is available. When disk fills completely, application cannot write logs or data.

#### **Step-by-Step Response**

**Step 1: Verify the Alert (2 minutes)**
```bash
# Check disk space percentage in Prometheus
# Query: node_filesystem_avail_bytes / node_filesystem_size_bytes
# Should show value < 0.1 (< 10% free)

# Or check on host
df -h /
```

**Step 2: Identify What's Using Space (5 minutes)**
```bash
# Find large files/directories
du -sh /* 2>/dev/null | sort -rh | head -10

# Check Docker volumes
docker system df

# Check container logs
du -sh /var/lib/docker/containers
```

**Step 3: Determine What to Clean (7 minutes)**

**Safe to Delete:**
- Old logs (if log rotation not working)
- Old Docker images: `docker image prune`
- Old Docker volumes: `docker volume prune`
- Temporary files in /tmp

**Do NOT Delete:**
- Application data
- Database files
- Prometheus database

**Step 4: Free Up Space (10 minutes)**

**Option 1: Clean Logs**
```bash
# Check application logs size
du -sh /var/lib/docker/containers/*/json.log | sort -rh

# Rotate logs (if not auto-rotating)
docker exec bookstore-app sh -c 'truncate -s 0 /path/to/app.log'

# Or enable log rotation in Docker daemon
```

**Option 2: Clean Docker**
```bash
# Remove unused images
docker image prune -a -f

# Remove unused volumes
docker volume prune -f

# Remove unused containers
docker container prune -f
```

**Option 3: Increase Disk Space**
```bash
# For cloud servers, expand volume
# For local, move to larger disk
# For Docker, expand storage location
```

**Step 5: Verify Space (12 minutes)**
```bash
# Check updated space
df -h /

# Should be > 15% free

# Monitor over time
df -h / | watch 'every 5 seconds'
```

#### **Follow-Up**
- [ ] Verify disk space increases after cleanup
- [ ] Enable log rotation if not already enabled
- [ ] Set up automatic cleanup (cron job)
- [ ] Monitor disk usage trend
- [ ] Plan for disk expansion if growth continues

---

## 📊 Summary Alert Matrix

| Alert | Severity | SLA | Root Cause | Solution |
|-------|----------|-----|-----------|----------|
| ApplicationDown | CRITICAL | 5 min | App crashed | Restart app/database |
| HighErrorRate | CRITICAL | 5 min | Code/DB issue | Fix issue, restart |
| HighResponseTime | WARNING | 15 min | Slow queries/CPU | Optimize, scale |
| PoolLow | WARNING | 15 min | Connection leak | Restart app |
| HighMemory | WARNING | 15 min | Memory leak | Find leak, restart |
| HighCPU | WARNING | 15 min | Inefficient code | Optimize, scale |
| DiskFull | WARNING | 15 min | Log/data accumulation | Clean, expand |

---

## 🔍 Quick Diagnosis Checklist

**When ANY alert fires:**

```bash
# 1. Verify alert is real (not flaky)
# 2. Check all service status
docker-compose -f docker-compose-monitoring.yml ps

# 3. Check logs for errors
docker logs bookstore-app | tail -50
docker logs bookstore-mysql | tail -50

# 4. Check resource usage
docker stats

# 5. Take action based on alert type
# (See specific alert section above)

# 6. Verify recovery
# Wait appropriate time, check metric in Prometheus

# 7. Document incident
# What happened, what fixed it, why it happened
```

---

**Last Updated:** February 2, 2026  
**Version:** 1.0
