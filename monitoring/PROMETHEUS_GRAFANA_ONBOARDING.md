# Prometheus & Grafana Onboarding Guide

**Objective:** Understand how your Spring Boot application sends metrics to Prometheus, which Grafana visualizes  
**Time Required:** 15-20 minutes  
**Prerequisites:** Docker running, monitoring stack deployed

---

## 🏗️ Architecture Overview

```
┌─────────────────────────────────────────────────────────────┐
│                    YOUR BOOKSTORE APP                        │
│  (Spring Boot with Micrometer & Actuator)                   │
│  Generates metrics: requests, memory, threads, DB, etc.     │
└──────────────────┬──────────────────────────────────────────┘
                   │
                   │ Every 15 seconds, Prometheus
                   │ pulls metrics from:
                   │ /api/actuator/prometheus
                   ▼
┌─────────────────────────────────────────────────────────────┐
│                    PROMETHEUS                                │
│  (Time-Series Database)                                     │
│  Stores metrics with timestamps                             │
│  Evaluates alert rules every 30 seconds                     │
└──────────────────┬──────────────────────────────────────────┘
                   │
                   │ Grafana queries Prometheus
                   │ for data to display
                   ▼
┌─────────────────────────────────────────────────────────────┐
│                    GRAFANA                                   │
│  (Visualization & Dashboards)                               │
│  Creates beautiful dashboards from metrics data             │
└─────────────────────────────────────────────────────────────┘
```

---

## 📊 How Metrics Flow: Step-by-Step

### **Step 1: Application Generates Metrics (Automatic)**

Your Spring Boot app continuously generates metrics via **Micrometer** (metrics collection library):

**HTTP Metrics:**
- Request count (total requests received)
- Response time (latency of API endpoints)
- Status codes (200s, 4xx, 5xx errors)

**JVM Metrics:**
- Heap memory usage (how much RAM Java is using)
- Thread count (active worker threads)
- Garbage collection events (automatic memory cleanup)

**Database Metrics (via HikariCP):**
- Active connections (connections currently in use)
- Available connections (connections in the pool, ready to use)
- Wait time (how long request waits for a connection)

**System Metrics:**
- CPU usage percentage
- Disk space available
- System uptime

**All metrics are collected automatically** — no code changes needed! Spring Boot Actuator exposes them at: `http://app:8080/api/actuator/prometheus`

### **Step 2: Prometheus Scrapes Metrics (Every 15 seconds)**

Prometheus is a **time-series database** that stores metrics over time.

**What happens:**
1. Prometheus reads `prometheus.yml` config file
2. Every 15 seconds (scrape_interval), Prometheus:
   - Makes HTTP GET request to `http://app:8080/api/actuator/prometheus`
   - Receives metrics in Prometheus text format (one metric per line)
   - Parses and indexes each metric
   - Stores with timestamp: `{metric_name, timestamp, value}`
3. Keeps data for 15 days by default (old data is deleted)

**Why 15 seconds?**
- **Not too frequent:** Avoids excessive CPU/network usage
- **Not too rare:** Provides good time-series granularity
- **Standard:** Industry best practice

### **Step 3: Alert Rules Evaluated (Every 30 seconds)**

While scraping metrics, Prometheus also evaluates **alert rules** (defined in `alerts.yml`):

**Example:**
```
IF (error_rate > 5% for 5 minutes) THEN trigger "HighErrorRate" alert
```

Alerts define **conditions + thresholds** that notify you when things go wrong (e.g., app down, high CPU, low disk space).

### **Step 4: Grafana Visualizes Metrics (Queries Prometheus)**

Grafana is a **visualization tool** that:
1. Queries Prometheus using PromQL (Prometheus Query Language)
2. Fetches time-series data for specified metrics
3. Renders graphs, gauges, tables, heatmaps, etc.
4. Updates dashboard every 30 seconds (configurable)

**Example Grafana workflow:**
```
User opens dashboard "System Health"
  ↓
Grafana sends PromQL query to Prometheus: "GET last 1 hour of http_requests_total"
  ↓
Prometheus returns data points with timestamps
  ↓
Grafana plots line graph showing request trend over time
```

---

## 🚀 Quick Start Verification (5 Minutes)

### **1. Verify All Services Running**

```bash
# List all monitoring stack containers
docker-compose -f docker-compose-monitoring.yml ps

# Expected output:
# NAME                  STATUS
# bookstore-mysql       Up 2 hours
# bookstore-app         Up 2 hours
# bookstore-prometheus  Up 2 hours
# bookstore-grafana     Up 2 hours
```

### **2. Check Application Metrics Are Being Generated**

```bash
# View raw metrics from your Spring Boot app
curl http://localhost:7100/actuator/prometheus | head -30

# Expected output (sample):
# # HELP http_server_requests_seconds_bucket HTTP request latency (seconds)
# http_server_requests_seconds_bucket{endpoint="/api/books",le="0.001"} 0
# http_server_requests_seconds_bucket{endpoint="/api/books",le="0.1"} 42
# jvm_memory_used_bytes{area="heap"} 512000000
# hikaricp_connections_active 3
```

If you get `Connection refused`, the app isn't running. Check: `docker logs bookstore-app`

### **3. Verify Prometheus is Scraping Metrics**

```bash
# Open Prometheus web UI
http://localhost:7200
```

**In the UI:**
1. Click **Targets** (top navigation)
2. Look for `bookstore-app (http://app:8080/api/actuator/prometheus)`
3. Status should be **UP** (green)
4. Last Scrape should be recent (within last 15 seconds)

If status is DOWN:
```bash
# Check app is accessible from prometheus container
docker exec bookstore-prometheus curl http://app:8080/actuator/health

# Check prometheus logs
docker logs bookstore-prometheus
```

### **4. Query a Metric in Prometheus**

```
http://localhost:7200/graph
```

**In the query box, type:**
```
up{job="bookstore-app"}
```

**Click Execute** → Should see result `up 1` (means app is healthy)

Other test queries:
```
# Total HTTP requests received
http_requests_total{job="bookstore-app"}

# Current JVM heap memory usage
jvm_memory_used_bytes{area="heap"}

# Active database connections
hikaricp_connections_active
```

### **5. Access Grafana**

```
http://localhost:7300
Login: admin / admin (default)
```

**Verify Prometheus data source:**
1. Click **Configuration** → **Data Sources**
2. Select **Prometheus**
3. Click **Test** button
4. Should show "Data source is working"

---

## 🔧 What You Need to Configure (For Your App)

### **1. Dependencies in `build.gradle`**

Your `build.gradle` should have these (likely already present):

```gradle
// ===== METRICS COLLECTION =====
// Micrometer provides metrics collection framework
// Prometheus registry packages metrics for Prometheus format
implementation 'io.micrometer:micrometer-registry-prometheus'

// ===== ACTUATOR =====
// Spring Boot Actuator exposes operational endpoints (health, metrics, etc.)
// Without this, /actuator endpoints won't exist
implementation 'org.springframework.boot:spring-boot-starter-actuator'
```

**What they do:**
- **Micrometer:** Collects metrics from your app (requests, memory, etc.)
- **Prometheus registry:** Converts metrics to Prometheus text format
- **Actuator:** Exposes metrics via HTTP endpoints like `/actuator/prometheus`

### **2. Application Configuration in `application.yml`**

Your `application.yml` should have (check config files in `/config` directory):

```yaml
management:
  endpoints:
    web:
      # Only expose these endpoints (security: reduce attack surface)
      exposure:
        include: health,prometheus,metrics
  
  endpoint:
    health:
      # Show detailed health (database, disk, memory, etc.)
      show-details: always
  
  metrics:
    export:
      prometheus:
        # Enable Prometheus metrics export
        enabled: true
```

**What this does:**
- `exposure.include`: Only expose health, prometheus, and metrics endpoints (not dangerous internal endpoints)
- `show-details: always`: When health is queried, show database status, disk space, etc.
- `prometheus.enabled`: Turn on Prometheus metrics format

### **3. Verify Endpoint is Accessible**

```bash
# Test the metrics endpoint
curl http://localhost:7100/actuator/prometheus

# Test the health endpoint
curl http://localhost:7100/actuator/health

# Both should return HTTP 200 with data
```

---

## 📈 Complete Integration Workflow

This section confirms everything is connected. If you're new to this, follow it step-by-step.

### **Phase 1: Application Setup** ✅
**Status:** Already configured in your project

Your Spring Boot app has:
- ✅ Micrometer dependency (collects metrics)
- ✅ Actuator dependency (exposes metrics via HTTP)
- ✅ Management configuration (enables actuator endpoints)
- ✅ Metrics endpoint at: `http://localhost:7100/actuator/prometheus`

**Verify:**
```bash
curl http://localhost:7100/actuator/prometheus | wc -l
# Should output a number > 100 (hundreds of metrics)
```

### **Phase 2: Prometheus Configuration** ✅
**Status:** Configured in `monitoring/prometheus.yml`

Prometheus is configured to:
- ✅ Scrape from your app every 15 seconds
- ✅ Store metrics for 15 days
- ✅ Evaluate alert rules every 30 seconds
- ✅ Load alert definitions from `alerts.yml`

**Verify:**
```bash
# Check Prometheus targets page
http://localhost:7200/targets
# Status should be UP

# Check alert rules loaded
http://localhost:7200/alerts
# Should see 8 alert rules
```

### **Phase 3: Docker Compose Setup** ✅
**Status:** Configured in `docker-compose-monitoring.yml`

All services are orchestrated:
- ✅ MySQL database running
- ✅ Bookstore app running (exposes metrics)
- ✅ Prometheus running (scrapes metrics)
- ✅ Grafana running (visualizes metrics)
- ✅ All services on same Docker network
- ✅ Health checks enabled for all services

**Verify:**
```bash
docker-compose -f docker-compose-monitoring.yml ps
# All services should show "Up"
```

### **Phase 4: Create Dashboards** 🔄
**Status:** You are here

Now that metrics are flowing → Prometheus → Grafana, you can visualize them!

**Available guides:**
- `CREATE_GRAFANA_DASHBOARDS.md` — Detailed step-by-step (3 dashboards)
- `DASHBOARD_QUERIES_CHEATSHEET.md` — Copy-paste PromQL queries
- `GRAFANA_DASHBOARDS_VISUAL_GUIDE.md` — Visual walkthrough with screenshots
- `GRAFANA_DASHBOARDS_COMPLETE_PACKAGE.md` — Package overview

---

## 📊 Common Metrics Explained

### **HTTP Metrics** (What users experience)

**Metric: `http_server_requests_seconds_bucket`**
```
What: HTTP request latency histogram (how long requests take)
Labels: endpoint="/api/books", method="GET", status="200"
Example: Time to GET /api/books endpoint

Use case: Detect slow endpoints
Common query: P95 response time over last 5 minutes
  histogram_quantile(0.95, rate(http_server_requests_seconds_bucket[5m]))
```

**Metric: `http_requests_total`**
```
What: Total count of HTTP requests received
Labels: method="GET", status="200"
Example: Number of successful requests

Use case: Track traffic volume
Common query: Requests per second over last hour
  rate(http_requests_total[1h])
```

---

### **JVM Metrics** (Application health)

**Metric: `jvm_memory_used_bytes`**
```
What: Java heap memory currently in use (in bytes)
Labels: area="heap"
Example: 512MB out of 2GB max

Use case: Detect memory leaks or high memory consumption
Common query: Memory usage percentage
  (jvm_memory_used_bytes{area="heap"} / jvm_memory_max_bytes{area="heap"}) * 100
```

**Metric: `jvm_threads_live`**
```
What: Number of active Java threads
Example: App has 42 active threads

Use case: Detect thread pool exhaustion
Alert if: > 100 threads (too many threads = performance degradation)
```

**Metric: `jvm_gc_*`**
```
What: Garbage collection metrics (memory cleanup)
Labels: action="end of major GC"
Example: Pause time from GC

Use case: Detect excessive garbage collection (sign of memory pressure)
```

---

### **Database Metrics** (Data tier health)

**Metric: `hikaricp_connections_active`**
```
What: Number of active database connections currently in use
Example: 5 requests are using database connections

Use case: Monitor if connection pool is getting full
Alert if: > 8 (out of 10 available = 80% utilized = risk of connection exhaustion)
```

**Metric: `hikaricp_connections_available`**
```
What: Number of free connections in the pool (ready to use)
Example: 5 connections available in pool

Use case: Early warning of connection pool exhaustion
Alert if: < 2 (very few free connections left)
```

**Metric: `hikaricp_connections_pending`**
```
What: Requests waiting for a database connection
Example: 3 requests are waiting for connection

Use case: High value = connection pool is a bottleneck
Fix: Increase pool size or optimize queries to be faster
```

---

### **System Metrics** (Infrastructure health)

**Metric: `process_cpu_usage`**
```
What: Fraction of CPU cores being used (0.0 to 1.0)
Example: 0.65 = using 65% of available CPU

Use case: Detect CPU bottleneck
Alert if: > 0.80 (80% CPU = risk of request slowdown)
```

**Metric: `process_resident_memory_bytes`**
```
What: Total physical memory used by Java process (in bytes)
Example: 1.2 GB memory consumption

Use case: Monitor overall process memory
Alert if: continuously growing (sign of memory leak)
```

---

## 🔍 Troubleshooting Guide

### **Problem 1: Prometheus shows "DOWN" for bookstore-app**

**What this means:**
Prometheus tried to scrape metrics from your app but failed (network issue or app not running).

**Diagnosis:**
```bash
# Check if app container is running
docker-compose -f docker-compose-monitoring.yml ps bookstore-app
# Should show "Up"

# Check app logs for startup errors
docker logs bookstore-app | tail -50

# Test if metrics endpoint is accessible
curl http://localhost:7100/actuator/prometheus
# Should return HTTP 200 with metric lines
```

**Common fixes:**
1. **App not started:** `docker-compose -f docker-compose-monitoring.yml up -d bookstore-app`
2. **App crashed:** Check logs for error, fix issue, restart
3. **Port wrong:** Verify app is on port 8080 in container (mapped to 7100 on host)
4. **Endpoint missing:** Verify `/actuator/prometheus` returns data (check build.gradle has dependencies)

---

### **Problem 2: Grafana shows "No data" in dashboard panels**

**What this means:**
Grafana queries Prometheus but gets no data back.

**Diagnosis:**
```bash
# 1. Wait 30 seconds (Prometheus needs time to collect data)
# 2. Open Prometheus UI
http://localhost:7200/graph

# 3. Test simple query
up{job="bookstore-app"}
# Should return: up 1

# 4. Test metric used in Grafana
http_server_requests_seconds_bucket
# Should return multiple data points
```

**Common fixes:**
1. **No data yet:** Wait 30-60 seconds, Prometheus is still collecting
2. **Metric doesn't exist:** Check spelling in dashboard query matches metric name
3. **Query syntax error:** Validate PromQL in Prometheus UI first
4. **Date range wrong:** Check dashboard time range (top right) — try "Last 1 hour"

---

### **Problem 3: Alert rules not showing in Prometheus**

**What this means:**
Alerts defined in `alerts.yml` aren't loaded by Prometheus.

**Diagnosis:**
```bash
# Check Prometheus loaded alerts
http://localhost:7200/alerts
# Should list 8 alerts

# Validate alerts.yml YAML syntax
docker exec bookstore-prometheus cat /etc/prometheus/alerts.yml

# Check Prometheus config for rule file reference
docker exec bookstore-prometheus cat /etc/prometheus/prometheus.yml | grep -i rule_files
# Should show: rule_files: ['alerts.yml']
```

**Common fixes:**
1. **Invalid YAML:** Use YAML validator, fix syntax errors in `alerts.yml`
2. **File not found:** Check `alerts.yml` exists in `/monitoring` directory
3. **Config mismatch:** Verify Docker volume mounts `/monitoring` → `/etc/prometheus`
4. **Restart needed:** `docker-compose -f docker-compose-monitoring.yml restart bookstore-prometheus`

---

### **Problem 4: Grafana won't connect to Prometheus**

**What this means:**
Grafana tried to query Prometheus but connection failed.

**Diagnosis:**
```bash
# Open Grafana Configuration → Data Sources
http://localhost:7300/datasources

# Click Prometheus data source
# Click "Test" button
# Should show "Data source is working"

# Check Prometheus is accessible
curl http://localhost:7200/-/healthy
# Should return HTTP 200
```

**Common fixes:**
1. **Wrong URL:** Grafana datasource URL should be `http://prometheus:9090` (Docker hostname)
2. **Prometheus down:** Restart it: `docker-compose -f docker-compose-monitoring.yml restart bookstore-prometheus`
3. **Network issue:** Ensure services on same Docker network: `docker network ls`

---

## ✅ Pre-Dashboard Checklist

Before creating dashboards, verify all components:

- [ ] **App is running:** `curl http://localhost:7100/actuator/health` returns 200
- [ ] **Metrics endpoint works:** `curl http://localhost:7100/actuator/prometheus | wc -l` returns > 100
- [ ] **Prometheus scraping:** `http://localhost:7200/targets` shows bookstore-app as UP
- [ ] **Prometheus has data:** `http://localhost:7200/graph` query `up{job="bookstore-app"}` returns `up 1`
- [ ] **Grafana accessible:** `http://localhost:7300` loads (login: admin/admin)
- [ ] **Grafana datasource works:** Configuration → Data Sources → Prometheus → Test → "Data source is working"
- [ ] **Alerts configured:** `http://localhost:7200/alerts` shows 8 alerts loaded

If all checks pass ✅, you're ready to create dashboards!

---

## 📚 Next Steps: Creating Your First Dashboard

### **Option 1: Quick Start (5 minutes)**
Use `DASHBOARD_QUERIES_CHEATSHEET.md` — Copy-paste pre-made queries into Grafana.

**Steps:**
1. Open `DASHBOARD_QUERIES_CHEATSHEET.md`
2. Copy a PromQL query (e.g., request rate)
3. In Grafana: Create new dashboard → Add panel
4. Paste query, set visualization type (graph/gauge/stat), save

### **Option 2: Detailed Walkthrough (30 minutes)**
Use `CREATE_GRAFANA_DASHBOARDS.md` — Step-by-step guide to build 3 professional dashboards.

**Covers:**
- System Health Dashboard (app status, memory, CPU)
- Database Performance Dashboard (connections, query times)
- Business Metrics Dashboard (orders, revenue, user activity)

### **Option 3: Visual Learning (20 minutes)**
Use `GRAFANA_DASHBOARDS_VISUAL_GUIDE.md` — Screenshots + explanations of each dashboard type.

---

## 📖 Key Concepts Reference

| Concept | What it does | Example |
|---------|-------------|---------|
| **Metric** | Single measured value over time | `jvm_memory_used_bytes = 512000000` |
| **Label** | Metadata attached to metric | `endpoint="/api/books"` |
| **PromQL** | Query language for Prometheus | `rate(http_requests_total[5m])` |
| **Scrape** | Prometheus pulling metrics from app | Every 15 seconds from `/actuator/prometheus` |
| **Alert Rule** | Condition that triggers notification | `IF error_rate > 5% THEN alert` |
| **Dashboard** | Collection of visualizations | "System Health" showing 5 graphs |
| **Panel** | Single visualization in dashboard | Graph showing memory usage over time |
| **Datasource** | Where Grafana gets data | Prometheus at `http://prometheus:9090` |

---

## 📞 Quick Reference URLs

| Tool | URL | Purpose |
|------|-----|---------|
| **Prometheus** | http://localhost:7200 | View metrics, test queries, check targets |
| **Grafana** | http://localhost:7300 | Create dashboards, visualize metrics |
| **App Metrics** | http://localhost:7100/actuator/prometheus | Raw metrics from your app |
| **App Health** | http://localhost:7100/actuator/health | Application health status |

---

## 🎓 Learning Resources

- **Prometheus Basics:** https://prometheus.io/docs/introduction/overview/
- **PromQL Guide:** https://prometheus.io/docs/prometheus/latest/querying/basics/
- **Grafana Dashboards:** https://grafana.com/docs/grafana/latest/dashboards/
- **Micrometer Docs:** https://micrometer.io/docs/
- **Spring Boot Actuator:** https://spring.io/guides/gs/spring-boot-docker/

---

## 🚀 Summary

You now have a complete monitoring stack:

1. **Spring Boot app** generates metrics automatically
2. **Prometheus** collects and stores metrics every 15 seconds
3. **Grafana** visualizes metrics in beautiful dashboards
4. **Alerts** notify you when things go wrong

**Start here:**
1. Verify all services running ✅
2. Check metrics are flowing → Prometheus ✅
3. Open Grafana and create first dashboard 📊
4. Refer to existing guides for specific dashboards 📖

**Questions?** Check the troubleshooting section or review one of the detailed dashboard guides.

---

**Happy monitoring! 📊**
