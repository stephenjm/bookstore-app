# Quick Dashboard Creation Reference

**Copy and paste these queries into Grafana panels**

---

## System Health Dashboard Queries

### CPU Usage
```
process_cpu_usage * 100
```
✓ Unit: Percent | ✓ Gauge | ✓ Alert: Red > 80%

### JVM Heap Memory
```
(jvm_memory_usage_bytes{area="heap"} / jvm_memory_max_bytes{area="heap"}) * 100
```
✓ Unit: Percent | ✓ Gauge | ✓ Alert: Red > 85%

### Active Threads
```
jvm_threads_live
```
✓ Unit: Short | ✓ Stat

### GC Pause Time
```
increase(jvm_gc_pause_seconds_sum[5m])
```
✓ Unit: Seconds | ✓ Graph

### Application Uptime
```
process_uptime_seconds / 3600
```
✓ Unit: Hours | ✓ Stat

---

## Database Performance Dashboard Queries

### Connection Pool Usage %
```
hikaricp_connections_active / hikaricp_connections * 100
```
✓ Unit: Percent | ✓ Gauge | ✓ Alert: Red > 80%

### Available Connections
```
hikaricp_connections_available
```
✓ Unit: Short | ✓ Alert: Red < 2

### P95 Query Time
```
histogram_quantile(0.95, rate(sql_session_open_connections_seconds_bucket[5m]))
```
✓ Unit: Seconds | ✓ Graph

### Connection Errors/sec
```
rate(hikaricp_connections_acquire_seconds_count{result="fail"}[5m])
```
✓ Unit: Short | ✓ Graph

### P95 Connection Wait
```
hikaricp_connection_acquire_millis{quantile="0.95"}
```
✓ Unit: Milliseconds | ✓ Graph

---

## Business Metrics Dashboard Queries

### Total Requests (24h)
```
sum(increase(http_server_requests_seconds_count[24h]))
```
✓ Unit: Short | ✓ Stat

### Request Rate
```
sum(rate(http_server_requests_seconds_count[5m]))
```
✓ Unit: req/s | ✓ Graph

### Error Rate %
```
sum(increase(http_server_requests_seconds_count{status=~"5.."}[24h])) / 
sum(increase(http_server_requests_seconds_count[24h])) * 100
```
✓ Unit: Percent | ✓ Graph | ✓ Alert: Red > 5%

### P95 Response Time
```
histogram_quantile(0.95, rate(http_server_requests_seconds_bucket[5m]))
```
✓ Unit: Seconds | ✓ Graph | ✓ Alert: Red > 1s

### Requests by Endpoint
```
sum(rate(http_server_requests_seconds_count[5m])) by (uri)
```
✓ Display: Table | ✓ Limit: Top 10

### Status Code Distribution
```
sum(rate(http_server_requests_seconds_count[5m])) by (status)
```
✓ Display: Pie Chart

---

## Quick Steps

1. Open: http://localhost:3000
2. Click `+` → `New Dashboard`
3. Click `Add an empty panel`
4. Paste query above
5. Click `Apply`
6. Repeat for each panel
7. Click `Save` and name dashboard

---

## Time Ranges to Use

- **5m** - Real-time, last 5 minutes
- **1h** - Current hour, trends
- **24h** - Daily, aggregate metrics
- **7d** - Weekly trends

---

## Common Units

- `Percent (0-100)` - Usage percentages
- `Seconds` - Duration metrics
- `Milliseconds` - Response times
- `Short` - Counts, rates
- `req/s` - Requests per second

---

**Start creating: http://localhost:3000** 🚀
