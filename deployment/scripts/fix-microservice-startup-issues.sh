#!/bin/bash

# DALab Microservices Startup Issues Fix Script
# This script addresses configuration mismatches, port conflicts, and Docker setup issues

set -e

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "${SCRIPT_DIR}/../.." && pwd)"

log() {
    echo -e "${BLUE}[$(date +'%Y-%m-%d %H:%M:%S')]${NC} $1"
}

success() {
    echo -e "${GREEN}[$(date +'%Y-%m-%d %H:%M:%S')] ✅ $1${NC}"
}

error() {
    echo -e "${RED}[$(date +'%Y-%m-%d %H:%M:%S')] ❌ $1${NC}"
}

warning() {
    echo -e "${YELLOW}[$(date +'%Y-%m-%d %H:%M:%S')] ⚠️  $1${NC}"
}

# Microservices configuration with corrected ports
declare -A MICROSERVICES=(
    ["da-discovery"]="8080"
    ["da-catalog"]="8081"
    ["da-policyengine"]="8082"
    ["da-reporting"]="8083"
    ["da-autolabel"]="8084"
    ["da-autoarchival"]="8085"
    ["da-autodelete"]="8086"
    ["da-autocompliance"]="8087"
    ["da-admin-service"]="8088"
    ["new-ui"]="3000"
)

# Database configuration mapping
declare -A DATABASES=(
    ["da-discovery"]="da_discovery"
    ["da-catalog"]="da_catalog"
    ["da-policyengine"]="da_policyengine"
    ["da-reporting"]="da_reporting"
    ["da-autolabel"]="da_autolabel"
    ["da-autoarchival"]="da_autoarchival"
    ["da-autodelete"]="da_autodelete"
    ["da-autocompliance"]="da_autocompliance"
    ["da-admin-service"]="da_admin"
)

# Fix 1: Standardize application.properties for all Spring Boot services
fix_application_properties() {
    log "🔧 Fixing application.properties files..."
    
    for service_name in "${!MICROSERVICES[@]}"; do
        if [ "$service_name" = "new-ui" ]; then
            continue  # Skip frontend service
        fi
        
        local service_port="${MICROSERVICES[$service_name]}"
        local service_db="${DATABASES[$service_name]}"
        local config_file="${PROJECT_ROOT}/${service_name}/src/main/resources/application.properties"
        
        # Check if application.properties exists, if not create it
        if [ ! -f "$config_file" ]; then
            warning "Creating missing application.properties for ${service_name}"
            mkdir -p "$(dirname "$config_file")"
        fi
        
        log "Updating configuration for ${service_name} (port: ${service_port}, db: ${service_db})"
        
        # Create standardized application.properties
        cat > "$config_file" << EOF
# DALab ${service_name^} Service Configuration
# Standardized configuration for Docker and local development

spring.application.name=${service_name}

# Server Configuration
server.port=${service_port}
server.servlet.context-path=/api/v1/${service_name#da-}

# Database Configuration - using infrastructure PostgreSQL
spring.datasource.url=jdbc:postgresql://\${DB_HOST:localhost}:\${DB_PORT:5432}/${service_db}
spring.datasource.username=\${DB_USER:${service_name//-/_}_user}
spring.datasource.password=\${DB_PASS:${service_name//-/_}_pass}
spring.datasource.driver-class-name=org.postgresql.Driver

# Connection Pool Configuration
spring.datasource.hikari.maximum-pool-size=\${DB_POOL_SIZE:10}
spring.datasource.hikari.minimum-idle=2
spring.datasource.hikari.connection-timeout=30000
spring.datasource.hikari.idle-timeout=600000
spring.datasource.hikari.max-lifetime=1800000

# JPA Configuration
spring.jpa.hibernate.ddl-auto=\${JPA_DDL_AUTO:update}
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect
spring.jpa.properties.hibernate.default_schema=${service_name//-/_}_schema
spring.jpa.properties.hibernate.jdbc.time_zone=UTC
spring.jpa.properties.hibernate.format_sql=true
spring.jpa.show-sql=\${JPA_SHOW_SQL:false}

# Kafka Configuration - using infrastructure Kafka
spring.kafka.bootstrap-servers=\${KAFKA_BOOTSTRAP_SERVERS:localhost:9092}
spring.kafka.consumer.group-id=\${spring.application.name}
spring.kafka.consumer.auto-offset-reset=earliest
spring.kafka.consumer.key-deserializer=org.apache.kafka.common.serialization.StringDeserializer
spring.kafka.consumer.value-deserializer=org.apache.kafka.common.serialization.StringDeserializer
spring.kafka.consumer.properties.spring.json.trusted.packages=com.dalab.*
spring.kafka.producer.key-serializer=org.apache.kafka.common.serialization.StringSerializer
spring.kafka.producer.value-serializer=org.apache.kafka.common.serialization.StringSerializer
spring.kafka.producer.retries=3
spring.kafka.producer.acks=all

# Security Configuration - using infrastructure Keycloak
spring.security.oauth2.resourceserver.jwt.issuer-uri=\${KEYCLOAK_AUTH_SERVER_URL:http://localhost:8180}/realms/dalab-realm
spring.security.oauth2.resourceserver.jwt.jwk-set-uri=\${KEYCLOAK_AUTH_SERVER_URL:http://localhost:8180}/realms/dalab-realm/protocol/openid-connect/certs

# Redis Configuration
spring.data.redis.host=\${REDIS_HOST:localhost}
spring.data.redis.port=\${REDIS_PORT:6379}
spring.data.redis.password=\${REDIS_PASS:}
spring.data.redis.timeout=2000ms

# Management/Actuator Configuration
management.endpoints.web.exposure.include=health,info,metrics,prometheus
management.endpoint.health.show-details=when-authorized
management.metrics.export.prometheus.enabled=true
management.endpoint.health.probes.enabled=true

# Logging Configuration
logging.level.com.dalab=\${LOG_LEVEL:INFO}
logging.level.org.springframework.kafka=INFO
logging.level.org.springframework.security=INFO
logging.level.org.hibernate.SQL=\${SQL_LOG_LEVEL:WARN}
logging.pattern.console=%d{HH:mm:ss.SSS} [%thread] %-5level [%logger{36}] - %msg%n

# DALab Specific Configuration
dalab.service.name=${service_name^} Service
dalab.service.version=1.0.0
dalab.service.description=${service_name^} microservice for DALab platform

# Common entities database connection (for da-protos entities)
dalab.common-db.url=jdbc:postgresql://\${DB_HOST:localhost}:\${DB_PORT:5432}/dalab_common
dalab.common-db.username=\${DB_USER:dalab}
dalab.common-db.password=\${DB_PASS:dalab}

# Kafka topics
dalab.kafka.topics.asset-changes=dalab.assets.changes
dalab.kafka.topics.asset-discovered=dalab.assets.discovered
dalab.kafka.topics.asset-labeled=dalab.assets.labeled
dalab.kafka.topics.policy-evaluations=dalab.policies.evaluations

# CORS Configuration
dalab.security.allowed-origins=\${CORS_ORIGINS:http://localhost:3000,http://localhost:4200}

# JWT Claims Configuration
dalab.security.jwt.claims.user-id=sub
dalab.security.jwt.claims.username=preferred_username
dalab.security.jwt.claims.roles=realm_access.roles

# Profile specific overrides
spring.profiles.active=\${SPRING_PROFILES_ACTIVE:dev}
EOF
        
        success "Updated ${service_name} application.properties"
    done
}

# Fix 2: Update Dockerfiles to properly use application.properties
fix_dockerfiles() {
    log "🐳 Fixing Dockerfiles to properly use src/main/resources configuration..."
    
    for service_name in "${!MICROSERVICES[@]}"; do
        local dockerfile_path="${PROJECT_ROOT}/${service_name}/src/main/docker/Dockerfile"
        
        if [ ! -f "$dockerfile_path" ]; then
            warning "Dockerfile not found for ${service_name} at ${dockerfile_path}"
            continue
        fi
        
        log "Updating Dockerfile for ${service_name}"
        
        # Create enhanced Dockerfile that properly uses application.properties
        cat > "$dockerfile_path" << EOF
# Production-ready container for ${service_name}
# Optimized for security, performance, and resource usage

FROM openjdk:21-jdk-slim

# Install required tools and create non-root user
RUN apt-get update && apt-get install -y \\
    curl \\
    netcat-traditional \\
    && rm -rf /var/lib/apt/lists/* \\
    && groupadd -r appgroup --gid=1001 \\
    && useradd -r -g appgroup --uid=1001 --shell=/bin/bash --create-home appuser

# Set working directory
WORKDIR /app

# Copy JAR file with corrected naming
COPY build/libs/${service_name}.jar app.jar

# Ensure proper ownership
RUN chown -R appuser:appgroup /app

# Switch to non-root user
USER appuser

# Expose the service port
EXPOSE ${MICROSERVICES[$service_name]}

# Health check using Spring Boot Actuator
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \\
    CMD curl -f http://localhost:${MICROSERVICES[$service_name]}/actuator/health || exit 1

# JVM optimization for containers
ENV JAVA_OPTS="-XX:+UseContainerSupport \\
               -XX:MaxRAMPercentage=75.0 \\
               -XX:+UseG1GC \\
               -XX:+UseStringDeduplication \\
               -XX:+OptimizeStringConcat \\
               -Djava.security.egd=file:/dev/./urandom \\
               -Dspring.backgroundpreinitializer.ignore=true"

# Default environment variables (can be overridden)
ENV SPRING_PROFILES_ACTIVE=dev
ENV SERVER_PORT=${MICROSERVICES[$service_name]}

# Application entrypoint
ENTRYPOINT ["sh", "-c", "java \$JAVA_OPTS -jar app.jar"]
EOF
        
        success "Updated Dockerfile for ${service_name}"
    done
}

# Fix 3: Update start-microservices.sh for correct JAR naming and port mapping
fix_startup_script() {
    log "🚀 Fixing startup script for correct JAR naming and configuration..."
    
    local startup_script="${PROJECT_ROOT}/deployment/scripts/start-microservices.sh"
    
    # Create backup
    cp "$startup_script" "${startup_script}.backup"
    
    # Update the MICROSERVICES array in the script
    sed -i '/declare -A MICROSERVICES=/,/)/c\
declare -A MICROSERVICES=(\
    ["da-discovery"]="8080"\
    ["da-catalog"]="8081"\
    ["da-policyengine"]="8082"\
    ["da-reporting"]="8083"\
    ["da-autolabel"]="8084"\
    ["da-autoarchival"]="8085"\
    ["da-autodelete"]="8086"\
    ["da-autocompliance"]="8087"\
    ["da-admin-service"]="8088"\
    ["new-ui"]="3000"\
)' "$startup_script"
    
    success "Updated startup script with correct port mappings"
}

# Fix 4: Create Docker Compose override for microservices
create_microservices_compose() {
    log "🐙 Creating Docker Compose configuration for microservices..."
    
    local compose_file="${PROJECT_ROOT}/deployment/environments/dev/docker-compose.microservices.yml"
    
    cat > "$compose_file" << 'EOF'
version: '3.8'

# DALab Microservices Docker Compose Configuration
# This file contains the microservices definitions to be used with docker-compose

services:

  # Discovery Service
  da-discovery:
    image: dalab/da-discovery:latest
    container_name: dalab-da-discovery
    ports:
      - "8080:8080"
    environment:
      - SPRING_PROFILES_ACTIVE=dev
      - DB_HOST=postgresql
      - DB_PORT=5432
      - DB_USER=da_discovery_user
      - DB_PASS=da_discovery_pass
      - KAFKA_BOOTSTRAP_SERVERS=kafka:29092
      - KEYCLOAK_AUTH_SERVER_URL=http://keycloak:8080
      - REDIS_HOST=redis
      - REDIS_PORT=6379
    depends_on:
      - postgresql
      - kafka
      - redis
    networks:
      - dalab-network
    restart: unless-stopped

  # Catalog Service  
  da-catalog:
    image: dalab/da-catalog:latest
    container_name: dalab-da-catalog
    ports:
      - "8081:8081"
    environment:
      - SPRING_PROFILES_ACTIVE=dev
      - SERVER_PORT=8081
      - DB_HOST=postgresql
      - DB_PORT=5432
      - DB_USER=da_catalog_user
      - DB_PASS=da_catalog_pass
      - KAFKA_BOOTSTRAP_SERVERS=kafka:29092
      - KEYCLOAK_AUTH_SERVER_URL=http://keycloak:8080
      - REDIS_HOST=redis
      - REDIS_PORT=6379
    depends_on:
      - postgresql
      - kafka
      - redis
    networks:
      - dalab-network
    restart: unless-stopped

  # Policy Engine Service
  da-policyengine:
    image: dalab/da-policyengine:latest
    container_name: dalab-da-policyengine
    ports:
      - "8082:8082"
    environment:
      - SPRING_PROFILES_ACTIVE=dev
      - SERVER_PORT=8082
      - DB_HOST=postgresql
      - DB_PORT=5432
      - DB_USER=da_policyengine_user
      - DB_PASS=da_policyengine_pass
      - KAFKA_BOOTSTRAP_SERVERS=kafka:29092
      - KEYCLOAK_AUTH_SERVER_URL=http://keycloak:8080
      - REDIS_HOST=redis
      - REDIS_PORT=6379
    depends_on:
      - postgresql
      - kafka
      - redis
    networks:
      - dalab-network
    restart: unless-stopped

  # Reporting Service
  da-reporting:
    image: dalab/da-reporting:latest
    container_name: dalab-da-reporting
    ports:
      - "8083:8083"
    environment:
      - SPRING_PROFILES_ACTIVE=dev
      - SERVER_PORT=8083
      - DB_HOST=postgresql
      - DB_PORT=5432
      - DB_USER=da_reporting_user
      - DB_PASS=da_reporting_pass
      - KAFKA_BOOTSTRAP_SERVERS=kafka:29092
      - KEYCLOAK_AUTH_SERVER_URL=http://keycloak:8080
      - REDIS_HOST=redis
      - REDIS_PORT=6379
    depends_on:
      - postgresql
      - kafka
      - redis
    networks:
      - dalab-network
    restart: unless-stopped

  # AutoLabel Service
  da-autolabel:
    image: dalab/da-autolabel:latest
    container_name: dalab-da-autolabel
    ports:
      - "8084:8084"
    environment:
      - SPRING_PROFILES_ACTIVE=dev
      - SERVER_PORT=8084
      - DB_HOST=postgresql
      - DB_PORT=5432
      - DB_USER=da_autolabel_user
      - DB_PASS=da_autolabel_pass
      - KAFKA_BOOTSTRAP_SERVERS=kafka:29092
      - KEYCLOAK_AUTH_SERVER_URL=http://keycloak:8080
      - REDIS_HOST=redis
      - REDIS_PORT=6379
    depends_on:
      - postgresql
      - kafka
      - redis
    networks:
      - dalab-network
    restart: unless-stopped

  # AutoArchival Service
  da-autoarchival:
    image: dalab/da-autoarchival:latest
    container_name: dalab-da-autoarchival
    ports:
      - "8085:8085"
    environment:
      - SPRING_PROFILES_ACTIVE=dev
      - SERVER_PORT=8085
      - DB_HOST=postgresql
      - DB_PORT=5432
      - DB_USER=da_autoarchival_user
      - DB_PASS=da_autoarchival_pass
      - KAFKA_BOOTSTRAP_SERVERS=kafka:29092
      - KEYCLOAK_AUTH_SERVER_URL=http://keycloak:8080
      - REDIS_HOST=redis
      - REDIS_PORT=6379
    depends_on:
      - postgresql
      - kafka
      - redis
    networks:
      - dalab-network
    restart: unless-stopped

  # AutoDelete Service
  da-autodelete:
    image: dalab/da-autodelete:latest
    container_name: dalab-da-autodelete
    ports:
      - "8086:8086"
    environment:
      - SPRING_PROFILES_ACTIVE=dev
      - SERVER_PORT=8086
      - DB_HOST=postgresql
      - DB_PORT=5432
      - DB_USER=da_autodelete_user
      - DB_PASS=da_autodelete_pass
      - KAFKA_BOOTSTRAP_SERVERS=kafka:29092
      - KEYCLOAK_AUTH_SERVER_URL=http://keycloak:8080
      - REDIS_HOST=redis
      - REDIS_PORT=6379
    depends_on:
      - postgresql
      - kafka
      - redis
    networks:
      - dalab-network
    restart: unless-stopped

  # AutoCompliance Service
  da-autocompliance:
    image: dalab/da-autocompliance:latest
    container_name: dalab-da-autocompliance
    ports:
      - "8087:8087"
    environment:
      - SPRING_PROFILES_ACTIVE=dev
      - SERVER_PORT=8087
      - DB_HOST=postgresql
      - DB_PORT=5432
      - DB_USER=da_autocompliance_user
      - DB_PASS=da_autocompliance_pass
      - KAFKA_BOOTSTRAP_SERVERS=kafka:29092
      - KEYCLOAK_AUTH_SERVER_URL=http://keycloak:8080
      - REDIS_HOST=redis
      - REDIS_PORT=6379
    depends_on:
      - postgresql
      - kafka
      - redis
    networks:
      - dalab-network
    restart: unless-stopped

  # Admin Service
  da-admin-service:
    image: dalab/da-admin-service:latest
    container_name: dalab-da-admin-service
    ports:
      - "8088:8088"
    environment:
      - SPRING_PROFILES_ACTIVE=dev
      - SERVER_PORT=8088
      - DB_HOST=postgresql
      - DB_PORT=5432
      - DB_USER=da_admin_user
      - DB_PASS=da_admin_pass
      - KAFKA_BOOTSTRAP_SERVERS=kafka:29092
      - KEYCLOAK_AUTH_SERVER_URL=http://keycloak:8080
      - REDIS_HOST=redis
      - REDIS_PORT=6379
    depends_on:
      - postgresql
      - kafka
      - redis
    networks:
      - dalab-network
    restart: unless-stopped

  # Frontend UI
  new-ui:
    image: dalab/new-ui:latest
    container_name: dalab-new-ui
    ports:
      - "3000:3000"
    environment:
      - NODE_ENV=development
      - REACT_APP_KEYCLOAK_URL=http://localhost:8180
      - REACT_APP_API_BASE_URL=http://localhost
    depends_on:
      - da-discovery
      - da-catalog
      - da-policyengine
      - da-reporting
      - da-admin-service
    networks:
      - dalab-network
    restart: unless-stopped

networks:
  dalab-network:
    external: true
EOF
    
    success "Created microservices Docker Compose configuration"
}

# Fix 5: Create updated startup script that handles both infrastructure and microservices
create_unified_startup_script() {
    log "🔧 Creating unified startup script..."
    
    local unified_script="${PROJECT_ROOT}/deployment/scripts/start-all-unified.sh"
    
    cat > "$unified_script" << 'EOF'
#!/bin/bash

# DALab Unified Startup Script
# Starts infrastructure and microservices in the correct order

set -e

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "${SCRIPT_DIR}/../.." && pwd)"
DEV_ENV_DIR="${PROJECT_ROOT}/deployment/environments/dev"

log() {
    echo -e "${BLUE}[$(date +'%Y-%m-%d %H:%M:%S')]${NC} $1"
}

success() {
    echo -e "${GREEN}[$(date +'%Y-%m-%d %H:%M:%S')] ✅ $1${NC}"
}

error() {
    echo -e "${RED}[$(date +'%Y-%m-%d %H:%M:%S')] ❌ $1${NC}"
}

warning() {
    echo -e "${YELLOW}[$(date +'%Y-%m-%d %H:%M:%S')] ⚠️  $1${NC}"
}

# Check if Docker is running
check_docker() {
    if ! docker info > /dev/null 2>&1; then
        error "Docker is not running. Please start Docker and try again."
        exit 1
    fi
    success "Docker is running"
}

# Start infrastructure services
start_infrastructure() {
    log "🏗️  Starting infrastructure services..."
    
    cd "$DEV_ENV_DIR"
    
    # Create network if it doesn't exist
    docker network create dalab-network 2>/dev/null || true
    
    # Start infrastructure services
    docker-compose up -d postgresql keycloak zookeeper kafka kafka-ui redis kafka-init
    
    # Wait for services to be ready
    log "Waiting for infrastructure services to be ready..."
    sleep 30
    
    # Health check
    local retries=0
    local max_retries=10
    
    while [ $retries -lt $max_retries ]; do
        if docker-compose ps | grep -q "Up.*healthy\|Up.*running"; then
            success "Infrastructure services are ready"
            return 0
        fi
        
        retries=$((retries + 1))
        log "Waiting for services... (attempt $retries/$max_retries)"
        sleep 10
    done
    
    warning "Some infrastructure services may not be fully ready"
}

# Build microservices
build_microservices() {
    log "🏗️  Building microservices..."
    
    cd "$PROJECT_ROOT"
    
    # List of services to build
    local services=("da-discovery" "da-catalog" "da-policyengine" "da-reporting" "da-autolabel" "da-autoarchival" "da-autodelete" "da-autocompliance" "da-admin-service" "new-ui")
    
    for service in "${services[@]}"; do
        log "Building $service..."
        cd "${PROJECT_ROOT}/$service"
        
        if [ "$service" = "new-ui" ]; then
            # Frontend build
            ./gradlew build
        else
            # Backend build
            ./gradlew bootJar
        fi
        
        # Build Docker image
        docker build -f src/main/docker/Dockerfile -t "dalab/$service:latest" .
        
        success "Built $service successfully"
        cd "$PROJECT_ROOT"
    done
}

# Start microservices
start_microservices() {
    log "🚀 Starting microservices..."
    
    cd "$DEV_ENV_DIR"
    
    # Start microservices using the dedicated compose file
    docker-compose -f docker-compose.microservices.yml up -d
    
    # Wait for services to be ready
    log "Waiting for microservices to be ready..."
    sleep 20
    
    success "Microservices started"
}

# Show status
show_status() {
    log "📋 Service Status:"
    echo ""
    
    cd "$DEV_ENV_DIR"
    
    echo "Infrastructure Services:"
    docker-compose ps
    echo ""
    
    echo "Microservices:"
    docker-compose -f docker-compose.microservices.yml ps
    echo ""
    
    echo "Service URLs:"
    echo "  📊 Kafka UI:           http://localhost:8090"
    echo "  🔐 Keycloak:           http://localhost:8180"
    echo "  🔍 Discovery:          http://localhost:8080"
    echo "  📚 Catalog:            http://localhost:8081"
    echo "  📋 Policy Engine:      http://localhost:8082"
    echo "  📈 Reporting:          http://localhost:8083"
    echo "  🏷️  AutoLabel:          http://localhost:8084"
    echo "  📦 AutoArchival:       http://localhost:8085"
    echo "  🗑️  AutoDelete:         http://localhost:8086"
    echo "  ✅ AutoCompliance:     http://localhost:8087"
    echo "  ⚙️  Admin Service:      http://localhost:8088"
    echo "  🖥️  Frontend UI:        http://localhost:3000"
}

# Stop all services
stop_all() {
    log "🛑 Stopping all services..."
    
    cd "$DEV_ENV_DIR"
    
    # Stop microservices
    docker-compose -f docker-compose.microservices.yml down
    
    # Stop infrastructure
    docker-compose down
    
    success "All services stopped"
}

# Main execution
main() {
    local command="${1:-start}"
    
    case "$command" in
        "start")
            check_docker
            start_infrastructure
            build_microservices
            start_microservices
            show_status
            ;;
        "start-infra-only")
            check_docker
            start_infrastructure
            show_status
            ;;
        "build")
            build_microservices
            ;;
        "start-services-only")
            start_microservices
            show_status
            ;;
        "status")
            show_status
            ;;
        "stop")
            stop_all
            ;;
        "--help"|"-h")
            echo "DALab Unified Startup Script"
            echo ""
            echo "Usage: $0 [COMMAND]"
            echo ""
            echo "Commands:"
            echo "  start                Start infrastructure and microservices (default)"
            echo "  start-infra-only     Start only infrastructure services"
            echo "  build                Build all microservices only"
            echo "  start-services-only  Start microservices only (assumes infrastructure is running)"
            echo "  status               Show status of all services"
            echo "  stop                 Stop all services"
            echo ""
            exit 0
            ;;
        *)
            error "Unknown command: $command"
            echo "Use --help for usage information"
            exit 1
            ;;
    esac
}

# Execute main function
main "$@"
EOF
    
    chmod +x "$unified_script"
    success "Created unified startup script"
}

# Fix 6: Create a diagnostic script to check common issues
create_diagnostic_script() {
    log "🔍 Creating diagnostic script..."
    
    local diagnostic_script="${PROJECT_ROOT}/deployment/scripts/diagnose-startup-issues.sh"
    
    cat > "$diagnostic_script" << 'EOF'
#!/bin/bash

# DALab Startup Issues Diagnostic Script
# This script helps identify common startup problems

set -e

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "${SCRIPT_DIR}/../.." && pwd)"

log() {
    echo -e "${BLUE}[DIAG]${NC} $1"
}

success() {
    echo -e "${GREEN}[OK]${NC} $1"
}

error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

warning() {
    echo -e "${YELLOW}[WARN]${NC} $1"
}

# Check Docker
check_docker() {
    log "Checking Docker..."
    
    if ! command -v docker >/dev/null 2>&1; then
        error "Docker is not installed"
        return 1
    fi
    
    if ! docker info >/dev/null 2>&1; then
        error "Docker is not running"
        return 1
    fi
    
    success "Docker is installed and running"
}

# Check ports
check_ports() {
    log "Checking port availability..."
    
    local ports=(5432 8180 9092 6379 8080 8081 8082 8083 8084 8085 8086 8087 8088 3000)
    local busy_ports=()
    
    for port in "${ports[@]}"; do
        if lsof -Pi :$port -sTCP:LISTEN -t >/dev/null 2>&1; then
            busy_ports+=($port)
        fi
    done
    
    if [ ${#busy_ports[@]} -gt 0 ]; then
        warning "Ports in use: ${busy_ports[*]}"
        log "Use 'lsof -Pi :[PORT] -sTCP:LISTEN' to see what's using each port"
    else
        success "All required ports are available"
    fi
}

# Check JAR files
check_jar_files() {
    log "Checking JAR files..."
    
    local services=("da-discovery" "da-catalog" "da-policyengine" "da-reporting" "da-autolabel" "da-autoarchival" "da-autodelete" "da-autocompliance" "da-admin-service")
    local missing_jars=()
    
    for service in "${services[@]}"; do
        local jar_file="${PROJECT_ROOT}/${service}/build/libs/${service}.jar"
        if [ ! -f "$jar_file" ]; then
            missing_jars+=($service)
        fi
    done
    
    if [ ${#missing_jars[@]} -gt 0 ]; then
        warning "Missing JAR files for: ${missing_jars[*]}"
        log "Run './gradlew bootJar' in each service directory to build"
    else
        success "All JAR files are present"
    fi
}

# Check Dockerfiles
check_dockerfiles() {
    log "Checking Dockerfiles..."
    
    local services=("da-discovery" "da-catalog" "da-policyengine" "da-reporting" "da-autolabel" "da-autoarchival" "da-autodelete" "da-autocompliance" "da-admin-service" "new-ui")
    local missing_dockerfiles=()
    
    for service in "${services[@]}"; do
        local dockerfile="${PROJECT_ROOT}/${service}/src/main/docker/Dockerfile"
        if [ ! -f "$dockerfile" ]; then
            missing_dockerfiles+=($service)
        fi
    done
    
    if [ ${#missing_dockerfiles[@]} -gt 0 ]; then
        error "Missing Dockerfiles for: ${missing_dockerfiles[*]}"
    else
        success "All Dockerfiles are present"
    fi
}

# Check application properties
check_application_properties() {
    log "Checking application.properties files..."
    
    local services=("da-discovery" "da-catalog" "da-policyengine" "da-reporting" "da-autolabel" "da-autoarchival" "da-autodelete" "da-autocompliance" "da-admin-service")
    local missing_props=()
    
    for service in "${services[@]}"; do
        local props_file="${PROJECT_ROOT}/${service}/src/main/resources/application.properties"
        local yml_file="${PROJECT_ROOT}/${service}/src/main/resources/config/application.yml"
        
        if [ ! -f "$props_file" ] && [ ! -f "$yml_file" ]; then
            missing_props+=($service)
        fi
    done
    
    if [ ${#missing_props[@]} -gt 0 ]; then
        warning "Missing configuration files for: ${missing_props[*]}"
    else
        success "All configuration files are present"
    fi
}

# Check infrastructure services
check_infrastructure() {
    log "Checking infrastructure services..."
    
    local services=("postgresql" "keycloak" "kafka" "redis")
    
    for service in "${services[@]}"; do
        if docker ps --filter "name=dalab-${service}" --filter "status=running" --quiet | grep -q .; then
            success "${service} is running"
        else
            error "${service} is not running"
        fi
    done
}

# Check service logs
check_service_logs() {
    log "Checking recent service logs for errors..."
    
    local services=("postgresql" "keycloak" "kafka" "redis")
    
    for service in "${services[@]}"; do
        local container_name="dalab-${service}"
        if docker ps --filter "name=${container_name}" --quiet | grep -q .; then
            local errors=$(docker logs --tail=50 "${container_name}" 2>&1 | grep -i "error\|exception\|failed" | wc -l)
            if [ "$errors" -gt 0 ]; then
                warning "${service} has ${errors} recent error messages"
                log "Check with: docker logs ${container_name}"
            else
                success "${service} has no recent errors"
            fi
        fi
    done
}

# Main diagnostic function
main() {
    echo "🔍 DALab Startup Issues Diagnostic Report"
    echo "========================================"
    echo ""
    
    check_docker
    echo ""
    
    check_ports
    echo ""
    
    check_jar_files
    echo ""
    
    check_dockerfiles
    echo ""
    
    check_application_properties
    echo ""
    
    check_infrastructure
    echo ""
    
    check_service_logs
    echo ""
    
    log "Diagnostic complete. See above for any issues found."
}

# Execute main function
main "$@"
EOF
    
    chmod +x "$diagnostic_script"
    success "Created diagnostic script"
}

# Main execution
main() {
    local command="${1:-all}"
    
    echo "🔧 DALab Microservices Startup Issues Fix"
    echo "========================================"
    echo ""
    
    case "$command" in
        "all")
            fix_application_properties
            echo ""
            fix_dockerfiles
            echo ""
            fix_startup_script
            echo ""
            create_microservices_compose
            echo ""
            create_unified_startup_script
            echo ""
            create_diagnostic_script
            echo ""
            success "✅ All fixes applied successfully!"
            echo ""
            log "Next steps:"
            echo "1. Run the diagnostic script: deployment/scripts/diagnose-startup-issues.sh"
            echo "2. Start services: deployment/scripts/start-all-unified.sh"
            echo "3. Check status: deployment/scripts/start-all-unified.sh status"
            ;;
        "props")
            fix_application_properties
            ;;
        "docker")
            fix_dockerfiles
            ;;
        "script")
            fix_startup_script
            ;;
        "compose")
            create_microservices_compose
            ;;
        "unified")
            create_unified_startup_script
            ;;
        "diagnostic")
            create_diagnostic_script
            ;;
        "--help"|"-h")
            echo "Usage: $0 [COMMAND]"
            echo ""
            echo "Commands:"
            echo "  all          Apply all fixes (default)"
            echo "  props        Fix application.properties files only"
            echo "  docker       Fix Dockerfiles only"
            echo "  script       Fix startup script only"
            echo "  compose      Create microservices compose file only"
            echo "  unified      Create unified startup script only"
            echo "  diagnostic   Create diagnostic script only"
            echo ""
            exit 0
            ;;
        *)
            error "Unknown command: $command"
            echo "Use --help for usage information"
            exit 1
            ;;
    esac
}

# Execute main function
main "$@" 