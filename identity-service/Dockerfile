# Stage 1: Build file JAR bằng Maven với JDK 21
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Copy pom.xml gốc và source code của identity-service
COPY pom.xml .
COPY identity-service/pom.xml identity-service/
COPY identity-service/src identity-service/src

# Đóng gói ứng dụng thành file .jar (bỏ qua test vì CI đã chạy test ở bước trước)
RUN mvn -f identity-service/pom.xml -B clean package -DskipTests

# Stage 2: Dùng image JRE Alpine siêu nhẹ để chạy ứng dụng
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Copy file .jar từ Stage 1 sang Stage 2
COPY --from=build /app/identity-service/target/*.jar app.jar

# Mở cổng 8081 cho Identity Service
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
