# =========================================================================
# Multi-Stage Dockerfile for School Management System (Spring Boot Backend)
# =========================================================================

# Stage 1: Build JAR using Maven with Eclipse Temurin 21 JDK
FROM eclipse-temurin:21-jdk-alpine AS builder
WORKDIR /workspace

# Copy Maven wrapper & POM to leverage layer caching
COPY mvnw pom.xml ./
COPY .mvn .mvn
RUN chmod +x ./mvnw && ./mvnw dependency:go-offline -B

# Copy source code and build production artifact
COPY src ./src
RUN ./mvnw clean package -DskipTests -B

# Stage 2: Minimal Production JRE Runtime
FROM eclipse-temurin:21-jre-alpine AS runner
WORKDIR /app

# Install wget for healthcheck and create non-root user
RUN apk add --no-cache wget tzdata && \
    addgroup -g 10001 -S appgroup && \
    adduser -u 10001 -S appuser -G appgroup && \
    mkdir -p /app/uploads && \
    chown -R appuser:appgroup /app

# Copy executable JAR from builder stage
COPY --from=builder --chown=appuser:appgroup /workspace/target/*.jar /app/app.jar

# Run as non-root user for enterprise security
USER appuser

# Expose HTTP port
EXPOSE 8080

# Environment variables defaults (tuned for Render free tier / 512MB RAM)
ENV JAVA_OPTS="-Xms128m -Xmx300m -XX:MaxMetaspaceSize=128m -XX:+UseSerialGC -Dfile.encoding=UTF-8 -Duser.timezone=Asia/Phnom_Penh"
ENV FILE_UPLOAD_DIR="/app/uploads"

# Health check (honors Render's dynamic PORT, falls back to 8080)
HEALTHCHECK --interval=20s --timeout=5s --start-period=40s --retries=3 \
  CMD wget --no-verbose --tries=1 --spider http://localhost:${PORT:-8080}/v3/api-docs || exit 1

# Bind to Render's injected PORT (fallback 8080) and start the app
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -Dserver.port=${PORT:-8080} -jar /app/app.jar"]
