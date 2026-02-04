# Monitoring Setup Guide

## Quick Start

### Start Full Stack with Monitoring
```bash
docker-compose -f docker-compose-monitoring.yml up -d
```

This will start:
- ✅ MySQL (port 3306)
- ✅ Spring Boot App (port 7100)
- ✅ Prometheus (port 7100)
- ✅ Grafana (port 3000)

### Verify Everything is Running
```bash
# Check application health
curl http://localhost:7100/actuator/health

# Check Prometheus scraping
curl http://localhost:7100/api/v1/targets

# Access Grafana
open http://localhost:7300
# Default: admin/admin
```

---

## Prometheus Setup

### Access Prometheus
- URL: `http://localhost:7100`
- Metrics endpoint: `http://localhost:7100/actuator/prometheus`

### Key Metrics to Explore

**HTTP Metrics:**
```
http_server_requests_seconds_bucket - Request latency
http_server_requests_seconds_count - Total requests
http_server_requests_seconds_sum - Total request time
```

**JVM Metrics:**
```
jvm_memory_usage_percent - Memory usage
jvm_threads_live - Active threads
jvm_gc_pause_seconds - Garbage collection pauses
```

**Database Metrics:**
```
hikaricp_connections - Connection pool status
hikaricp_connections_available - Available connections
```

### Query Examples

**Request rate per endpoint:**
```
sum(rate(http_server_requests_seconds_count[5m])) by (uri)
```

**Error rate:**
```
sum(rate(http_server_requests_seconds_count{status=~"5.."}[5m])) by (uri)
```

**P95 Response time:**
```
histogram_quantile(0.95, rate(http_server_requests_seconds_bucket[5m]))
```

**Memory usage trend:**
```
jvm_memory_usage_percent
```

---

## Grafana Setup

### Initial Access
1. Go to `http://localhost:7300`
2. Login: `admin` / `admin`
3. Change password on first login

### Add Prometheus Data Source
1. Click "Configuration" → "Data Sources"
2. Click "Add data source"
3. Select "Prometheus"
4. Set URL: `http://prometheus:9090`
5. Click "Save & Test"

### Import Dashboards

#### Spring Boot Application Dashboard
1. Click "+" → "Import"
2. Paste ID: `12900`
3. Select Prometheus data source
4. Click "Import"

#### Application Metrics Dashboard
1. Click "+" → "New Dashboard"
2. Click "Add an empty panel"
3. Add queries for your metrics
4. Save dashboard

### Example Panels

**Request Rate:**
```
sum(rate(http_server_requests_seconds_count[5m]))
```

**Error Rate:**
```
sum(rate(http_server_requests_seconds_count{status=~"5.."}[5m])) / 
sum(rate(http_server_requests_seconds_count[5m]))
```

**P95 Latency:**
```
histogram_quantile(0.95, rate(http_server_requests_seconds_bucket[5m]))
```

**JVM Heap Usage:**
```
jvm_memory_usage_bytes{area="heap"} / jvm_memory_max_bytes{area="heap"} * 100
```

**Active Connections:**
```
hikaricp_connections{pool="HikariPool-1"}
```

---

## Distributed Tracing (Optional)

### Install Jaeger Backend
```bash
docker run -d \
  --name jaeger \
  -p 6831:6831/udp \
  -p 16686:16686 \
  jaegertracing/all-in-one:latest
```

### Access Jaeger UI
- URL: `http://localhost:16686`
- Search for traces by service name: "bookstore"

### Configure Application
Add to `application-prod.yml`:
```yaml
spring:
  cloud:
    sleuth:
      sampler:
        probability: 0.1
      feign:
        enabled: true
      web:
        skip-pattern: /health|/metrics|/prometheus
```

---

## Alerting Setup

### Configure AlertManager (Optional)
```bash
# Create alertmanager.yml
docker run -d \
  --name alertmanager \
  -p 9093:9093 \
  -v /path/to/alertmanager.yml:/etc/alertmanager/alertmanager.yml \
  prom/alertmanager:latest
```

### Slack Integration
1. Create Slack Webhook URL
2. Update `alertmanager.yml`:
```yaml
global:
  resolve_timeout: 5m

route:
  receiver: 'slack'

receivers:
  - name: 'slack'
    slack_configs:
      - api_url: 'YOUR_WEBHOOK_URL'
        channel: '#alerts'
        title: 'Alert: {{ .GroupLabels.alertname }}'
```

### Email Integration
```yaml
receivers:
  - name: 'email'
    email_configs:
      - to: 'alerts@bookstore.com'
        from: 'prometheus@bookstore.com'
        smarthost: 'smtp.gmail.com:587'
        auth_username: 'your-email@gmail.com'
        auth_password: 'your-app-password'
```

---

## Maintenance

### Daily Checks
```bash
# Check Prometheus health
curl http://localhost:7100/-/healthy

# Check data ingestion
curl http://localhost:7100/api/v1/query?query=up

# View Grafana logs
docker logs bookstore-grafana
```

### Weekly Tasks
- Review alert frequency
- Analyze performance trends
- Check disk usage

### Monthly Tasks
- Tune alert thresholds
- Archive old data
- Update dashboards
- Review SLA compliance

---

## Troubleshooting

### Prometheus not scraping metrics
```bash
# Check targets
curl http://localhost:7100/api/v1/targets

# Check for configuration errors
docker logs bookstore-prometheus
```

### No data in Grafana
1. Verify Prometheus is scraping data
2. Check data source configuration
3. Verify queries are correct
4. Check time range selector

### High memory usage
```bash
# Reduce retention
# In prometheus.yml:
# --storage.tsdb.retention.time=7d  (instead of 15d)

# Or limit storage size:
# --storage.tsdb.retention.size=10GB
```

### Slow Grafana
1. Increase Grafana memory: `docker update -m 2g bookstore-grafana`
2. Reduce query frequency
3. Disable unused dashboards

---

## Production Checklist

- [ ] Configure persistent volumes for Prometheus and Grafana
- [ ] Set up AlertManager with Slack/PagerDuty
- [ ] Configure Jaeger for distributed tracing
- [ ] Set up daily backups of Grafana dashboards
- [ ] Configure log aggregation (ELK/Loki)
- [ ] Set up centralized alerting
- [ ] Document custom dashboards
- [ ] Train team on monitoring
- [ ] Establish on-call runbook
- [ ] Regular disaster recovery drills

---

## Additional Resources

- Prometheus Documentation: https://prometheus.io/docs
- Grafana Dashboard Library: https://grafana.com/grafana/dashboards
- Spring Boot Metrics: https://spring.io/guides/gs/metrics-monitoring/
- Jaeger Tracing: https://www.jaegertracing.io/docs/
