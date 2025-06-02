# DALab Microservices Docker Structure

This document describes the consistent Docker structure implemented across all DALab microservices.

## Directory Structure

Each microservice follows the same Docker structure:

```
<microservice-name>/
├── src/
│   └── main/
│       └── docker/
│           └── Dockerfile
├── build.gradle.kts
└── ...
```

## Microservices with Dockerfiles

All microservices now have consistent Dockerfiles in `src/main/docker/`:

1. **da-catalog** - Central Catalog Service
2. **da-policyengine** - Policy Engine Service  
3. **da-reporting** - Reporting & Notification Service
4. **da-autolabel** - SmartLabel (AutoLabel) Service
5. **da-autoarchival** - SmartArchive (AutoArchival) Service
6. **da-autodelete** - SmartDelete (AutoDelete) Service
7. **da-autocompliance** - SmartCompliance (AutoCompliance) Service
8. **da-admin-service** - Administration Service
9. **da-discovery** - Discovery Service (updated to match pattern)
10. **new-ui** - UI Service (multi-stage build for React + Java)

## Dockerfile Features

### Standard Java Microservices (da-catalog, da-policyengine, etc.)

All Java microservices use the same Dockerfile pattern:

```dockerfile
FROM openjdk:21-jdk-slim

# Set working directory
WORKDIR /app

# Create app user for security
RUN addgroup --system --gid 1001 appgroup && \
    adduser --system --uid 1001 --gid 1001 appuser

# Copy JAR file (using the naming convention from bootJar task)
COPY build/libs/<service-name>.jar app.jar

# Set ownership
RUN chown appuser:appgroup app.jar

# Switch to non-root user
USER appuser

# Expose port (standard Spring Boot port)
EXPOSE 8080

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=5s --retries=3 \
    CMD curl -f http://localhost:8080/actuator/health || exit 1

# Set JVM options for production
ENV JAVA_OPTS="-Xmx512m -Xms256m -XX:+UseG1GC -XX:+UseContainerSupport"

# Run the application
ENTRYPOINT exec java $JAVA_OPTS -jar app.jar
```

### Multi-stage Build for new-ui

The `new-ui` service uses a multi-stage build to handle both React frontend and Java backend:

```dockerfile
# Stage 1: Build React frontend
FROM node:18-alpine AS frontend-build
# ... frontend build steps

# Stage 2: Build Java backend and serve frontend  
FROM openjdk:21-jdk-slim
# ... backend setup + frontend integration
```

## Key Features

### Security
- **Non-root user**: All containers run as non-root user (appuser:appgroup)
- **Minimal base image**: Uses `openjdk:21-jdk-slim` for smaller attack surface
- **Proper file ownership**: Ensures correct permissions for application files

### Performance
- **Optimized JVM settings**: Uses G1GC and container-aware settings
- **Memory limits**: Default 512MB max heap, 256MB initial heap
- **Health checks**: Built-in health check using Spring Boot Actuator

### Consistency
- **Standardized ports**: All services expose port 8080
- **Consistent naming**: JAR files follow `<service-name>.jar` pattern
- **Uniform structure**: Same Dockerfile pattern across all services

## Building Docker Images

### Individual Service

To build a Docker image for a specific service:

```bash
# Build the JAR file first
./gradlew :da-catalog:bootJar

# Build Docker image
cd da-catalog
docker build -f src/main/docker/Dockerfile -t dalab/da-catalog:latest .
```

### All Services

To build all services:

```bash
# Build all JARs
./gradlew bootJar

# Build all Docker images
for service in da-catalog da-policyengine da-reporting da-autolabel da-autoarchival da-autodelete da-autocompliance da-admin-service da-discovery new-ui; do
    echo "Building $service..."
    cd $service
    docker build -f src/main/docker/Dockerfile -t dalab/$service:latest .
    cd ..
done
```

## Running Services

### Individual Service

```bash
docker run -d \
  --name da-catalog \
  -p 8081:8080 \
  -e SPRING_PROFILES_ACTIVE=docker \
  dalab/da-catalog:latest
```

### With Docker Compose

The services are designed to work with the Docker Compose setup in `new-ui/src/main/docker/`:

```bash
cd new-ui/src/main/docker
docker-compose -f docker-compose.dev.yml up -d
```

## Environment Variables

### Common Environment Variables

All services support these environment variables:

- `SPRING_PROFILES_ACTIVE`: Spring profile (dev, test, prod)
- `JAVA_OPTS`: Additional JVM options
- `DATABASE_URL`: PostgreSQL connection URL
- `KAFKA_BOOTSTRAP_SERVERS`: Kafka broker addresses
- `KEYCLOAK_AUTH_SERVER_URL`: Keycloak authentication server

### Service-Specific Variables

Each service may have additional environment variables. Check the `application.properties` file in each service for specific configuration options.

## Health Checks

All services include health checks that:
- Check every 30 seconds
- Timeout after 3 seconds  
- Wait 5 seconds before starting checks
- Retry 3 times before marking as unhealthy
- Use Spring Boot Actuator `/actuator/health` endpoint

## Deployment Integration

These Dockerfiles are designed to integrate with the deployment module:

1. **Consistent naming**: All images follow `dalab/<service-name>:latest` pattern
2. **Standard ports**: All services use port 8080 internally
3. **Health checks**: Enable container orchestration health monitoring
4. **Security**: Non-root execution for production security requirements

## Troubleshooting

### Common Issues

1. **JAR file not found**: Ensure `./gradlew bootJar` is run before building Docker image
2. **Permission denied**: Check that the Dockerfile is in the correct location (`src/main/docker/Dockerfile`)
3. **Health check failing**: Verify that Spring Boot Actuator is enabled and accessible

### Debugging

To debug a container:

```bash
# Run with interactive shell
docker run -it --entrypoint /bin/bash dalab/da-catalog:latest

# Check logs
docker logs <container-name>

# Inspect container
docker exec -it <container-name> /bin/bash
```

## Next Steps

1. **CI/CD Integration**: Integrate these Dockerfiles with your CI/CD pipeline
2. **Registry Push**: Configure pushing to your Docker registry
3. **Kubernetes Deployment**: Create Kubernetes manifests using these images
4. **Monitoring**: Set up monitoring and logging for containerized services 