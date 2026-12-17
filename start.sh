#!/bin/zsh

export JAVA_HOME=/opt/homebrew/Cellar/openjdk@21/21.0.13.1/libexec/openjdk.jdk/Contents/Home

echo "Starting Docker Compose containers..."
docker compose up -d

echo "Waiting for Keycloak & Kafka..."
sleep 8

echo "Starting api-gateway (8080), identity-service (8081), user-service (8082)..."
mvn -f api-gateway/pom.xml spring-boot:run > /tmp/api-gateway.log 2>&1 &
mvn -f identity-service/pom.xml spring-boot:run > /tmp/identity-service.log 2>&1 &
mvn -f user-service/pom.xml spring-boot:run > /tmp/user-service.log 2>&1 &

echo "All services are starting! Use ./stop.sh to stop everything."
