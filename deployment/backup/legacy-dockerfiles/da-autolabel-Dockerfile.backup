# Use an official OpenJDK runtime as a parent image
FROM openjdk:21-slim as builder

# Set the working directory
WORKDIR /app

# Copy the gradle wrapper
COPY gradlew .
COPY gradle gradle

# Copy the build.gradle file
COPY build.gradle.kts .
COPY settings.gradle.kts .

# Make gradlew executable
RUN chmod +x ./gradlew

# Download dependencies. This step is cached so it doesn't run every time code changes.
RUN ./gradlew dependencies

# Copy the source code
COPY src src

# Build the application
RUN ./gradlew build -x test

# Second stage: create the runtime image
FROM openjdk:21-slim

WORKDIR /app

# Copy the executable JAR from the builder stage
COPY --from=builder /app/build/libs/*.jar app.jar

# Make port 8081 available to the world outside this container (if da-autolabel runs on 8081)
# Adjust if a different port is used (e.g., from server.port in application.properties)
EXPOSE 8081

# Define environment variables if needed, e.g., Spring profiles
# ENV SPRING_PROFILES_ACTIVE=prod

# Run the JAR file 
ENTRYPOINT ["java","-jar","/app/app.jar"] 