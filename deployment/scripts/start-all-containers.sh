#!/bin/bash

# DALab Complete Container Environment Startup Script
# Starts ALL DALab services as Docker containers including UI

set -e

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

# Configuration
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "${SCRIPT_DIR}/../.." && pwd)"
UI_DOCKER_DIR="${PROJECT_ROOT}/new-ui/src/main/docker"
COMPOSE_FILE="${UI_DOCKER_DIR}/docker-compose.dev.yml"
LOG_DIR="${PROJECT_ROOT}/deployment/logs/dev"

# Create log directory
mkdir -p "${LOG_DIR}"

# Logging functions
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

# Build all microservices
build_microservices() {
    log "🏗️  Building all microservices..."
    
    cd "${PROJECT_ROOT}"
    
    # Use the existing build script
    if [ -f "deployment/scripts/build-all.sh" ]; then
        bash deployment/scripts/build-all.sh
    else
        # Fallback to Gradle build
        ./gradlew build -x test
    fi
    
    success "All microservices built successfully"
}

# Build UI
build_ui() {
    log "🎨 Building UI application..."
    
    cd "${PROJECT_ROOT}/new-ui/frontend"
    
    if [ ! -d "node_modules" ]; then
        log "Installing UI dependencies..."
        npm install
    fi
    
    log "Building UI for production..."
    npm run build
    
    success "UI built successfully"
}

# Create complete docker-compose file
create_complete_compose() {
    log "📝 Creating complete docker-compose configuration..."
    
    cd "${UI_DOCKER_DIR}"
    
    # Create enhanced docker-compose that includes microservices
    cat > docker-compose.complete.yml << 'EOF'
version: '3.8'

# DALab Complete Container Environment
# All infrastructure + all microservices + UI as containers

services:
  # Infrastructure Services (from existing config)
  postgresql:
    image: postgres:15.1
    container_name: dalab-postgresql-complete
    volumes:
      - postgresql-data:/var/lib/postgresql/data
      - ../../../../docker/init-scripts:/docker-entrypoint-initdb.d
    environment:
      - POSTGRES_USER=dalab
      - POSTGRES_PASSWORD=dalab
      - POSTGRES_DB=dalab
      - POSTGRES_MULTIPLE_DATABASES=dalab_common,da_discovery,da_catalog,da_policyengine,da_reporting,da_autolabel,da_autoarchival,da_autodelete,da_autocompliance,da_admin
    ports:
      - "5432:5432"
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U dalab -d dalab"]
      interval: 10s
      timeout: 5s
      retries: 5
    restart: unless-stopped
    networks:
      - dalab-complete

  keycloak:
    image: quay.io/keycloak/keycloak:23.0.1
    container_name: dalab-keycloak-complete
    command: 'start-dev --import-realm'
    volumes:
      - keycloak_data:/opt/keycloak/data
      - ./keycloak-import:/opt/keycloak/data/import
      - ./keycloak-health-check.sh:/opt/keycloak/health-check.sh
      - ../../../../docker/keycloak/realm-config:/opt/keycloak/data/import-main
    environment:
      KC_DB: dev-file
      KEYCLOAK_ADMIN: admin
      KEYCLOAK_ADMIN_PASSWORD: admin123
      KC_FEATURES: scripts
      KC_HTTP_PORT: 8080
      KC_HTTPS_PORT: 8443
      KC_HEALTH_ENABLED: true
      KC_HOSTNAME_STRICT: false
      KC_HOSTNAME_STRICT_HTTPS: false
      # Social Login Environment Variables
      GOOGLE_CLIENT_ID: ${GOOGLE_CLIENT_ID:-your-google-client-id}
      GOOGLE_CLIENT_SECRET: ${GOOGLE_CLIENT_SECRET:-your-google-client-secret}
      FACEBOOK_APP_ID: ${FACEBOOK_APP_ID:-your-facebook-app-id}
      FACEBOOK_APP_SECRET: ${FACEBOOK_APP_SECRET:-your-facebook-app-secret}
    ports:
      - "8180:8080"
      - "8443:8443"
    depends_on:
      - postgresql
    restart: unless-stopped
    networks:
      - dalab-complete

  kafka:
    image: confluentinc/cp-kafka:7.5.3
    container_name: dalab-kafka-complete
    depends_on:
      - zookeeper
    ports:
      - "9092:9092"
    environment:
      KAFKA_BROKER_ID: 1
      KAFKA_ZOOKEEPER_CONNECT: zookeeper:2181
      KAFKA_ADVERTISED_LISTENERS: PLAINTEXT://kafka:29092,PLAINTEXT_HOST://localhost:9092
      KAFKA_LISTENER_SECURITY_PROTOCOL_MAP: PLAINTEXT:PLAINTEXT,PLAINTEXT_HOST:PLAINTEXT
      KAFKA_INTER_BROKER_LISTENER_NAME: PLAINTEXT
      KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR: 1
      KAFKA_AUTO_CREATE_TOPICS_ENABLE: "true"
    volumes:
      - kafka-data:/var/lib/kafka/data
    restart: unless-stopped
    networks:
      - dalab-complete

  zookeeper:
    image: confluentinc/cp-zookeeper:7.5.3
    container_name: dalab-zookeeper-complete
    environment:
      ZOOKEEPER_CLIENT_PORT: 2181
      ZOOKEEPER_TICK_TIME: 2000
    ports:
      - "2181:2181"
    volumes:
      - zookeeper-data:/var/lib/zookeeper/data
    restart: unless-stopped
    networks:
      - dalab-complete

  redis:
    image: redis:7.2-alpine
    container_name: dalab-redis-complete
    ports:
      - "6379:6379"
    command: redis-server --appendonly yes
    volumes:
      - redis-data:/data
    restart: unless-stopped
    networks:
      - dalab-complete

  # Microservices (as containers)
  da-discovery:
    build:
      context: ../../../../da-discovery
      dockerfile: Dockerfile
    container_name: dalab-da-discovery
    environment:
      - SPRING_PROFILES_ACTIVE=docker
      - SPRING_DATASOURCE_URL=jdbc:postgresql://postgresql:5432/da_discovery
      - SPRING_DATASOURCE_USERNAME=da_discovery_user
      - SPRING_DATASOURCE_PASSWORD=da_discovery_pass
      - KEYCLOAK_AUTH_SERVER_URL=http://keycloak:8080
      - KAFKA_BOOTSTRAP_SERVERS=kafka:29092
      - REDIS_HOST=redis
    ports:
      - "8081:8080"
    depends_on:
      - postgresql
      - keycloak
      - kafka
      - redis
    restart: unless-stopped
    networks:
      - dalab-complete

  da-catalog:
    build:
      context: ../../../../da-catalog
      dockerfile: Dockerfile
    container_name: dalab-da-catalog
    environment:
      - SPRING_PROFILES_ACTIVE=docker
      - SPRING_DATASOURCE_URL=jdbc:postgresql://postgresql:5432/da_catalog
      - SPRING_DATASOURCE_USERNAME=da_catalog_user
      - SPRING_DATASOURCE_PASSWORD=da_catalog_pass
      - KEYCLOAK_AUTH_SERVER_URL=http://keycloak:8080
      - KAFKA_BOOTSTRAP_SERVERS=kafka:29092
      - REDIS_HOST=redis
    ports:
      - "8082:8080"
    depends_on:
      - postgresql
      - keycloak
      - kafka
      - redis
    restart: unless-stopped
    networks:
      - dalab-complete

  da-policyengine:
    build:
      context: ../../../../da-policyengine
      dockerfile: Dockerfile
    container_name: dalab-da-policyengine
    environment:
      - SPRING_PROFILES_ACTIVE=docker
      - SPRING_DATASOURCE_URL=jdbc:postgresql://postgresql:5432/da_policyengine
      - SPRING_DATASOURCE_USERNAME=da_policyengine_user
      - SPRING_DATASOURCE_PASSWORD=da_policyengine_pass
      - KEYCLOAK_AUTH_SERVER_URL=http://keycloak:8080
      - KAFKA_BOOTSTRAP_SERVERS=kafka:29092
      - REDIS_HOST=redis
    ports:
      - "8083:8080"
    depends_on:
      - postgresql
      - keycloak
      - kafka
      - redis
    restart: unless-stopped
    networks:
      - dalab-complete

  da-reporting:
    build:
      context: ../../../../da-reporting
      dockerfile: Dockerfile
    container_name: dalab-da-reporting
    environment:
      - SPRING_PROFILES_ACTIVE=docker
      - SPRING_DATASOURCE_URL=jdbc:postgresql://postgresql:5432/da_reporting
      - SPRING_DATASOURCE_USERNAME=da_reporting_user
      - SPRING_DATASOURCE_PASSWORD=da_reporting_pass
      - KEYCLOAK_AUTH_SERVER_URL=http://keycloak:8080
      - KAFKA_BOOTSTRAP_SERVERS=kafka:29092
      - REDIS_HOST=redis
    ports:
      - "8084:8080"
    depends_on:
      - postgresql
      - keycloak
      - kafka
      - redis
    restart: unless-stopped
    networks:
      - dalab-complete

  da-autolabel:
    build:
      context: ../../../../da-autolabel
      dockerfile: Dockerfile
    container_name: dalab-da-autolabel
    environment:
      - SPRING_PROFILES_ACTIVE=docker
      - SPRING_DATASOURCE_URL=jdbc:postgresql://postgresql:5432/da_autolabel
      - SPRING_DATASOURCE_USERNAME=da_autolabel_user
      - SPRING_DATASOURCE_PASSWORD=da_autolabel_pass
      - KEYCLOAK_AUTH_SERVER_URL=http://keycloak:8080
      - KAFKA_BOOTSTRAP_SERVERS=kafka:29092
      - REDIS_HOST=redis
      - OPENAI_API_KEY=${OPENAI_API_KEY:-your-openai-key}
      - OLLAMA_HOST=${OLLAMA_HOST:-http://host.docker.internal:11434}
    ports:
      - "8085:8080"
    depends_on:
      - postgresql
      - keycloak
      - kafka
      - redis
    restart: unless-stopped
    networks:
      - dalab-complete

  da-autoarchival:
    build:
      context: ../../../../da-autoarchival
      dockerfile: Dockerfile
    container_name: dalab-da-autoarchival
    environment:
      - SPRING_PROFILES_ACTIVE=docker
      - SPRING_DATASOURCE_URL=jdbc:postgresql://postgresql:5432/da_autoarchival
      - SPRING_DATASOURCE_USERNAME=da_autoarchival_user
      - SPRING_DATASOURCE_PASSWORD=da_autoarchival_pass
      - KEYCLOAK_AUTH_SERVER_URL=http://keycloak:8080
      - KAFKA_BOOTSTRAP_SERVERS=kafka:29092
      - REDIS_HOST=redis
    ports:
      - "8086:8080"
    depends_on:
      - postgresql
      - keycloak
      - kafka
      - redis
    restart: unless-stopped
    networks:
      - dalab-complete

  da-autodelete:
    build:
      context: ../../../../da-autodelete
      dockerfile: Dockerfile
    container_name: dalab-da-autodelete
    environment:
      - SPRING_PROFILES_ACTIVE=docker
      - SPRING_DATASOURCE_URL=jdbc:postgresql://postgresql:5432/da_autodelete
      - SPRING_DATASOURCE_USERNAME=da_autodelete_user
      - SPRING_DATASOURCE_PASSWORD=da_autodelete_pass
      - KEYCLOAK_AUTH_SERVER_URL=http://keycloak:8080
      - KAFKA_BOOTSTRAP_SERVERS=kafka:29092
      - REDIS_HOST=redis
    ports:
      - "8087:8080"
    depends_on:
      - postgresql
      - keycloak
      - kafka
      - redis
    restart: unless-stopped
    networks:
      - dalab-complete

  da-autocompliance:
    build:
      context: ../../../../da-autocompliance
      dockerfile: Dockerfile
    container_name: dalab-da-autocompliance
    environment:
      - SPRING_PROFILES_ACTIVE=docker
      - SPRING_DATASOURCE_URL=jdbc:postgresql://postgresql:5432/da_autocompliance
      - SPRING_DATASOURCE_USERNAME=da_autocompliance_user
      - SPRING_DATASOURCE_PASSWORD=da_autocompliance_pass
      - KEYCLOAK_AUTH_SERVER_URL=http://keycloak:8080
      - KAFKA_BOOTSTRAP_SERVERS=kafka:29092
      - REDIS_HOST=redis
    ports:
      - "8088:8080"
    depends_on:
      - postgresql
      - keycloak
      - kafka
      - redis
    restart: unless-stopped
    networks:
      - dalab-complete

  da-admin-service:
    build:
      context: ../../../../da-admin-service
      dockerfile: Dockerfile
    container_name: dalab-da-admin-service
    environment:
      - SPRING_PROFILES_ACTIVE=docker
      - SPRING_DATASOURCE_URL=jdbc:postgresql://postgresql:5432/da_admin
      - SPRING_DATASOURCE_USERNAME=da_admin_user
      - SPRING_DATASOURCE_PASSWORD=da_admin_pass
      - KEYCLOAK_AUTH_SERVER_URL=http://keycloak:8080
      - KAFKA_BOOTSTRAP_SERVERS=kafka:29092
      - REDIS_HOST=redis
    ports:
      - "8089:8080"
    depends_on:
      - postgresql
      - keycloak
      - kafka
      - redis
    restart: unless-stopped
    networks:
      - dalab-complete

  # UI Frontend (as container)
  dalab-ui:
    build:
      context: ../../../../new-ui/frontend
      dockerfile: Dockerfile.prod
    container_name: dalab-ui-frontend
    environment:
      - REACT_APP_KEYCLOAK_URL=http://localhost:8180
      - REACT_APP_API_BASE_URL=http://localhost
    ports:
      - "3000:80"
    depends_on:
      - keycloak
      - da-discovery
      - da-catalog
      - da-policyengine
      - da-reporting
      - da-autolabel
      - da-autoarchival
      - da-autodelete
      - da-autocompliance
      - da-admin-service
    restart: unless-stopped
    networks:
      - dalab-complete

  # Monitoring
  kafka-ui:
    image: provectuslabs/kafka-ui:latest
    container_name: dalab-kafka-ui-complete
    depends_on:
      - kafka
    ports:
      - "8080:8080"
    environment:
      KAFKA_CLUSTERS_0_NAME: dalab-complete
      KAFKA_CLUSTERS_0_BOOTSTRAPSERVERS: kafka:29092
      KAFKA_CLUSTERS_0_ZOOKEEPER: zookeeper:2181
    restart: unless-stopped
    networks:
      - dalab-complete

networks:
  dalab-complete:
    driver: bridge

volumes:
  postgresql-data:
    driver: local
  kafka-data:
    driver: local
  redis-data:
    driver: local
  zookeeper-data:
    driver: local
  keycloak_data:
    driver: local
EOF

    success "Complete docker-compose configuration created"
}

# Main startup function
start_complete_environment() {
    log "🚀 Starting Complete DALab Container Environment"
    log "This will start ALL services as Docker containers including UI"
    
    # Check prerequisites
    log "Checking prerequisites..."
    
    if ! command -v docker &> /dev/null; then
        error "Docker is not installed or not in PATH"
        exit 1
    fi
    
    if ! command -v docker-compose &> /dev/null; then
        error "Docker Compose is not installed or not in PATH"
        exit 1
    fi
    
    # Build everything first
    log "📦 Building all components..."
    build_microservices
    build_ui
    
    # Create complete compose file
    create_complete_compose
    
    # Change to UI docker directory
    cd "${UI_DOCKER_DIR}"
    
    # Stop any existing containers
    log "Stopping existing containers..."
    docker-compose -f docker-compose.complete.yml down > "${LOG_DIR}/complete-startup.log" 2>&1 || true
    
    # Start everything
    log "🌟 Starting complete DALab environment..."
    log "This may take several minutes as Docker images are built and containers started..."
    
    # Start infrastructure first
    docker-compose -f docker-compose.complete.yml up -d postgresql keycloak kafka zookeeper redis >> "${LOG_DIR}/complete-startup.log" 2>&1
    
    log "⏳ Waiting for infrastructure to be ready..."
    sleep 30
    
    # Start microservices
    log "🚀 Starting all microservices..."
    docker-compose -f docker-compose.complete.yml up -d da-discovery da-catalog da-policyengine da-reporting da-autolabel da-autoarchival da-autodelete da-autocompliance da-admin-service >> "${LOG_DIR}/complete-startup.log" 2>&1
    
    log "⏳ Waiting for microservices to be ready..."
    sleep 45
    
    # Start UI and monitoring
    log "🎨 Starting UI and monitoring..."
    docker-compose -f docker-compose.complete.yml up -d dalab-ui kafka-ui >> "${LOG_DIR}/complete-startup.log" 2>&1
    
    log "⏳ Final startup wait..."
    sleep 15
    
    # Display service status
    log "📋 Complete Environment Status:"
    echo ""
    docker-compose -f docker-compose.complete.yml ps
    echo ""
    
    # Display URLs
    success "✅ Complete DALab Environment Started!"
    log "🌐 Access URLs:"
    echo ""
    echo "  🎯 DALab Application:  http://localhost:3000"
    echo "  🔐 Keycloak Admin:     http://localhost:8180 (admin/admin123)"
    echo "  📊 Kafka UI:           http://localhost:8080"
    echo ""
    echo "  🔧 Microservice APIs:"
    echo "    Discovery:     http://localhost:8081"
    echo "    Catalog:       http://localhost:8082"
    echo "    Policy Engine: http://localhost:8083"
    echo "    Reporting:     http://localhost:8084"
    echo "    AutoLabel:     http://localhost:8085"
    echo "    AutoArchival:  http://localhost:8086"
    echo "    AutoDelete:    http://localhost:8087"
    echo "    AutoCompliance:http://localhost:8088"
    echo "    Admin Service: http://localhost:8089"
    echo ""
    echo "  🔑 Test Users:"
    echo "    admin / admin (ADMIN)"
    echo "    policy.manager / password (POLICY_MANAGER)"
    echo "    data.steward / password (DATA_STEWARD)"
    echo "    data.engineer / password (DATA_ENGINEER)"
    echo "    user / password (USER)"
    echo ""
    
    success "🎉 Ready to use! Access the application at http://localhost:3000"
}

# Stop function
stop_complete_environment() {
    log "🛑 Stopping complete DALab environment..."
    cd "${UI_DOCKER_DIR}"
    docker-compose -f docker-compose.complete.yml down
    success "All services stopped"
}

# Handle script arguments
case "$1" in
    --help|-h)
        echo "DALab Complete Container Environment Script"
        echo ""
        echo "Usage: $0 [COMMAND]"
        echo ""
        echo "Commands:"
        echo "  start     Start complete environment (default)"
        echo "  stop      Stop all containers"
        echo "  restart   Restart complete environment"
        echo "  build     Build all components without starting"
        echo "  logs      Show logs from all containers"
        echo "  status    Show status of all containers"
        echo ""
        echo "This script starts ALL DALab services as Docker containers:"
        echo "  ✅ Infrastructure (PostgreSQL, Keycloak, Kafka, Redis)"
        echo "  ✅ All 9 Microservices (as containers)"
        echo "  ✅ UI Frontend (as container)"
        echo "  ✅ Monitoring (Kafka UI)"
        ;;
    stop)
        stop_complete_environment
        ;;
    restart)
        stop_complete_environment
        start_complete_environment
        ;;
    build)
        log "🏗️  Building all components..."
        build_microservices
        build_ui
        create_complete_compose
        success "All components built and configured"
        ;;
    logs)
        cd "${UI_DOCKER_DIR}"
        docker-compose -f docker-compose.complete.yml logs -f
        ;;
    status)
        cd "${UI_DOCKER_DIR}"
        docker-compose -f docker-compose.complete.yml ps
        ;;
    start|*)
        start_complete_environment
        ;;
esac 