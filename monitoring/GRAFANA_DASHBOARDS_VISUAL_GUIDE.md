# Create Grafana Dashboards - Visual Step-by-Step Guide

**Time to complete all 3 dashboards: 20-30 minutes**

---

## Getting Started

### Step 1: Open Grafana

```bash
open http://localhost:3000
```

**Expected:** Grafana login page  
**Login:** admin / admin

---

## Dashboard 1: System Health (5-7 minutes)

### Create Dashboard

```
Click: + icon (left sidebar)
     ↓
Click: New Dashboard
     ↓
Click: Add an empty panel
```

### Panel 1: CPU Usage

| Setting | Value |
|---------|-------|
| Query | `process_cpu_usage * 100` |
| Title | CPU Usage |
| Unit | Percent (0-100) |
| Visualization | Gauge |
| Min | 0 |
| Max | 100 |
| Alert Threshold | Red > 80 |

**Steps:**
1. Copy query into query field
2. Click "Apply"
3. Set title in Panel options
4. Set unit in Field options
5. Click "Save"

### Panel 2: Memory Usage

| Setting | Value |
|---------|-------|
| Query | `(jvm_memory_usage_bytes{area="heap"} / jvm_memory_max_bytes{area="heap"}) * 100` |
| Title | JVM Memory |
| Unit | Percent (0-100) |
| Visualization | Gauge |
| Alert | Red > 85 |

### Panel 3: Threads

| Setting | Value |
|---------|-------|
| Query | `jvm_threads_live` |
| Title | Active Threads |
| Unit | Short |
| Visualization | Stat |

### Panel 4: GC Pause Time

| Setting | Value |
|---------|-------|
| Query | `increase(jvm_gc_pause_seconds_sum[5m])` |
| Title | GC Pause (5m) |
| Unit | Seconds |
| Visualization | Graph |

### Panel 5: Uptime

| Setting | Value |
|---------|-------|
| Query | `process_uptime_seconds / 3600` |
| Title | Uptime |
| Unit | Hours |
| Visualization | Stat |

### Save Dashboard

```
Click: Save button (top right)
Enter: System Health
Click: Save
```

---

## Dashboard 2: Database Performance (5-7 minutes)

### Create New Dashboard

```
Click: + icon
     ↓
Click: New Dashboard
     ↓
Click: Add an empty panel
```

### Panel 1: Connection Pool Usage

| Setting | Value |
|---------|-------|
| Query | `hikaricp_connections_active / hikaricp_connections * 100` |
| Title | Connection Pool % |
| Unit | Percent |
| Visualization | Gauge |
| Alert | Red > 80 |

### Panel 2: Available Connections

| Setting | Value |
|---------|-------|
| Query | `hikaricp_connections_available` |
| Title | Available Connections |
| Unit | Short |
| Visualization | Stat |
| Alert | Red < 2 |

### Panel 3: Query Performance

| Setting | Value |
|---------|-------|
| Query | `histogram_quantile(0.95, rate(sql_session_open_connections_seconds_bucket[5m]))` |
| Title | P95 Query Time |
| Unit | Seconds |
| Visualization | Graph |

### Panel 4: Connection Errors

| Setting | Value |
|---------|-------|
| Query | `rate(hikaricp_connections_acquire_seconds_count{result="fail"}[5m])` |
| Title | Connection Errors/sec |
| Unit | Short |
| Visualization | Graph |

### Panel 5: Wait Time

| Setting | Value |
|---------|-------|
| Query | `hikaricp_connection_acquire_millis{quantile="0.95"}` |
| Title | P95 Wait Time |
| Unit | Milliseconds |
| Visualization | Graph |

### Save Dashboard

```
Click: Save
Enter: Database Performance
Click: Save
```

---

## Dashboard 3: Business Metrics (5-8 minutes)

### Create New Dashboard

```
Click: + icon
     ↓
Click: New Dashboard
     ↓
Click: Add an empty panel
```

### Panel 1: Total Requests (24h)

| Setting | Value |
|---------|-------|
| Query | `sum(increase(http_server_requests_seconds_count[24h]))` |
| Title | Total Requests (24h) |
| Unit | Short |
| Visualization | Stat |

### Panel 2: Request Rate

| Setting | Value |
|---------|-------|
| Query | `sum(rate(http_server_requests_seconds_count[5m]))` |
| Title | Request Rate |
| Unit | req/s |
| Visualization | Graph |

### Panel 3: Error Rate

| Setting | Value |
|---------|-------|
| Query | `sum(increase(http_server_requests_seconds_count{status=~"5.."}[24h])) / sum(increase(http_server_requests_seconds_count[24h])) * 100` |
| Title | Error Rate % (24h) |
| Unit | Percent |
| Visualization | Graph |
| Alert | Red > 5% |

### Panel 4: P95 Response Time

| Setting | Value |
|---------|-------|
| Query | `histogram_quantile(0.95, rate(http_server_requests_seconds_bucket[5m]))` |
| Title | P95 Response Time |
| Unit | Seconds |
| Visualization | Graph |
| Alert | Red > 1s |

### Panel 5: Endpoints Table

| Setting | Value |
|---------|-------|
| Query | `sum(rate(http_server_requests_seconds_count[5m])) by (uri)` |
| Title | Request Rate by Endpoint |
| Visualization | Table |
| Limit | 10 rows |

### Panel 6: Status Distribution

| Setting | Value |
|---------|-------|
| Query | `sum(rate(http_server_requests_seconds_count[5m])) by (status)` |
| Title | Requests by Status |
| Visualization | Pie Chart |

### Save Dashboard

```
Click: Save
Enter: Business Metrics
Click: Save
```

---

## ✅ Verification

After creating all 3 dashboards:

1. Click **Dashboards** icon (left sidebar)
2. You should see:
   - ✅ Application Metrics
   - ✅ System Health
   - ✅ Database Performance
   - ✅ Business Metrics

3. Click each to verify data is displaying

---

## 📊 Layout Tips

**For each dashboard:**
- **Row 1:** 2 columns (2 panels side-by-side)
- **Row 2:** 2 columns
- **Row 3:** 1 column (full width)

**Panel Sizing:**
- Gauges: Small (1/2 width)
- Stats: Small (1/4 width)
- Graphs: Medium (1/2 width)
- Tables: Large (full width)

---

## 🎨 Customization

### Change Colors

1. Click panel title → Edit
2. Go to "Overrides" tab
3. Add color override by status

### Add Alerts

1. Click panel → Edit
2. Click "Alert" tab
3. Set condition
4. Set notification channel

### Export Dashboard

1. Click dashboard menu (top right)
2. Select "Export"
3. Save JSON file

---

## 🚀 Time Estimate

| Task | Time |
|------|------|
| Dashboard 1 | 5-7 min |
| Dashboard 2 | 5-7 min |
| Dashboard 3 | 5-8 min |
| Customization | 3-5 min |
| **Total** | **20-30 min** |

---

**Start now: http://localhost:3000** 🎨
