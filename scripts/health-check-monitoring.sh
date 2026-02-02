#!/bin/bash

################################################################################
# Monitoring Stack Health Check Script
################################################################################
# Purpose: Verify all components of the Prometheus/Grafana monitoring stack
# Usage: ./health-check.sh
# Output: Detailed report of health status for each service
################################################################################

set -e

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Counters
PASSED=0
FAILED=0
WARNINGS=0

echo -e "${BLUE}=================================================================================${NC}"
echo -e "${BLUE}             MONITORING STACK HEALTH CHECK - $(date '+%Y-%m-%d %H:%M:%S')${NC}"
echo -e "${BLUE}=================================================================================${NC}"
echo ""

################################################################################
# Helper Functions
################################################################################

check_service_running() {
    local service_name=$1
    local container_name=$2

    echo -n "Checking $service_name... "

    if docker ps --filter "name=$container_name" --filter "status=running" | grep -q "$container_name"; then
        echo -e "${GREEN}✓ Running${NC}"
        ((PASSED++))
        return 0
    else
        echo -e "${RED}✗ Not running${NC}"
        ((FAILED++))
        return 1
    fi
}

check_port_open() {
    local service_name=$1
    local port=$2
    local host=${3:-localhost}

    echo -n "Checking $service_name port $port... "

    if timeout 5 bash -c "</dev/tcp/$host/$port" 2>/dev/null; then
        echo -e "${GREEN}✓ Open${NC}"
        ((PASSED++))
        return 0
    else
        echo -e "${RED}✗ Closed${NC}"
        ((FAILED++))
        return 1
    fi
}

check_http_endpoint() {
    local service_name=$1
    local url=$2
    local expected_status=${3:-200}

    echo -n "Checking $service_name... "

    http_code=$(curl -s -o /dev/null -w "%{http_code}" "$url" 2>/dev/null || echo "000")

    if [ "$http_code" -eq "$expected_status" ]; then
        echo -e "${GREEN}✓ HTTP $http_code${NC}"
        ((PASSED++))
        return 0
    else
        echo -e "${RED}✗ HTTP $http_code (expected $expected_status)${NC}"
        ((FAILED++))
        return 1
    fi
}

check_container_health() {
    local container_name=$1

    echo -n "Checking $container_name health status... "

    health_status=$(docker inspect --format='{{.State.Health.Status}}' "$container_name" 2>/dev/null || echo "unknown")

    if [ "$health_status" = "healthy" ]; then
        echo -e "${GREEN}✓ Healthy${NC}"
        ((PASSED++))
        return 0
    elif [ "$health_status" = "starting" ]; then
        echo -e "${YELLOW}⊙ Starting${NC}"
        ((WARNINGS++))
        return 0
    else
        echo -e "${RED}✗ Unhealthy ($health_status)${NC}"
        ((FAILED++))
        return 1
    fi
}

################################################################################
# 1. DOCKER & CONTAINER STATUS
################################################################################

echo -e "${BLUE}[1] Docker & Container Status${NC}"
echo "─────────────────────────────────────────────────────────────────────────────"

check_service_running "MySQL" "bookstore-mysql"
check_container_health "bookstore-mysql"

check_service_running "Spring Boot App" "bookstore-app"
check_container_health "bookstore-app"

check_service_running "Prometheus" "bookstore-prometheus"
check_container_health "bookstore-prometheus"

check_service_running "Grafana" "bookstore-grafana"
check_container_health "bookstore-grafana"

echo ""

################################################################################
# 2. NETWORK CONNECTIVITY
################################################################################

echo -e "${BLUE}[2] Network Connectivity${NC}"
echo "─────────────────────────────────────────────────────────────────────────────"

check_port_open "MySQL" "3306"
check_port_open "Spring Boot App" "8080"
check_port_open "Prometheus" "9090"
check_port_open "Grafana" "3000"

echo ""

################################################################################
# 3. HTTP ENDPOINTS
################################################################################

echo -e "${BLUE}[3] HTTP Endpoints${NC}"
echo "─────────────────────────────────────────────────────────────────────────────"

check_http_endpoint "App Health" "http://localhost:8081/actuator/health" 200
check_http_endpoint "App Metrics" "http://localhost:8081/actuator/prometheus" 200
check_http_endpoint "Prometheus Health" "http://localhost:9090/-/healthy" 200
check_http_endpoint "Grafana Health" "http://localhost:3000/api/health" 200

echo ""

################################################################################
# 4. PROMETHEUS TARGETS
################################################################################

echo -e "${BLUE}[4] Prometheus Targets${NC}"
echo "─────────────────────────────────────────────────────────────────────────────"

echo -n "Checking Prometheus targets... "

target_response=$(curl -s "http://localhost:9090/api/v1/targets" 2>/dev/null || echo "{}")

if echo "$target_response" | grep -q '"state":"up"'; then
    echo -e "${GREEN}✓ Targets UP${NC}"
    ((PASSED++))
else
    echo -e "${RED}✗ No UP targets${NC}"
    ((FAILED++))
fi

# Count active targets
active_targets=$(echo "$target_response" | grep -o '"state":"up"' | wc -l)
echo "  Active targets: $active_targets"

echo ""

################################################################################
# 5. PROMETHEUS ALERTS
################################################################################

echo -e "${BLUE}[5] Prometheus Alerts${NC}"
echo "─────────────────────────────────────────────────────────────────────────────"

echo -n "Checking alert rules... "

alerts_response=$(curl -s "http://localhost:9090/api/v1/rules" 2>/dev/null || echo "{}")

if echo "$alerts_response" | grep -q '"name"'; then
    alert_count=$(echo "$alerts_response" | grep -o '"name"' | wc -l)
    echo -e "${GREEN}✓ $alert_count rules loaded${NC}"
    ((PASSED++))
else
    echo -e "${RED}✗ No alert rules loaded${NC}"
    ((FAILED++))
fi

echo ""

################################################################################
# 6. METRICS COLLECTION
################################################################################

echo -e "${BLUE}[6] Metrics Collection${NC}"
echo "─────────────────────────────────────────────────────────────────────────────"

echo -n "Checking metrics endpoint response... "

metrics_count=$(curl -s "http://localhost:8081/actuator/prometheus" 2>/dev/null | grep -c '^[a-z]' || echo 0)

if [ "$metrics_count" -gt 100 ]; then
    echo -e "${GREEN}✓ $metrics_count metrics${NC}"
    ((PASSED++))
elif [ "$metrics_count" -gt 10 ]; then
    echo -e "${YELLOW}⊙ $metrics_count metrics (low)${NC}"
    ((WARNINGS++))
else
    echo -e "${RED}✗ $metrics_count metrics (expected >100)${NC}"
    ((FAILED++))
fi

echo ""

################################################################################
# 7. GRAFANA DATASOURCES
################################################################################

echo -e "${BLUE}[7] Grafana Datasources${NC}"
echo "─────────────────────────────────────────────────────────────────────────────"

echo -n "Checking Prometheus datasource... "

# Note: This requires Grafana admin API key, skipping for now
echo -e "${YELLOW}⊙ Requires API key (manual check recommended)${NC}"
((WARNINGS++))

echo ""

################################################################################
# 8. DISK SPACE
################################################################################

echo -e "${BLUE}[8] Disk Space${NC}"
echo "─────────────────────────────────────────────────────────────────────────────"

echo -n "Checking disk space... "

# Get disk usage percentage
disk_usage=$(df / | awk 'NR==2 {print $5}' | sed 's/%//')

if [ "$disk_usage" -lt 80 ]; then
    echo -e "${GREEN}✓ $disk_usage% used${NC}"
    ((PASSED++))
elif [ "$disk_usage" -lt 90 ]; then
    echo -e "${YELLOW}⊙ $disk_usage% used (warning)${NC}"
    ((WARNINGS++))
else
    echo -e "${RED}✗ $disk_usage% used (critical)${NC}"
    ((FAILED++))
fi

echo ""

################################################################################
# 9. DOCKER VOLUME STATUS
################################################################################

echo -e "${BLUE}[9] Docker Volumes${NC}"
echo "─────────────────────────────────────────────────────────────────────────────"

echo "Checking volume status..."

if docker volume ls | grep -q "mysql_data"; then
    echo -e "  ${GREEN}✓ mysql_data${NC}"
    ((PASSED++))
else
    echo -e "  ${RED}✗ mysql_data missing${NC}"
    ((FAILED++))
fi

if docker volume ls | grep -q "prometheus_data"; then
    echo -e "  ${GREEN}✓ prometheus_data${NC}"
    ((PASSED++))
else
    echo -e "  ${RED}✗ prometheus_data missing${NC}"
    ((FAILED++))
fi

if docker volume ls | grep -q "grafana_data"; then
    echo -e "  ${GREEN}✓ grafana_data${NC}"
    ((PASSED++))
else
    echo -e "  ${RED}✗ grafana_data missing${NC}"
    ((FAILED++))
fi

echo ""

################################################################################
# 10. RESOURCE UTILIZATION
################################################################################

echo -e "${BLUE}[10] Resource Utilization${NC}"
echo "─────────────────────────────────────────────────────────────────────────────"

echo "CPU Usage:"
docker stats --no-stream --format "table {{.Container}}\t{{.CPUPerc}}" | head -5

echo ""
echo "Memory Usage:"
docker stats --no-stream --format "table {{.Container}}\t{{.MemUsage}}" | head -5

echo ""

################################################################################
# SUMMARY
################################################################################

echo -e "${BLUE}=================================================================================${NC}"
echo -e "${BLUE}                              HEALTH CHECK SUMMARY${NC}"
echo -e "${BLUE}=================================================================================${NC}"

TOTAL=$((PASSED + FAILED + WARNINGS))

echo -e "Total Checks: $TOTAL"
echo -e "  ${GREEN}Passed: $PASSED${NC}"
echo -e "  ${YELLOW}Warnings: $WARNINGS${NC}"
echo -e "  ${RED}Failed: $FAILED${NC}"

echo ""

if [ $FAILED -eq 0 ] && [ $WARNINGS -eq 0 ]; then
    echo -e "${GREEN}✓ All checks passed! Monitoring stack is healthy.${NC}"
    exit 0
elif [ $FAILED -eq 0 ]; then
    echo -e "${YELLOW}⊙ All critical checks passed, but some warnings present.${NC}"
    exit 0
else
    echo -e "${RED}✗ Some checks failed. Please review issues above.${NC}"
    exit 1
fi
