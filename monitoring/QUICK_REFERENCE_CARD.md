# Prometheus & Grafana Quick Reference Card

A quick lookup guide for common operations and configurations.

---

## 🚀 Quick Start (Copy & Paste Commands)

### **Start Monitoring Stack**
```bash
docker-compose -f docker-compose-monitoring.yml up -d
```

### **Check All Services Running**
```bash
docker-compose -f docker-compose-monitoring.yml ps
```

### **View Logs**
```bash
# All services
docker-compose -f docker-compose-monitoring.yml logs -f

# Specific service
docker-compose -f docker-compose-monitoring.yml logs -f prometheus
docker-compose -f docker-compose-monitoring.yml logs -f grafana
docker-compose -f docker-compose-monitoring.yml logs -f app
```

### **Stop Everything**
```bash
docker-compose -f docker-compose-monitoring.yml down
```

### **Stop & Delete All Data**
```bash
docker-compose -f docker-compose-monitoring.yml down -v
```

---

## 🌐 Access URLs

| Service | URL | Username | Password |
|---------|-----|----------|----------|
| **Prometheus** | http://localhost:7200 | N/A | N/A |
| **Grafana** | http://localhost:3000 | admin | admin |
| **App Metrics** | http://localhost:7100/actuator/prometheus | N/A | N/A |
| **App Health** | http://localhost:7100/actuator/health | N/A | N/A |
| **MySQL** | localhost:3306 | root | password |

---

## 📊 Key Prometheus URLs

| Task | URL |
|------|-----|
| **View Targets** | http://localhost:7200/targets |
| **View Alerts** | http://localhost:7200/alerts |
| **Query Metrics** | http://localhost:7200/graph |
| **Health Check** | http://localhost:7200/-/healthy |
| **Configuration** | http://localhost:7200/config |

---

## 🔍 Common PromQL Queries

### **Application Health**
```promql
# Is app up?
up{job="bookstore-app"}

# Error rate (last 5 minutes)
sum(rate(http_requests_total{status=~"5.."}[5m])) / sum(rate(http_requests_total[5m]))

# P95 response time (last 5 minutes)
histogram_quantile(0.95, rate(http_server_requests_seconds_bucket[5m]))
```

### **Database**
```promql
# Active connections
hikaricp_connections_active

# Available connections
hikaricp_connections_available

# Connection pool usage %
hikaricp_connections_active / hikaricp_connections * 100
```

### **JVM Memory**
```promql
# Heap memory usage (bytes)
jvm_memory_used_bytes{area="heap"}

# Heap memory max (bytes)
jvm_memory_max_bytes{area="heap"}

# Memory usage %
(jvm_memory_used_bytes{area="heap"} / jvm_memory_max_bytes{area="heap"}) * 100

# Non-heap memory
jvm_memory_used_bytes{area="nonheap"}
```

### **CPU & Threads**
```promql
# CPU usage
process_cpu_usage

# Active threads
jvm_threads_live

# Thread peak
jvm_threads_peak
```

### **HTTP Requests**
```promql
# Request count per second (last hour)
rate(http_requests_total[1h])

# Requests by endpoint
sum by (endpoint) (rate(http_requests_total[5m]))

# Requests by status
sum by (status) (rate(http_requests_total[5m]))
```

---

## ⚠️ Alert Rules Summary

| Alert Name | Severity | Condition | Duration | Actions |
|------------|----------|-----------|----------|---------|
| **ApplicationDown** | CRITICAL | App not responding | > 1m | Page on-call |
| **HighErrorRate** | CRITICAL | Error rate > 5% | > 5m | Page on-call |
| **HighResponseTime** | WARNING | P95 latency > 1s | > 5m | Investigate, scale |
| **DatabaseConnectionPoolLow** | WARNING | < 2 connections free | > 2m | Investigate pool |
| **HighMemoryUsage** | WARNING | JVM > 90% | > 5m | Check for leaks, scale |
| **HighCPUUsage** | WARNING | CPU > 80% | > 5m | Scale horizontally |
| **DiskSpaceRunningOut** | WARNING | Disk < 10% free | > 5m | Clean up, expand disk |

---

## 🔧 Configuration Files Quick Reference

### **prometheus.yml**
- **Location:** `/monitoring/prometheus.yml`
- **Scrape interval:** 15s (change if needed, but 15s is recommended)
- **Data retention:** 15 days (in docker-compose command)
- **Targets:** Defined in `scrape_configs` section
- **Alerts:** Loaded from `rule_files` → `alerts.yml`

### **alerts.yml**
- **Location:** `/monitoring/alerts.yml`
- **Group interval:** 30s (how often to evaluate rules)
- **7 alert rules:** ApplicationDown, HighErrorRate, HighResponseTime, etc.
- **Severity levels:** critical (immediate), warning (soon)
- **Duration:** Each alert has a "for" value to prevent false positives

### **docker-compose-monitoring.yml**
- **Location:** `docker-compose-monitoring.yml` (root)
- **4 services:** MySQL, App, Prometheus, Grafana
- **Ports:** 3306 (MySQL), 8081 (App), 9090 (Prometheus), 3000 (Grafana)
- **Volumes:** mysql_data, prometheus_data, grafana_data
- **Dependencies:** App waits for MySQL, Prometheus waits for App, Grafana waits for Prometheus

---

## 🐛 Troubleshooting Quick Fixes

### **Prometheus shows "DOWN" for app**
```bash
# Check app is running
docker-compose -f docker-compose-monitoring.yml ps app

# Test metrics endpoint
curl http://localhost:7100/actuator/prometheus

# Check logs
docker logs bookstore-app
```

### **Grafana shows "No data"**
```bash
# Wait 30 seconds (Prometheus needs time to collect)
sleep 30

# Test Prometheus has data
curl http://localhost:7200/api/v1/query?query=up

# Check datasource in Grafana UI
http://localhost:3000 → Configuration → Data Sources → Prometheus → Test
```

### **Alerts not showing**
```bash
# Check Prometheus UI
http://localhost:7200/alerts

# Check alerts.yml syntax
docker exec bookstore-prometheus cat /etc/prometheus/alerts.yml

# Restart Prometheus
docker-compose -f docker-compose-monitoring.yml restart prometheus
```

### **Can't access Grafana**
```bash
# Check Grafana is running
docker-compose -f docker-compose-monitoring.yml ps grafana

# Check logs
docker logs bookstore-grafana

# Restart
docker-compose -f docker-compose-monitoring.yml restart grafana
```

---

## 📈 Metric Types

| Type | Description | Example |
|------|-------------|---------|
| **Counter** | Always increasing (never decreases) | http_requests_total |
| **Gauge** | Can go up or down | jvm_memory_used_bytes |
| **Histogram** | Distribution of values in buckets | http_server_requests_seconds_bucket |
| **Summary** | Percentile distribution | Request latency percentiles |

---

## 💡 PromQL Tips

### **Time Ranges**
- `[1m]` = last 1 minute
- `[5m]` = last 5 minutes
- `[1h]` = last 1 hour
- `[1d]` = last 1 day

### **Rate Function**
```promql
rate(metric[5m])  # Average rate per second over 5 minutes
```

### **Aggregations**
```promql
sum(metric)              # Sum all values
avg(metric)              # Average
max(metric)              # Maximum
count(metric)            # Count of values

sum by (label) (metric)  # Sum grouped by label
```

### **Label Matching**
```promql
metric{label="value"}         # Exact match
metric{label=~"value.*"}      # Regex match
metric{status=~"5.."}         # Match 5xx status codes
```

---

## 🔄 Common Workflows

### **Create a New Dashboard**
1. Open Grafana: http://localhost:3000
2. Click "+" → "Dashboard"
3. Click "Add Panel"
4. Enter PromQL query (use CHEATSHEET)
5. Choose visualization type (graph, gauge, stat, etc.)
6. Save dashboard

### **Add New Alert Rule**
1. Edit `monitoring/alerts.yml`
2. Add new alert in `rules` section
3. Save file
4. Restart Prometheus: `docker-compose -f docker-compose-monitoring.yml restart prometheus`
5. Verify in Prometheus UI: http://localhost:7200/alerts

### **Change Scrape Interval**
1. Edit `monitoring/prometheus.yml`
2. Change `scrape_interval` value (e.g., 30s instead of 15s)
3. Restart Prometheus: `docker-compose -f docker-compose-monitoring.yml restart prometheus`
4. Note: Less frequent = less storage, more stale data

### **Increase Data Retention**
1. Edit `docker-compose-monitoring.yml`
2. In Prometheus command, change `--storage.tsdb.retention.time=15d` to desired value (e.g., 30d)
3. Restart Prometheus: `docker-compose -f docker-compose-monitoring.yml restart prometheus`

---

## 🎯 Performance Tuning

### **High CPU Usage from Prometheus**
- **Cause:** High scrape frequency or complex alert rules
- **Fix:** Increase `scrape_interval` from 15s to 30s

### **High Disk Usage from Prometheus**
- **Cause:** Metrics retained too long
- **Fix:** Reduce `retention.time` from 15d to 7d or 3d

### **Grafana Dashboard Slow**
- **Cause:** Panel refreshing too frequently or querying too much data
- **Fix:** Increase panel refresh interval or query a smaller time range

---

## 🔐 Security Notes

### **Default Credentials**
- **Grafana:** admin/admin (CHANGE IN PRODUCTION!)
- **MySQL:** root/password (CHANGE IN PRODUCTION!)

### **Prometheus & Grafana**
- Both accessible on localhost only (no external network exposure)
- Configure firewall rules if accessing from outside localhost

### **Best Practices**
- Change default credentials before production
- Enable authentication in Grafana
- Restrict Prometheus UI access
- Use API tokens instead of passwords for integrations

---

## 📚 Documentation Hierarchy

1. **Start here:** `PROMETHEUS_GRAFANA_ONBOARDING.md` (Beginner-friendly overview)
2. **Quick reference:** This document (Common commands & queries)
3. **Configuration help:** Comments in config files (Details about each setting)
4. **Dashboard creation:** `CREATE_GRAFANA_DASHBOARDS.md` (Step-by-step)
5. **Query examples:** `DASHBOARD_QUERIES_CHEATSHEET.md` (Copy-paste queries)

---

## 🆘 Need Help?

| Issue | Reference |
|-------|-----------|
| **Don't understand architecture?** | PROMETHEUS_GRAFANA_ONBOARDING.md → Architecture section |
| **Service won't start?** | docker-compose-monitoring.yml comments |
| **Metric not scraped?** | prometheus.yml comments + Troubleshooting section |
| **Alert not firing?** | alerts.yml comments + ⚠️ Alert Rules Summary |
| **Can't create dashboard?** | CREATE_GRAFANA_DASHBOARDS.md |
| **Need a query?** | DASHBOARD_QUERIES_CHEATSHEET.md |
| **Can't access service?** | 🌐 Access URLs section above |

---

**Last Updated:** February 2, 2025  
**Version:** 1.0
