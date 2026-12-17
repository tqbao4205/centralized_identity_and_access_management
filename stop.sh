#!/bin/zsh

echo "Stopping Spring Boot services (ports 8080, 8081, 8082)..."
lsof -ti :8080,8081,8082 | xargs -r kill -9

echo "Stopping Docker Compose containers..."
docker compose down

echo "All services stopped."
