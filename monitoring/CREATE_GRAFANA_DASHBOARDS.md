# Create Grafana Dashboards - Complete Guide

**Objective:** Create 3 professional dashboards for monitoring

**Time Required:** 20-30 minutes

**Status:** Ready to execute

---

## 📋 Dashboards to Create

1. **System Health Dashboard** - CPU, Memory, Disk, Network
2. **Database Performance Dashboard** - Connections, Query Performance
3. **Business Metrics Dashboard** - Orders, Books, Users

---

## Dashboard 1: System Health

### Step 1: Create Dashboard

1. Open Grafana: http://localhost:3000
2. Click `+` icon → `New Dashboard`
3. Click `Add an empty panel`

### Step 2: Add Panel 1 - CPU Usage

**Query:**
```
process_cpu_usage * 100
```

**Panel Settings:**
- Title: `CPU Usage`
- Unit: Percent (0-100)
- Thresholds: 
  - Green: 0-50%
  - Yellow: 50-80%
  - Red: 80-100%

### Step 3: Add Panel 2 - Memory Usage

**Query:**
```
(jvm_memory_usage_bytes{area="heap"} / jvm_memory_max_bytes{area="heap"}) * 100
```

**Panel Settings:**
- Title: `JVM Heap Memory Usage`
- Unit: Percent (0-100)
- Thresholds:
  - Green: 0-70%
  - Yellow: 70-85%
  - Red: 85-100%

### Step 4: Add Panel 3 - Thread Count

**Query:**
```
jvm_threads_live
```

**Panel Settings:**
- Title: `Active Threads`
- Unit: Short
- Show: Gauge

### Step 5: Add Panel 4 - Garbage Collection

**Query:**
```
increase(jvm_gc_pause_seconds_sum[5m])
```

**Panel Settings:**
- Title: `GC Pause Time (5m)`
- Unit: Seconds

### Step 6: Add Panel 5 - Application Uptime

**Query:**
```
process_uptime_seconds / 3600
```

**Panel Settings:**
- Title: `Application Uptime`
- Unit: Hours

### Step 7: Save Dashboard

1. Click `Save` button
2. Name: `System Health`
3. Click `Save`

---

## Dashboard 2: Database Performance

### Step 1: Create New Dashboard

1. Click `+` icon → `New Dashboard`
2. Click `Add an empty panel`

### Step 2: Add Panel 1 - Connection Pool Usage

**Query:**
```
hikaricp_connections_active / hikaricp_connections * 100
```

**Panel Settings:**
- Title: `Connection Pool Usage`
- Unit: Percent (0-100)
- Thresholds:
  - Green: 0-60%
  - Yellow: 60-80%
  - Red: 80-100%

### Step 3: Add Panel 2 - Available Connections

**Query:**
```
hikaricp_connections_available
```

**Panel Settings:**
- Title: `Available Connections`
- Unit: Short
- Alert: Red if < 2

### Step 4: Add Panel 3 - Database Query Time

**Query:**
```
histogram_quantile(0.95, rate(sql_session_open_connections_seconds_bucket[5m]))
```

**Panel Settings:**
- Title: `P95 Query Time`
- Unit: Seconds

### Step 5: Add Panel 4 - Connection Errors

**Query:**
```
rate(hikaricp_connections_acquire_seconds_count{result="fail"}[5m])
```

**Panel Settings:**
- Title: `Connection Errors/sec`
- Unit: Short

### Step 6: Add Panel 5 - Connection Pool Waiting

**Query:**
```
hikaricp_connection_acquire_millis{quantile="0.95"}
```

**Panel Settings:**
- Title: `P95 Connection Wait Time`
- Unit: Milliseconds

### Step 7: Save Dashboard

1. Click `Save`
2. Name: `Database Performance`
3. Click `Save`

---

## Dashboard 3: Business Metrics

### Step 1: Create New Dashboard

1. Click `+` icon → `New Dashboard`
2. Click `Add an empty panel`

### Step 2: Add Panel 1 - Total Requests (24h)

**Query:**
```
sum(increase(http_server_requests_seconds_count[24h]))
```

**Panel Settings:**
- Title: `Total Requests (24h)`
- Unit: Short
- Display: Stat

### Step 3: Add Panel 2 - Request Rate

**Query:**
```
sum(rate(http_server_requests_seconds_count[5m]))
```

**Panel Settings:**
- Title: `Request Rate (req/s)`
- Unit: Short
- Display: Graph

### Step 4: Add Panel 3 - Error Rate (24h)

**Query:**
```
sum(increase(http_server_requests_seconds_count{status=~"5.."}[24h])) / 
sum(increase(http_server_requests_seconds_count[24h])) * 100
```

**Panel Settings:**
- Title: `Error Rate % (24h)`
- Unit: Percent (0-100)

### Step 5: Add Panel 4 - API Response Time Distribution

**Query:**
```
histogram_quantile(0.95, rate(http_server_requests_seconds_bucket[5m]))
```

**Panel Settings:**
- Title: `P95 Response Time`
- Unit: Seconds

### Step 6: Add Panel 5 - Requests by Endpoint

**Query:**
```
sum(rate(http_server_requests_seconds_count[5m])) by (uri)
```

**Panel Settings:**
- Title: `Request Rate by Endpoint`
- Display: Table or Top 10

### Step 7: Add Panel 6 - Error Distribution

**Query:**
```
sum(rate(http_server_requests_seconds_count[5m])) by (status)
```

**Panel Settings:**
- Title: `Requests by Status Code`
- Display: Pie Chart

### Step 8: Save Dashboard

1. Click `Save`
2. Name: `Business Metrics`
3. Click `Save`

---

## ✅ Verification

After creating all 3 dashboards, you should see them listed:

1. Click the dashboard icon (left sidebar)
2. You should see:
   - Application Metrics
   - System Health
   - Database Performance
   - Business Metrics

---

## 📊 Dashboard Configuration Tips

### Panel Layout
- **2x2 layout:** 2 rows, 2 columns
- **2x1 layout:** Full width for graphs
- **1x1 layout:** Single metric

### Time Range
- Default: Last 1 hour
- For trends: Last 24 hours
- For spike analysis: Last 5 minutes

### Refresh Rate
- System metrics: 30 seconds
- Application metrics: 15 seconds
- Business metrics: 1 minute

---

## 🎨 Styling Tips

**Colors:**
- Green: Normal operation
- Yellow: Warning
- Red: Critical

**Units:**
- Percent (0-100) for usage
- Seconds for timings
- Short for counts
- req/s for rates

**Display Types:**
- Graph: Trends over time
- Stat: Current single value
- Gauge: 0-100% scale
- Table: Detailed data
- Pie Chart: Distribution

---

## 📚 Sample Queries Reference

**HTTP Metrics:**
```
http_server_requests_seconds_bucket
http_server_requests_seconds_count
http_server_requests_seconds_sum
```

**JVM Metrics:**
```
jvm_memory_usage_bytes
jvm_memory_max_bytes
jvm_threads_live
jvm_gc_pause_seconds_sum
process_cpu_usage
process_uptime_seconds
```

**Database Metrics:**
```
hikaricp_connections
hikaricp_connections_active
hikaricp_connections_available
hikaricp_connection_acquire_millis
```

---

## 🚀 Next Steps

After creating all 3 dashboards:

1. **Set as Home Dashboard**
   - Star your favorite dashboard
   - It will appear as default

2. **Share Dashboards**
   - Click `Share` button
   - Copy link to share with team

3. **Add Alerts** (Optional)
   - Click `Alert` tab in panel
   - Set thresholds
   - Configure notifications

4. **Export Dashboards** (Optional)
   - Click dashboard menu (top right)
   - Select `Export`
   - Save JSON for version control

---

**Ready to create your dashboards? Open http://localhost:3000 and start with Dashboard 1!** 🚀
