# Use an official OpenJDK runtime as a parent image
FROM openjdk:21-jdk-slim as builder

# Set the working directory in the container
WORKDIR /app

# Copy the Mavem wrapper and the pom.xml file
# Adjust to Gradle - copy gradle wrapper and build.gradle.kts
COPY gradlew .
COPY gradle ./gradle
COPY build.gradle.kts .
COPY settings.gradle.kts .

# Make gradlew executable
RUN chmod +x ./gradlew

# Download dependencies. This step is separated to leverage Docker cache
# If using a multi-module project, ensure da-autoarchival can resolve its dependencies
# This might involve copying other relevant build.gradle.kts files or adjusting paths if needed.
# For a typical single service build within a multi-project structure:
RUN ./gradlew :da-autoarchival:dependencies

# Copy the source code
COPY da-autoarchival/src ./da-autoarchival/src

# Build the application JAR
# Ensure the task path is correct for your Gradle project structure
RUN ./gradlew :da-autoarchival:build -x test

# Second stage: Create the runtime image
FROM openjdk:21-jre-slim

WORKDIR /app

# Copy the JAR file from the builder stage
# Adjust the path to the JAR file based on your build output
COPY --from=builder /app/da-autoarchival/build/libs/*.jar app.jar

# Expose the port the application runs on
EXPOSE 8085

# Set the entrypoint to run the application
ENTRYPOINT ["java", "-jar", "app.jar"] 