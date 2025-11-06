#!/bin/bash
set -euo pipefail

echo "Building WAR..."
mvn clean generate-sources
mvn -q clean package

echo "Building Docker image..."
DOCKER_BUILDKIT=1 docker build -t test-api-image .

echo "Restarting Tomcat via docker-compose"
docker compose down
# Build and start in detached mode
docker compose up -d --build

# Optional: print recent logs to verify deployment
#echo "Showing last 120 lines of Tomcat logs (optional)"
#docker compose logs -f --tail=120 tomcat || true

sleep 1 && open http://localhost:8020/org-data-export-service/

echo "completed!"


