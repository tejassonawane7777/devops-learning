#!/bin/bash

# DALab Development Environment Startup Script
# Starts the complete development stack with proper dependency ordering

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
DEV_ENV_DIR="${PROJECT_ROOT}/deployment/environments/dev"
COMPOSE_FILE="${DEV_ENV_DIR}/docker-compose.yml"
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

# Check if service is healthy
check_service_health() {
    local service_name=$1
    local health_url=$2
    local max_attempts=30
    local attempt=0
    
    log "Waiting for ${service_name} to be healthy..."
    
    while [ $attempt -lt $max_attempts ]; do
        if curl -s -f "${health_url}" > /dev/null 2>&1; then
            success "${service_name} is healthy"
            return 0
        fi
        
        attempt=$((attempt + 1))
        sleep 5
    done
    
    error "${service_name} failed to become healthy after $((max_attempts * 5)) seconds"
    return 1
}

# Wait for database to be ready
wait_for_database() {
    log "Waiting for PostgreSQL to be ready..."
    
    local max_attempts=30
    local attempt=0
    
    while [ $attempt -lt $max_attempts ]; do
        if docker-compose -f "${COMPOSE_FILE}" exec -T postgres pg_isready -U admin > /dev/null 2>&1; then
            success "PostgreSQL is ready"
            return 0
        fi
        
        attempt=$((attempt + 1))
        sleep 5
    done
    
    error "PostgreSQL failed to become ready"
    return 1
}

# Main startup function
start_dev_environment() {
    log "🚀 Starting DALab Development Environment"
    log "Project Root: ${PROJECT_ROOT}"
    log "Docker Compose: ${COMPOSE_FILE}"
    log "Logs: ${LOG_DIR}"
    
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
    
    if [ ! -f "${COMPOSE_FILE}" ]; then
        error "Docker Compose file not found: ${COMPOSE_FILE}"
        exit 1
    fi
    
    # Change to dev environment directory
    cd "${DEV_ENV_DIR}"
    
    # Stop any existing containers
    log "Stopping existing containers..."
    docker-compose down > "${LOG_DIR}/startup.log" 2>&1 || true
    
    # Start infrastructure services first
    log "🏗️  Starting infrastructure services..."
    docker-compose up -d postgres >> "${LOG_DIR}/startup.log" 2>&1
    
    # Wait for database
    sleep 10
    wait_for_database
    
    # Start Keycloak
    log "🔐 Starting Keycloak..."
    docker-compose up -d keycloak >> "${LOG_DIR}/startup.log" 2>&1
    
    # Start Kafka and Redis
    log "📨 Starting Kafka and Redis..."
    docker-compose up -d kafka redis >> "${LOG_DIR}/startup.log" 2>&1
    
    # Wait for Kafka to be ready
    log "Waiting for Kafka to be ready..."
    sleep 15
    
    # Start monitoring services
    log "📊 Starting monitoring services..."
    docker-compose up -d kafka-ui >> "${LOG_DIR}/startup.log" 2>&1
    
    # Health checks for critical services
    sleep 10
    
    log "🔍 Performing health checks..."
    
    # Check PostgreSQL
    if ! wait_for_database; then
        error "Database health check failed"
        exit 1
    fi
    
    # Check Keycloak (with retry)
    check_service_health "Keycloak" "http://localhost:8180/auth/realms/jhipster" || warning "Keycloak may still be starting"
    
    # Check Kafka UI
    check_service_health "Kafka UI" "http://localhost:8080" || warning "Kafka UI may still be starting"
    
    success "✅ Infrastructure services are running"
    
    # Display service status
    log "📋 Service Status:"
    echo ""
    docker-compose ps
    echo ""
    
    # Display service URLs
    log "🌐 Service URLs:"
    echo "  Frontend:     http://localhost:3000 (start manually: cd new-ui/frontend && npm start)"
    echo "  Keycloak:     http://localhost:8180"
    echo "  Kafka UI:     http://localhost:8080"
    echo "  PostgreSQL:   localhost:5432"
    echo "  Redis:        localhost:6379"
    echo ""
    
    log "🎯 Microservice Ports (when running):"
    echo "  da-discovery:      http://localhost:8081"
    echo "  da-catalog:        http://localhost:8082"
    echo "  da-policyengine:   http://localhost:8083"
    echo "  da-reporting:      http://localhost:8084"
    echo "  da-autolabel:      http://localhost:8085"
    echo "  da-autoarchival:   http://localhost:8086"
    echo "  da-autodelete:     http://localhost:8087"
    echo "  da-autocompliance: http://localhost:8088"
    echo "  da-admin-service:  http://localhost:8089"
    echo ""
    
    log "🔑 Test Users:"
    echo "  admin / admin (ADMIN)"
    echo "  policy.manager / password (POLICY_MANAGER)"
    echo "  data.steward / password (DATA_STEWARD)"
    echo "  data.engineer / password (DATA_ENGINEER)"
    echo "  user / password (USER)"
    echo ""
    
    log "🛠️  Next Steps:"
    echo "  1. Start microservices: Run individual services from IDE or use deployment/scripts/start-services.sh"
    echo "  2. Start frontend: cd new-ui/frontend && npm start"
    echo "  3. Access application: http://localhost:3000"
    echo "  4. Monitor logs: deployment/scripts/logs.sh"
    echo ""
    
    success "🎉 DALab Development Environment started successfully!"
}

# Handle script arguments
case "$1" in
    --help|-h)
        echo "DALab Development Environment Startup Script"
        echo ""
        echo "Usage: $0 [OPTIONS]"
        echo ""
        echo "Options:"
        echo "  --infrastructure-only, -i    Start only infrastructure services"
        echo "  --clean, -c                  Clean up before starting"
        echo "  --logs, -l                   Show logs after starting"
        echo "  --help, -h                   Show this help message"
        echo ""
        echo "Examples:"
        echo "  $0                          # Start full development environment"
        echo "  $0 --infrastructure-only    # Start only infrastructure"
        echo "  $0 --clean                  # Clean and start environment"
        ;;
    --infrastructure-only|-i)
        log "Starting infrastructure services only..."
        start_dev_environment
        ;;
    --clean|-c)
        log "🧹 Cleaning environment before starting..."
        cd "${DEV_ENV_DIR}"
        docker-compose down -v > "${LOG_DIR}/cleanup.log" 2>&1 || true
        docker system prune -f >> "${LOG_DIR}/cleanup.log" 2>&1 || true
        success "Environment cleaned"
        start_dev_environment
        ;;
    --logs|-l)
        start_dev_environment
        log "📋 Showing service logs..."
        cd "${DEV_ENV_DIR}"
        docker-compose logs -f
        ;;
    *)
        start_dev_environment
        ;;
esac 