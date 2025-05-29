# Stage 1: Build the application
FROM gradle:8.5.0-jdk21 AS builder

WORKDIR /app

# Copy only the necessary files for dependency resolution first
COPY build.gradle.kts settings.gradle.kts ./ 
COPY gradle ./gradle

# Download dependencies
RUN gradle dependencies --quiet > /dev/null

# Copy the rest of the source code
COPY src ./src

# Build the application
RUN gradle bootJar --no-daemon

# Stage 2: Create the runtime image
FROM openjdk:21-slim

WORKDIR /app

# Copy the JAR file from the builder stage
COPY --from=builder /app/build/libs/*.jar app.jar

# Expose the application port (default 8080, can be overridden by SPRING_SERVER_PORT)
EXPOSE 8080

# Set the entry point for the application
ENTRYPOINT ["java", "-jar", "/app/app.jar"]

# Optional: Add a healthcheck (requires spring-boot-starter-actuator)
# HEALTHCHECK --interval=30s --timeout=3s --start-period=5s --retries=3 \
#  CMD curl -f http://localhost:8080/actuator/health || exit 1 