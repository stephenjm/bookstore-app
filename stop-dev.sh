#!/bin/bash

# Bookstore V2 API - Stop Development Services
# This script stops MySQL and cleans up Docker containers

echo "=========================================="
echo "  Stopping Development Services"
echo "=========================================="
echo ""

# Stop the application (if running in another terminal, just Ctrl+C)
echo "✓ Stopping MySQL..."
docker-compose -f docker-compose-dev.yml down
echo "  MySQL stopped ✓"
echo ""

echo "✓ Cleanup complete"
echo ""
echo "To restart: ./start-dev.sh"
