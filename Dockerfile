# =============================================================================
# DOCKERFILE - Multi-stage Build cho Spring Boot Application
# =============================================================================
# 
# Multi-stage build giúp:
# - Giảm kích thước final image (chỉ chứa runtime, không có build tools)
# - Cache hiệu quả hơn (dependencies ít thay đổi hơn source code)
# - Bảo mật tốt hơn (không leak source code vào production image)
#
# Build: docker build -t todo-service:latest .
# Run:   docker run -p 8080:8080 todo-service:latest
# =============================================================================

# -----------------------------------------------------------------------------
# STAGE 1: BUILD
# -----------------------------------------------------------------------------
# Sử dụng Maven image với JDK 21 để build application
FROM maven:3.9-eclipse-temurin-21 AS builder

# Set working directory trong container
WORKDIR /app

# Copy pom.xml trước để cache dependencies
# Docker sẽ cache layer này nếu pom.xml không thay đổi
COPY pom.xml .

# Download dependencies (cache layer - chỉ chạy lại khi pom.xml thay đổi)
RUN mvn dependency:go-offline -B

# Copy source code
COPY src ./src

# Build application (skip tests để build nhanh hơn)
# Trong CI/CD, tests nên chạy ở step riêng
RUN mvn clean package -DskipTests

# -----------------------------------------------------------------------------
# STAGE 2: RUNTIME
# -----------------------------------------------------------------------------
# Sử dụng JRE 21 image nhỏ gọn cho production
FROM eclipse-temurin:21-jre-alpine

# Labels cho metadata
LABEL maintainer="Example Team <team@example.com>"
LABEL description="Todo Service - Spring Boot 3 REST API"
LABEL version="1.0.0"

# Tạo non-root user để tăng security
RUN addgroup -S appgroup && adduser -S appuser -G appgroup

# Set working directory
WORKDIR /app

# Copy JAR file từ builder stage
COPY --from=builder /app/target/*.jar app.jar

# Change ownership to non-root user
RUN chown -R appuser:appgroup /app

# Switch to non-root user
USER appuser

# Expose port 8080
EXPOSE 8080

# Health check để monitor container
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
    CMD wget --quiet --tries=1 --spider http://localhost:8080/actuator/health || exit 1

# JVM tuning options cho container
# - XX:+UseContainerSupport: Nhận biết container memory limits
# - XX:MaxRAMPercentage: Giới hạn heap usage
ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0"

# Entry point với JVM options
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
