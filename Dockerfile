# ---------- Build ----------
FROM maven:3.9-eclipse-temurin-17 AS builder
WORKDIR /app

# Resolve dependencies first for better layer caching
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

# Compile & package (tests skipped for faster image builds)
COPY src ./src
RUN mvn -B -q clean package -DskipTests

# ---------- Runtime ----------
FROM eclipse-temurin:17-jre-alpine AS runner
WORKDIR /app

# Run as a non-root user
RUN addgroup -S spring && adduser -S spring -G spring

# Spring Boot executable jar  (use *.jar if you prefer not to hardcode the version)
COPY --from=builder /app/target/GestionPro-backend-0.0.1-SNAPSHOT.jar app.jar

# Directory for uploaded attachments — mount a volume here in production
RUN mkdir -p /app/uploads && chown -R spring:spring /app
USER spring

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]