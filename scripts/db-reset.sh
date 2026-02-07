#!/bin/bash

# scripts/db-reset.sh - Database Reset and Docker Management
# Safely resets the database to a clean state
# Usage: ./scripts/db-reset.sh

set -e

DOCKER_CONTAINER="bookstore-mysql"
DOCKER_IMAGE="mysql:8.0"
DB_NAME="bookstore"
DB_USER="root"
DB_PASSWORD="${DB_PASSWORD:-}"
DB_PORT="3306"

# If a local .env file exists, source it so developers can create .env from .env.example
if [ -f ".env" ]; then
    # shellcheck disable=SC1091
    source .env
fi

# Fail early if DB_PASSWORD is not set
if [ -z "$DB_PASSWORD" ]; then
    echo "ERROR: DB_PASSWORD is not set. Create a .env file (copy .env.example) or export DB_PASSWORD in your shell."
    exit 1
fi

# Provide a default DB_USER if not set via env
DB_USER="${DB_USER:-root}"

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

echo -e "${BLUE}========================================${NC}"
echo -e "${BLUE}🔧 Bookstore Database Reset Tool${NC}"
echo -e "${BLUE}========================================${NC}"
echo ""

# ============================================
# Step 1: Check Docker
# ============================================
echo -e "${YELLOW}Step 1: Checking Docker status...${NC}"
if ! docker ps > /dev/null 2>&1; then
    echo -e "${RED}✗ Docker is not running${NC}"
    echo "Please start Docker and try again"
    exit 1
fi
echo -e "${GREEN}✓ Docker is running${NC}"
echo ""

# ============================================
# Step 2: Stop and remove existing container
# ============================================
echo -e "${YELLOW}Step 2: Cleaning up existing containers...${NC}"

if docker ps | grep -q "$DOCKER_CONTAINER"; then
    echo -e "  ⏹️  Stopping MySQL container..."
    docker stop "$DOCKER_CONTAINER" > /dev/null
    sleep 2
fi

if docker ps -a | grep -q "$DOCKER_CONTAINER"; then
    echo -e "  🗑️  Removing MySQL container..."
    docker rm "$DOCKER_CONTAINER" > /dev/null
fi

# Remove volume
if docker volume ls | grep -q starter_mysql_data; then
    echo -e "  🗑️  Removing MySQL data volume..."
    docker volume rm starter_mysql_data > /dev/null 2>&1 || true
fi

echo -e "${GREEN}✓ Cleanup complete${NC}"
echo ""

# ============================================
# Step 3: Start fresh MySQL container
# ============================================
echo -e "${YELLOW}Step 3: Starting fresh MySQL container...${NC}"
docker run -d \
    --name "$DOCKER_CONTAINER" \
    -e MYSQL_ROOT_PASSWORD="$DB_PASSWORD" \
    -e MYSQL_DATABASE="$DB_NAME" \
    -p "$DB_PORT":3306 \
    -v starter_mysql_data:/var/lib/mysql \
    "$DOCKER_IMAGE" \
    --default-authentication-plugin=mysql_native_password > /dev/null

echo -e "  🚀 Container started (ID: $DOCKER_CONTAINER)"
echo ""

# ============================================
# Step 4: Wait for MySQL to be ready
# ============================================
echo -e "${YELLOW}Step 4: Waiting for MySQL to become ready...${NC}"
WAIT_COUNTER=0
MAX_WAIT=30

while [ $WAIT_COUNTER -lt $MAX_WAIT ]; do
    if docker exec "$DOCKER_CONTAINER" mysql -u "$DB_USER" -p"$DB_PASSWORD" -e "SELECT 1" > /dev/null 2>&1; then
        echo -e "${GREEN}✓ MySQL is ready${NC}"
        break
    fi
    echo -n "."
    sleep 1
    WAIT_COUNTER=$((WAIT_COUNTER + 1))
done

if [ $WAIT_COUNTER -eq $MAX_WAIT ]; then
    echo ""
    echo -e "${RED}✗ MySQL failed to start after ${MAX_WAIT} seconds${NC}"
    exit 1
fi
echo ""

# ============================================
# Step 5: Verify database is clean
# ============================================
echo -e "${YELLOW}Step 5: Verifying database setup...${NC}"

TABLE_COUNT=$(docker exec "$DOCKER_CONTAINER" mysql -u "$DB_USER" -p"$DB_PASSWORD" \
    -D "$DB_NAME" -se "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema='$DB_NAME';" 2>/dev/null || echo "0")

if [ "$TABLE_COUNT" -eq 0 ]; then
    echo -e "${GREEN}✓ Database is clean and empty${NC}"
else
    echo -e "${YELLOW}⚠ Database has $TABLE_COUNT tables${NC}"
fi
echo ""

# ============================================
# Step 6: Summary
# ============================================
echo -e "${BLUE}========================================${NC}"
echo -e "${GREEN}✓ Database reset successful!${NC}"
echo -e "${BLUE}========================================${NC}"
echo ""
echo -e "${YELLOW}Next steps:${NC}"
echo "  1. ./gradlew clean build"
echo "  2. ./gradlew bootRun"
echo ""
echo -e "${YELLOW}Flyway will:${NC}"
echo "  • Create flyway_schema_history table"
echo "  • Run V1__create_tables.sql"
echo "  • Run V2__add_user_lock_columns.sql"
echo "  • Run V3__add_orders_inventory.sql"
echo "  • Application will start successfully"
echo ""
