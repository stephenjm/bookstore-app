# Monitoring & Observability

## Overview
This document outlines the monitoring, observability, and metrics strategy for the Bookstore application.

## Architecture

```
Application Metrics
       ↓
  Micrometer (metrics abstraction)
       ↓
  Prometheus (metrics storage)
       ↓
  Grafana (visualization)
       ↓
  Alerts (PagerDuty/Email)
```

## Components

### 1. Application Metrics (Micrometer)
Spring Boot Actuator provides built-in metrics via Micrometer:
- **JVM Metrics:** Memory, GC, threads
- **HTTP Metrics:** Requests, response times, errors
- **Database Metrics:** Connection pool, query performance
- **Custom Metrics:** Business-specific metrics

### 2. Prometheus
- Metrics scraping every 15 seconds
- Time-series database
- Built-in alerting rules
- Retention: 15 days

### 3. Grafana Dashboards
- System health dashboard
- Application performance dashboard
- Business metrics dashboard
- Database performance dashboard

### 4. Structured Logging
- JSON formatted logs
- Correlation IDs for tracing
- Centralized log aggregation
- Retention: 30 days

### 5. Distributed Tracing (Future)
- Spring Cloud Sleuth
- Jaeger backend
- Request tracing across services

## Metrics Collection

### Key Metrics to Track

**System Health:**
- Application uptime
- CPU usage
- Memory usage
- Disk usage
- JVM garbage collection

**HTTP Performance:**
- Request count
- Response time (p50, p95, p99)
- Error rate by status code
- Requests per second

**Database:**
- Connection pool active connections
- Query execution time
- Connection errors
- Connection wait time

**Business Metrics:**
- Orders created per minute
- Books sold per hour
- Average order value
- User registration rate
- Failed transactions

## Alerting Strategy

### Alert Rules

**Critical (Immediate Action):**
```
- Application down (uptime < 1 minute)
- Error rate > 5%
- Database connection errors
- Disk usage > 90%
- Memory usage > 95%
```

**Warning (Within 1 hour):**
```
- Response time p95 > 1000ms
- Request queue building up
- CPU usage > 80%
- Memory usage > 85%
```

**Info (Monitor):**
```
- Slow queries (> 500ms)
- High GC pause time
- Unusual traffic patterns
```

### Alert Destinations
- PagerDuty (critical)
- Slack (warning/info)
- Email (daily digest)

## Logging Strategy

### Log Levels

**TRACE:** Very detailed diagnostic information
**DEBUG:** Detailed information for debugging
**INFO:** Application state transitions, deployments
**WARN:** Potential issues, deprecated usage
**ERROR:** Error conditions that need attention
**FATAL:** Application failure

### Log Format (JSON)
```json
{
  "timestamp": "2025-01-15T10:30:00Z",
  "level": "ERROR",
  "logger": "com.bookstore.service.OrderService",
  "message": "Failed to process order",
  "error": "DatabaseException",
  "correlation_id": "req-12345",
  "user_id": "user-789",
  "duration_ms": 125
}
```

### Log Retention
- Application logs: 30 days
- Audit logs: 90 days
- Error logs: 60 days

## Health Checks

### Liveness Probe
- Application is running
- Endpoint: `/actuator/health/liveness`
- Failure action: Restart container

### Readiness Probe
- Application is ready to accept traffic
- Checks: Database connection, required services
- Endpoint: `/actuator/health/readiness`
- Failure action: Remove from load balancer

### Custom Health Indicators
- Database connectivity
- External service availability
- Cache availability

## Performance Monitoring

### SLA Targets
- P99 response time: < 500ms
- Error rate: < 0.5%
- Uptime: 99.9%

### Performance Baselines
- Normal request rate: 100 req/s
- Peak traffic: 300 req/s
- Database pool usage: 20-30%

## Maintenance

### Daily
- Review error logs
- Check alert frequency
- Monitor disk usage

### Weekly
- Review performance trends
- Analyze slow queries
- Check backup status

### Monthly
- Tune alert thresholds
- Review and archive old logs
- Update runbooks
- Capacity planning

## Tools & Stack

| Tool | Purpose | Version |
|------|---------|---------|
| Micrometer | Metrics abstraction | Auto-managed by Spring |
| Prometheus | Metrics storage | Latest |
| Grafana | Visualization | Latest |
| ELK Stack | Log aggregation | Latest |
| Spring Cloud Sleuth | Distributed tracing | Optional |
| Jaeger | Trace backend | Optional |

## Integration Guide

See `docs/operations/MONITORING_SETUP.md` for detailed setup instructions.
