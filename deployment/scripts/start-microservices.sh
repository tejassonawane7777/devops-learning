#!/bin/bash

# DALab Microservices Startup Script
# Common script to start all microservices with configurable environment settings

set -e

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

# Configuration defaults (can be overridden by environment scripts)
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "${SCRIPT_DIR}/../.." && pwd)"
LOG_DIR="${PROJECT_ROOT}/deployment/logs/${ENVIRONMENT:-dev}"
STARTUP_MODE="${STARTUP_MODE:-docker}"  # docker | jar | build-and-run
BUILD_FIRST="${BUILD_FIRST:-true}"
WAIT_FOR_HEALTH="${WAIT_FOR_HEALTH:-true}"
PARALLEL_START="${PARALLEL_START:-true}"

# Default environment variables (can be overridden)
export SPRING_PROFILES_ACTIVE="${SPRING_PROFILES_ACTIVE:-dev}"
export DATABASE_URL="${DATABASE_URL:-jdbc:postgresql://localhost:5432}"
export KAFKA_BOOTSTRAP_SERVERS="${KAFKA_BOOTSTRAP_SERVERS:-localhost:9092}"
export KEYCLOAK_AUTH_SERVER_URL="${KEYCLOAK_AUTH_SERVER_URL:-http://localhost:8180}"
export REDIS_URL="${REDIS_URL:-redis://localhost:6379}"

# Microservices configuration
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

# Service dependencies (services that must start before others)
declare -A SERVICE_DEPS=(
    ["da-admin-service"]="da-discovery da-catalog"
    ["da-policyengine"]="da-catalog"
    ["da-reporting"]="da-catalog da-policyengine"
)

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

# Check if port is available
check_port() {
    local port=$1
    # Use netstat instead of lsof for better cross-platform compatibility
    if command -v lsof >/dev/null 2>&1; then
        if lsof -Pi :$port -sTCP:LISTEN -t >/dev/null 2>&1; then
            return 1
        else
            return 0
        fi
    elif command -v netstat >/dev/null 2>&1; then
        if netstat -tuln 2>/dev/null | grep -q ":$port "; then
            return 1
        else
            return 0
        fi
    elif command -v ss >/dev/null 2>&1; then
        if ss -tuln 2>/dev/null | grep -q ":$port "; then
            return 1
        else
            return 0
        fi
    else
        # Fallback: try to connect to port
        if timeout 1 bash -c "echo >/dev/tcp/localhost/$port" 2>/dev/null; then
            return 1
        else
            return 0
        fi
    fi
}

# Wait for service health
wait_for_service_health() {
    local service_name=$1
    local port=$2
    local max_attempts=30
    local attempt=0
    
    log "Waiting for ${service_name} to be healthy on port ${port}..."
    
    while [ $attempt -lt $max_attempts ]; do
        if curl -s -f "http://localhost:${port}/actuator/health" > /dev/null 2>&1; then
            success "${service_name} is healthy"
            return 0
        fi
        
        attempt=$((attempt + 1))
        sleep 5
    done
    
    error "${service_name} failed to become healthy after $((max_attempts * 5)) seconds"
    return 1
}

# Build microservice
build_service() {
    local service_name=$1
    
    log "🏗️  Building ${service_name}..."
    cd "${PROJECT_ROOT}/${service_name}"
    
    if [ "$STARTUP_MODE" = "docker" ]; then
        # Use harmonized Docker build approach
        log "Using harmonized Docker build for ${service_name}..."
        
        # Check if JAR exists (handle different naming conventions)
        local jar_exists=false
        if [ "$service_name" = "new-ui" ]; then
            # new-ui uses different naming: dalab-ui-*.jar
            if ls build/libs/dalab-ui-*.jar 1> /dev/null 2>&1; then
                jar_exists=true
            fi
        else
            # Other services use standard naming: service-name.jar
            if [ -f "build/libs/${service_name}.jar" ]; then
                jar_exists=true
            fi
        fi
        
        # Build JAR if it doesn't exist
        if [ "$jar_exists" = false ]; then
            log "Building JAR for ${service_name}..."
            if [ "$service_name" = "new-ui" ]; then
                # new-ui needs frontend build as well
                ./gradlew build > "${LOG_DIR}/${service_name}-jar-build.log" 2>&1
            else
                ./gradlew bootJar > "${LOG_DIR}/${service_name}-jar-build.log" 2>&1
            fi
            
            if [ $? -ne 0 ]; then
                error "Failed to build JAR for ${service_name}"
                return 1
            fi
        fi
        
        # Then build Docker image using the standardized Dockerfile
        if [ -f "src/main/docker/Dockerfile" ]; then
            log "Building Docker image for ${service_name} using src/main/docker/Dockerfile..."
            docker build \
                --file src/main/docker/Dockerfile \
                --tag "dalab/${service_name}:latest" \
                --tag "dalab/${service_name}:${VERSION:-latest}" \
                . > "${LOG_DIR}/${service_name}-docker-build.log" 2>&1
            
            if [ $? -ne 0 ]; then
                error "Failed to build Docker image for ${service_name}"
                return 1
            fi
        else
            error "Harmonized Dockerfile not found for ${service_name} at src/main/docker/Dockerfile"
            return 1
        fi
    else
        # Build JAR only for non-docker modes
        if [ "$service_name" = "new-ui" ]; then
            ./gradlew build > "${LOG_DIR}/${service_name}-build.log" 2>&1
        else
            ./gradlew bootJar > "${LOG_DIR}/${service_name}-build.log" 2>&1
        fi
        
        if [ $? -ne 0 ]; then
            error "Failed to build ${service_name}"
            return 1
        fi
    fi
    
    success "${service_name} built successfully"
}

# Start microservice
start_service() {
    local service_name=$1
    local port=$2
    
    log "🚀 Starting ${service_name} on port ${port}..."
    
    # Check if port is available
    if ! check_port $port; then
        warning "Port ${port} is already in use, ${service_name} may already be running"
        return 0
    fi
    
    cd "${PROJECT_ROOT}/${service_name}"
    
    case "$STARTUP_MODE" in
        "docker")
            docker run -d \
                --name "dalab-${service_name}" \
                --network host \
                -e SPRING_PROFILES_ACTIVE="${SPRING_PROFILES_ACTIVE}" \
                -e SERVER_PORT="${port}" \
                -e DATABASE_URL="${DATABASE_URL}" \
                -e KAFKA_BOOTSTRAP_SERVERS="${KAFKA_BOOTSTRAP_SERVERS}" \
                -e KEYCLOAK_AUTH_SERVER_URL="${KEYCLOAK_AUTH_SERVER_URL}" \
                -e REDIS_URL="${REDIS_URL}" \
                --restart unless-stopped \
                "dalab/${service_name}:latest" > "${LOG_DIR}/${service_name}-startup.log" 2>&1
            ;;
        "jar")
            nohup java -jar \
                -Dserver.port=${port} \
                -Dspring.profiles.active=${SPRING_PROFILES_ACTIVE} \
                build/libs/${service_name}.jar \
                > "${LOG_DIR}/${service_name}-startup.log" 2>&1 &
            echo $! > "${LOG_DIR}/${service_name}.pid"
            ;;
        "gradle")
            nohup ./gradlew bootRun \
                -Dserver.port=${port} \
                -Dspring.profiles.active=${SPRING_PROFILES_ACTIVE} \
                > "${LOG_DIR}/${service_name}-startup.log" 2>&1 &
            echo $! > "${LOG_DIR}/${service_name}.pid"
            ;;
    esac
    
    success "${service_name} started"
}

# Stop all services
stop_services() {
    log "🛑 Stopping all microservices..."
    
    for service_name in "${!MICROSERVICES[@]}"; do
        if [ "$STARTUP_MODE" = "docker" ]; then
            docker stop "dalab-${service_name}" 2>/dev/null || true
            docker rm "dalab-${service_name}" 2>/dev/null || true
        else
            if [ -f "${LOG_DIR}/${service_name}.pid" ]; then
                local pid=$(cat "${LOG_DIR}/${service_name}.pid")
                kill $pid 2>/dev/null || true
                rm -f "${LOG_DIR}/${service_name}.pid"
            fi
        fi
        log "Stopped ${service_name}"
    done
    
    success "All microservices stopped"
}

# Get startup order based on dependencies
get_startup_order() {
    local -a ordered_services=()
    local -a remaining_services=()
    
    # Add all services to remaining list
    for service in "${!MICROSERVICES[@]}"; do
        remaining_services+=("$service")
    done
    
    # Process services based on dependencies
    while [ ${#remaining_services[@]} -gt 0 ]; do
        local -a next_batch=()
        local -a new_remaining=()
        
        for service in "${remaining_services[@]}"; do
            local deps=""
            # Safely get dependencies with proper array access check
            if [[ -v SERVICE_DEPS["$service"] ]]; then
                deps="${SERVICE_DEPS[$service]}"
            fi
            local can_start=true
            
            # Check if all dependencies are already started
            if [ -n "$deps" ]; then
                for dep in $deps; do
                    if [[ ! " ${ordered_services[@]} " =~ " $dep " ]]; then
                        can_start=false
                        break
                    fi
                done
            fi
            
            if [ "$can_start" = true ]; then
                next_batch+=("$service")
                ordered_services+=("$service")
            else
                new_remaining+=("$service")
            fi
        done
        
        # Update remaining services array
        remaining_services=("${new_remaining[@]}")
        
        # Output current batch (only if not empty)
        if [ ${#next_batch[@]} -gt 0 ]; then
            echo "${next_batch[@]}"
        fi
        
        # Prevent infinite loop if no progress is made
        if [ ${#next_batch[@]} -eq 0 ] && [ ${#remaining_services[@]} -gt 0 ]; then
            warning "Circular dependency detected or unresolved dependencies for: ${remaining_services[*]}"
            echo "${remaining_services[@]}"
            break
        fi
    done
}

# Start all microservices
start_all_services() {
    log "🚀 Starting all DALab microservices..."
    log "Environment: ${ENVIRONMENT:-dev}"
    log "Startup Mode: ${STARTUP_MODE}"
    log "Spring Profile: ${SPRING_PROFILES_ACTIVE}"
    log "Parallel Start: ${PARALLEL_START}"
    
    # Build services if requested
    if [ "$BUILD_FIRST" = true ]; then
        log "🏗️  Building all microservices..."
        if [ "$PARALLEL_START" = true ]; then
            # Build in parallel
            for service_name in "${!MICROSERVICES[@]}"; do
                build_service "$service_name" &
            done
            wait
        else
            # Build sequentially
            for service_name in "${!MICROSERVICES[@]}"; do
                build_service "$service_name"
            done
        fi
        success "All microservices built"
    fi
    
    # Start services in dependency order
    while IFS=' ' read -ra batch; do
        if [ ${#batch[@]} -gt 0 ]; then
            log "Starting batch: ${batch[*]}"
            
            if [ "$PARALLEL_START" = true ]; then
                # Start batch in parallel
                for service_name in "${batch[@]}"; do
                    start_service "$service_name" "${MICROSERVICES[$service_name]}" &
                done
                wait
            else
                # Start batch sequentially
                for service_name in "${batch[@]}"; do
                    start_service "$service_name" "${MICROSERVICES[$service_name]}"
                done
            fi
            
            # Wait for health checks if requested
            if [ "$WAIT_FOR_HEALTH" = true ]; then
                for service_name in "${batch[@]}"; do
                    wait_for_service_health "$service_name" "${MICROSERVICES[$service_name]}" || warning "Health check failed for ${service_name}"
                done
            fi
        fi
    done < <(get_startup_order)
    
    success "✅ All microservices started successfully!"
}

# Display service status
show_status() {
    log "📋 Microservice Status:"
    echo ""
    printf "%-20s %-8s %-10s %s\n" "SERVICE" "PORT" "STATUS" "URL"
    printf "%-20s %-8s %-10s %s\n" "-------" "----" "------" "---"
    
    for service_name in "${!MICROSERVICES[@]}"; do
        local port="${MICROSERVICES[$service_name]}"
        local status="❌ DOWN"
        local url="http://localhost:${port}"
        
        if curl -s -f "${url}/actuator/health" > /dev/null 2>&1; then
            status="✅ UP"
        elif ! check_port $port; then
            status="🔄 STARTING"
        fi
        
        printf "%-20s %-8s %-10s %s\n" "$service_name" "$port" "$status" "$url"
    done
    echo ""
}

# Main function
main() {
    case "${1:-start}" in
        "start")
            start_all_services
            show_status
            ;;
        "stop")
            stop_services
            ;;
        "restart")
            stop_services
            sleep 2
            start_all_services
            show_status
            ;;
        "status")
            show_status
            ;;
        "build")
            BUILD_FIRST=true
            STARTUP_MODE="build-only"
            start_all_services
            ;;
        "--help"|"-h")
            echo "DALab Microservices Management Script"
            echo ""
            echo "Usage: $0 [COMMAND] [OPTIONS]"
            echo ""
            echo "Commands:"
            echo "  start     Start all microservices (default)"
            echo "  stop      Stop all microservices"
            echo "  restart   Restart all microservices"
            echo "  status    Show microservice status"
            echo "  build     Build all microservices without starting"
            echo ""
            echo "Environment Variables:"
            echo "  ENVIRONMENT           Environment name (dev/test/prod)"
            echo "  STARTUP_MODE          docker|jar|gradle (default: docker)"
            echo "  BUILD_FIRST           Build before starting (default: true)"
            echo "  WAIT_FOR_HEALTH       Wait for health checks (default: true)"
            echo "  PARALLEL_START        Start services in parallel (default: true)"
            echo "  SPRING_PROFILES_ACTIVE Spring profile (default: dev)"
            echo ""
            ;;
        *)
            error "Unknown command: $1"
            echo "Use '$0 --help' for usage information"
            exit 1
            ;;
    esac
}

# Execute main function
main "$@" 