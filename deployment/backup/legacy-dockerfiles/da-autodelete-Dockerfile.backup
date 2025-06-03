# Use an official OpenJDK runtime as a parent image
FROM openjdk:21-jdk-slim as builder

# Set the working directory in the container
WORKDIR /app

# Copy the Gradle wrapper and build files
COPY gradlew .
COPY gradle ./gradle
COPY build.gradle.kts .
COPY settings.gradle.kts .

# Make gradlew executable
RUN chmod +x ./gradlew

# Download dependencies. This step is separated to leverage Docker cache.
# This command assumes building da-autodelete as a module within the microservices-dalab parent project.
RUN ./gradlew :da-autodelete:dependencies

# Copy the source code for the da-autodelete module
COPY da-autodelete/src ./da-autodelete/src

# Build the application JAR for da-autodelete
RUN ./gradlew :da-autodelete:build -x test

# Second stage: Create the runtime image
FROM openjdk:21-jre-slim

WORKDIR /app

# Copy the JAR file from the builder stage
# Adjust the path if your project structure or JAR name differs
COPY --from=builder /app/da-autodelete/build/libs/*.jar app.jar

# Expose the port the application runs on (as defined in application.properties, e.g., 8086)
EXPOSE 8086

# Set the entrypoint to run the application
ENTRYPOINT ["java", "-jar", "app.jar"] 