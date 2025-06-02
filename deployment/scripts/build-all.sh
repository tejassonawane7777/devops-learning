#!/bin/bash

# DALab Build All Services Script
# Builds all microservices and frontend in parallel for optimal performance

set -e  # Exit on any error

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Configuration
PROJECT_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
BUILD_LOG_DIR="${PROJECT_ROOT}/deployment/logs/build"
PARALLEL_JOBS=4
BUILD_TIMEOUT=600  # 10 minutes timeout per service

# Service definitions
SERVICES=(
    "da-protos"
    "da-discovery" 
    "da-catalog"
    "da-policyengine"
    "da-reporting"
    "da-autolabel"
    "da-autoarchival"
    "da-autodelete"
    "da-autocompliance"
    "da-admin-service"
)

FRONTEND_SERVICES=(
    "new-ui/frontend"
)

# Create log directory
mkdir -p "${BUILD_LOG_DIR}"

# Logging function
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

# Build function for individual service
build_service() {
    local service=$1
    local log_file="${BUILD_LOG_DIR}/${service}-build.log"
    local start_time=$(date +%s)
    
    log "Building ${service}..."
    
    cd "${PROJECT_ROOT}/${service}"
    
    # Clean and build with Gradle
    if timeout ${BUILD_TIMEOUT} ./gradlew clean build -x test > "${log_file}" 2>&1; then
        local end_time=$(date +%s)
        local duration=$((end_time - start_time))
        success "${service} built successfully in ${duration}s"
        return 0
    else
        local end_time=$(date +%s)
        local duration=$((end_time - start_time))
        error "${service} build failed after ${duration}s. Check ${log_file}"
        return 1
    fi
}

# Build function for frontend
build_frontend() {
    local service=$1
    local log_file="${BUILD_LOG_DIR}/${service//\//-}-build.log"
    local start_time=$(date +%s)
    
    log "Building ${service}..."
    
    cd "${PROJECT_ROOT}/${service}"
    
    # Install dependencies and build
    if npm install > "${log_file}" 2>&1 && npm run build >> "${log_file}" 2>&1; then
        local end_time=$(date +%s)
        local duration=$((end_time - start_time))
        success "${service} built successfully in ${duration}s"
        return 0
    else
        local end_time=$(date +%s)
        local duration=$((end_time - start_time))
        error "${service} build failed after ${duration}s. Check ${log_file}"
        return 1
    fi
}

# Test function for service
test_service() {
    local service=$1
    local log_file="${BUILD_LOG_DIR}/${service}-test.log"
    
    log "Testing ${service}..."
    
    cd "${PROJECT_ROOT}/${service}"
    
    if timeout ${BUILD_TIMEOUT} ./gradlew test > "${log_file}" 2>&1; then
        success "${service} tests passed"
        return 0
    else
        warning "${service} tests failed. Check ${log_file}"
        return 1
    fi
}

# Package function for service
package_service() {
    local service=$1
    local log_file="${BUILD_LOG_DIR}/${service}-package.log"
    
    log "Packaging ${service}..."
    
    cd "${PROJECT_ROOT}/${service}"
    
    if ./gradlew bootJar > "${log_file}" 2>&1; then
        success "${service} packaged successfully"
        return 0
    else
        error "${service} packaging failed. Check ${log_file}"
        return 1
    fi
}

# Docker build function
build_docker_images() {
    log "Building Docker images..."
    
    local failed_builds=()
    
    for service in "${SERVICES[@]}"; do
        if [ -f "${PROJECT_ROOT}/${service}/Dockerfile" ]; then
            log "Building Docker image for ${service}..."
            if docker build -t "dalab/${service}:latest" "${PROJECT_ROOT}/${service}" > "${BUILD_LOG_DIR}/${service}-docker.log" 2>&1; then
                success "Docker image for ${service} built successfully"
            else
                error "Docker image build failed for ${service}"
                failed_builds+=("${service}")
            fi
        fi
    done
    
    # Build frontend Docker image
    if [ -f "${PROJECT_ROOT}/new-ui/frontend/Dockerfile" ]; then
        log "Building Docker image for frontend..."
        if docker build -t "dalab/frontend:latest" "${PROJECT_ROOT}/new-ui/frontend" > "${BUILD_LOG_DIR}/frontend-docker.log" 2>&1; then
            success "Docker image for frontend built successfully"
        else
            error "Docker image build failed for frontend"
            failed_builds+=("frontend")
        fi
    fi
    
    if [ ${#failed_builds[@]} -eq 0 ]; then
        success "All Docker images built successfully"
    else
        error "Docker image builds failed for: ${failed_builds[*]}"
        return 1
    fi
}

# Main build process
main() {
    local start_time=$(date +%s)
    
    log "🚀 Starting DALab Build Process"
    log "Project Root: ${PROJECT_ROOT}"
    log "Build Logs: ${BUILD_LOG_DIR}"
    log "Services: ${#SERVICES[@]} microservices + ${#FRONTEND_SERVICES[@]} frontend"
    
    # Check prerequisites
    log "Checking prerequisites..."
    
    if ! command -v java &> /dev/null; then
        error "Java is not installed or not in PATH"
        exit 1
    fi
    
    if ! command -v node &> /dev/null; then
        error "Node.js is not installed or not in PATH"
        exit 1
    fi
    
    if ! command -v docker &> /dev/null; then
        error "Docker is not installed or not in PATH"
        exit 1
    fi
    
    # Build da-protos first (dependency for other services)
    log "📦 Building da-protos (common dependency)..."
    if ! build_service "da-protos"; then
        error "Failed to build da-protos. Cannot continue."
        exit 1
    fi
    
    # Build services in parallel (excluding da-protos)
    log "🏗️  Building microservices in parallel..."
    local build_pids=()
    local failed_builds=()
    
    for service in "${SERVICES[@]}"; do
        if [ "$service" != "da-protos" ]; then
            build_service "$service" &
            build_pids+=($!)
        fi
    done
    
    # Wait for all builds to complete
    for pid in "${build_pids[@]}"; do
        if ! wait $pid; then
            failed_builds+=("Service PID: $pid")
        fi
    done
    
    # Build frontend
    log "🎨 Building frontend..."
    for frontend in "${FRONTEND_SERVICES[@]}"; do
        if ! build_frontend "$frontend"; then
            failed_builds+=("$frontend")
        fi
    done
    
    # Run tests if builds succeeded
    if [ ${#failed_builds[@]} -eq 0 ]; then
        log "🧪 Running tests..."
        local test_failures=()
        
        for service in "${SERVICES[@]}"; do
            if ! test_service "$service"; then
                test_failures+=("$service")
            fi
        done
        
        if [ ${#test_failures[@]} -gt 0 ]; then
            warning "Tests failed for: ${test_failures[*]}"
        fi
        
        # Package services
        log "📦 Packaging services..."
        for service in "${SERVICES[@]}"; do
            package_service "$service"
        done
        
        # Build Docker images
        if [ "$1" = "--docker" ] || [ "$1" = "-d" ]; then
            build_docker_images
        fi
        
    else
        error "Build failed for: ${failed_builds[*]}"
        exit 1
    fi
    
    local end_time=$(date +%s)
    local total_duration=$((end_time - start_time))
    
    success "🎉 DALab build completed successfully in ${total_duration}s"
    log "📊 Build Summary:"
    log "   - Services: ${#SERVICES[@]} microservices"
    log "   - Frontend: ${#FRONTEND_SERVICES[@]} applications"
    log "   - Total Duration: ${total_duration}s"
    log "   - Build Logs: ${BUILD_LOG_DIR}"
    
    if [ ${#failed_builds[@]} -eq 0 ]; then
        log "✅ All builds successful!"
    else
        log "❌ Build failures: ${failed_builds[*]}"
        exit 1
    fi
}

# Script options
case "$1" in
    --help|-h)
        echo "DALab Build All Services Script"
        echo ""
        echo "Usage: $0 [OPTIONS]"
        echo ""
        echo "Options:"
        echo "  --docker, -d    Build Docker images after successful builds"
        echo "  --clean, -c     Clean all build artifacts before building"
        echo "  --test, -t      Run tests only (skip builds)"
        echo "  --help, -h      Show this help message"
        echo ""
        echo "Examples:"
        echo "  $0              # Build all services and frontend"
        echo "  $0 --docker     # Build all services and Docker images"
        echo "  $0 --clean      # Clean and build all services"
        ;;
    --clean|-c)
        log "🧹 Cleaning build artifacts..."
        for service in "${SERVICES[@]}"; do
            if [ -d "${PROJECT_ROOT}/${service}" ]; then
                cd "${PROJECT_ROOT}/${service}"
                ./gradlew clean > /dev/null 2>&1 || true
                success "Cleaned ${service}"
            fi
        done
        
        for frontend in "${FRONTEND_SERVICES[@]}"; do
            if [ -d "${PROJECT_ROOT}/${frontend}/node_modules" ]; then
                rm -rf "${PROJECT_ROOT}/${frontend}/node_modules"
                success "Cleaned ${frontend}"
            fi
        done
        
        main "$@"
        ;;
    --test|-t)
        log "🧪 Running tests only..."
        for service in "${SERVICES[@]}"; do
            test_service "$service"
        done
        ;;
    *)
        main "$@"
        ;;
esac 