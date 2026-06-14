# syntax=docker/dockerfile:1
# --- Stage 1: Build ---
# (EN: Build the Spring Boot fat jar with Maven.)
FROM maven:3.9-eclipse-temurin-21 AS builder

WORKDIR /app

# Copy pom + source rồi build jar. Cache mount /root/.m2 giữ lại dependency Maven
# giữa các lần build (giống pnpm store) → build lần sau gần như tức thì.
# (EN: copy pom + source then build the jar. The /root/.m2 cache mount persists Maven
# dependencies across builds (like a pnpm store) → subsequent builds are near-instant.)
COPY pom.xml ./
COPY src ./src
RUN --mount=type=cache,target=/root/.m2 mvn -q clean package -DskipTests

# --- Stage 2: Production ---
# (EN: Minimal JRE runtime image.)
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Copy fat jar đã build (EN: copy the built fat jar)
COPY --from=builder /app/target/status-service-1.0.0.jar app.jar

# Expose cổng nội bộ (EN: expose the internal port)
EXPOSE 3000

ENTRYPOINT ["java", "-jar", "app.jar"]

# Build and push command:
# docker build -t starciacademy/system-design-core-concepts-and-metrics-status-service-java:latest .
# docker push starciacademy/system-design-core-concepts-and-metrics-status-service-java:latest
