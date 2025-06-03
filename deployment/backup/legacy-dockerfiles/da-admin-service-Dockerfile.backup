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
# Ensure the correct jar name if bootJar task is customized
RUN gradle bootJar --no-daemon 

# Stage 2: Create the runtime image
FROM openjdk:21-slim

WORKDIR /app

# Copy the JAR file from the builder stage
# The jar name is da-admin-service.jar based on bootJar task in build.gradle.kts
COPY --from=builder /app/build/libs/da-admin-service.jar app.jar

# Expose the application port (default 8081 from application.properties)
EXPOSE 8081

# Set the entry point for the application
ENTRYPOINT ["java", "-jar", "/app/app.jar"]

# Optional: Add a healthcheck (requires spring-boot-starter-actuator)
# HEALTHCHECK --interval=30s --timeout=3s --start-period=5s --retries=3 \
#  CMD curl -f http://localhost:8081/actuator/health || exit 1 