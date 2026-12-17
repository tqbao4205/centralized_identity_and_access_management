# Stage 1: Build file JAR bằng Maven với JDK 21
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Copy pom.xml gốc và pom.xml của api-gateway để cache dependencies
COPY pom.xml .
COPY api-gateway/pom.xml api-gateway/
COPY api-gateway/src api-gateway/src

# Đóng gói ứng dụng thành file .jar (bỏ qua test vì CI đã chạy test ở bước trước)
RUN mvn -f api-gateway/pom.xml -B clean package -DskipTests

# Stage 2: Dùng image JRE Alpine siêu nhẹ để chạy ứng dụng (không chứa Maven/source code)
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Copy file .jar từ Stage 1 sang Stage 2
COPY --from=build /app/api-gateway/target/*.jar app.jar

# Mở cổng 8080 cho API Gateway
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
