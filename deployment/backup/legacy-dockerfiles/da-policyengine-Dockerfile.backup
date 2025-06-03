# Use an official OpenJDK runtime as a parent image
FROM eclipse-temurin:17-jdk-jammy

# Set the working directory in the container
WORKDIR /app

# Copy the fat JAR file from the build output to the working directory
# The JAR file name might vary based on your build.gradle.kts (version, usually rootProject.name)
ARG JAR_FILE=build/libs/da-policyengine-0.0.1-SNAPSHOT.jar
COPY ${JAR_FILE} app.jar

# Make port 8082 available to the world outside this container
EXPOSE 8082

# Define environment variables, if any are needed at runtime beyond application.properties
# ENV SPRING_PROFILES_ACTIVE=prod

# Run the JAR file 
# Use exec form to make Java the main process (PID 1), allowing it to receive signals properly
ENTRYPOINT ["java", "-jar", "/app/app.jar"]

# Optional: Add a healthcheck
# HEALTHCHECK --interval=30s --timeout=3s --start-period=5s --retries=3 \
#  CMD curl -f http://localhost:8082/actuator/health || exit 1 