#!/bin/bash

# Bookstore V2 API - Development Startup Script
# This script starts MySQL in Docker and runs the Spring Boot application

set -e

echo "=========================================="
echo "  Bookstore V2 API - Development Setup"
echo "=========================================="
echo ""

# Check if Docker is running
echo "✓ Checking Docker..."
if ! docker info > /dev/null 2>&1; then
    echo "❌ Docker is not running. Please start Docker and try again."
    exit 1
fi
echo "  Docker is running ✓"
echo ""

# Start MySQL
echo "✓ Starting MySQL..."
docker-compose -f docker-compose-dev.yml up -d
echo "  MySQL container started ✓"
echo ""

# Wait for MySQL to be ready
echo "✓ Waiting for MySQL to be ready..."
sleep 15
echo "  MySQL is ready ✓"
echo ""

# Build the application
echo "✓ Building application..."
./gradlew clean build -x test
echo "  Build complete ✓"
echo ""

# Run the application
echo "✓ Starting Spring Boot application..."
echo "=========================================="
./gradlew bootRun
