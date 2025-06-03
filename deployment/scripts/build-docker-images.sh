#!/bin/bash

# DALab Docker Image Build Script
# Builds Docker images for all microservices using their standardized Dockerfiles
# This script harmonizes the deployment module with individual microservice Docker configurations

set -e

# Configuration
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "${SCRIPT_DIR}/../.." && pwd)"
BUILD_LOG_DIR="${PROJECT_ROOT}/deployment/logs/docker-build"
VERSION="${VERSION:-latest}"
REGISTRY="${REGISTRY:-dalab}"

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

# Service definitions with their Docker configurations
declare -A SERVICES
SERVICES[da-discovery]="src/main/docker"
SERVICES[da-catalog]="src/main/docker"
SERVICES[da-policyengine]="src/main/docker"
SERVICES[da-reporting]="src/main/docker"
SERVICES[da-autolabel]="src/main/docker"
SERVICES[da-autoarchival]="src/main/docker"
SERVICES[da-autodelete]="src/main/docker"
SERVICES[da-autocompliance]="src/main/docker"
SERVICES[da-admin-service]="src/main/docker"
SERVICES[new-ui]="src/main/docker"

# Create log directory
mkdir -p "${BUILD_LOG_DIR}"

echo -e "${BLUE}🐳 Starting DALab Docker Image Build Process${NC}"
echo -e "${BLUE}Project Root: ${PROJECT_ROOT}${NC}"
echo -e "${BLUE}Registry: ${REGISTRY}${NC}"
echo -e "${BLUE}Version: ${VERSION}${NC}"
echo -e "${BLUE}Build Logs: ${BUILD_LOG_DIR}${NC}"
echo ""

# Function to build Docker image for a service
build_service_image() {
    local service_name="$1"
    local docker_dir="$2"
    local service_path="${PROJECT_ROOT}/${service_name}"
    local dockerfile_path="${service_path}/${docker_dir}/Dockerfile"
    local image_tag="${REGISTRY}/${service_name}:${VERSION}"
    
    echo -e "${BLUE}Building ${service_name}...${NC}"
    
    # Check if Dockerfile exists
    if [[ ! -f "${dockerfile_path}" ]]; then
        echo -e "${RED}❌ Dockerfile not found at ${dockerfile_path}${NC}"
        return 1
    fi
    
    # Check if JAR/build artifacts exist
    if [[ "${service_name}" != "new-ui" ]]; then
        local jar_path="${service_path}/build/libs/${service_name}.jar"
        if [[ ! -f "${jar_path}" ]]; then
            echo -e "${YELLOW}⚠️  JAR not found at ${jar_path}, building first...${NC}"
            cd "${service_path}"
            ./gradlew bootJar > "${BUILD_LOG_DIR}/${service_name}-jar-build.log" 2>&1
            if [[ $? -ne 0 ]]; then
                echo -e "${RED}❌ Failed to build JAR for ${service_name}${NC}"
                return 1
            fi
        fi
    fi
    
    # Build Docker image
    cd "${service_path}"
    docker build \
        --file "${docker_dir}/Dockerfile" \
        --tag "${image_tag}" \
        --tag "${REGISTRY}/${service_name}:latest" \
        . > "${BUILD_LOG_DIR}/${service_name}-docker-build.log" 2>&1
    
    if [[ $? -eq 0 ]]; then
        echo -e "${GREEN}✅ ${service_name} image built successfully${NC}"
        # Get image size
        local image_size=$(docker images "${image_tag}" --format "table {{.Size}}" | tail -n 1)
        echo -e "${BLUE}   📦 Image size: ${image_size}${NC}"
        return 0
    else
        echo -e "${RED}❌ Failed to build ${service_name} image${NC}"
        return 1
    fi
}

# Function to check prerequisites
check_prerequisites() {
    echo -e "${BLUE}Checking prerequisites...${NC}"
    
    # Check Docker
    if ! command -v docker &> /dev/null; then
        echo -e "${RED}❌ Docker is not installed or not in PATH${NC}"
        exit 1
    fi
    
    # Check if Docker daemon is running
    if ! docker info &> /dev/null; then
        echo -e "${RED}❌ Docker daemon is not running${NC}"
        exit 1
    fi
    
    echo -e "${GREEN}✅ Prerequisites check passed${NC}"
}

# Function to build all images
build_all_images() {
    local failed_builds=()
    local successful_builds=()
    
    echo -e "${BLUE}🏗️  Building Docker images for all services...${NC}"
    echo ""
    
    # Build images for each service
    for service in "${!SERVICES[@]}"; do
        if build_service_image "${service}" "${SERVICES[$service]}"; then
            successful_builds+=("$service")
        else
            failed_builds+=("$service")
        fi
        echo ""
    done
    
    # Report results
    echo -e "${BLUE}📊 Build Summary:${NC}"
    echo -e "${GREEN}✅ Successful builds (${#successful_builds[@]}):${NC}"
    for service in "${successful_builds[@]}"; do
        echo -e "   - ${service}"
    done
    
    if [[ ${#failed_builds[@]} -gt 0 ]]; then
        echo -e "${RED}❌ Failed builds (${#failed_builds[@]}):${NC}"
        for service in "${failed_builds[@]}"; do
            echo -e "   - ${service}"
        done
        echo ""
        echo -e "${RED}❌ Build process completed with errors${NC}"
        echo -e "${BLUE}Check logs in ${BUILD_LOG_DIR} for details${NC}"
        exit 1
    else
        echo ""
        echo -e "${GREEN}🎉 All Docker images built successfully!${NC}"
        
        # List all built images
        echo ""
        echo -e "${BLUE}📋 Built Images:${NC}"
        docker images --filter "reference=${REGISTRY}/*:${VERSION}" --format "table {{.Repository}}:{{.Tag}}\t{{.Size}}\t{{.CreatedAt}}"
    fi
}

# Function to push images to registry
push_images() {
    if [[ "$1" == "--push" ]]; then
        echo -e "${BLUE}🚀 Pushing images to registry...${NC}"
        
        for service in "${!SERVICES[@]}"; do
            local image_tag="${REGISTRY}/${service}:${VERSION}"
            echo -e "${BLUE}Pushing ${image_tag}...${NC}"
            
            docker push "${image_tag}" > "${BUILD_LOG_DIR}/${service}-push.log" 2>&1
            if [[ $? -eq 0 ]]; then
                echo -e "${GREEN}✅ ${service} pushed successfully${NC}"
            else
                echo -e "${RED}❌ Failed to push ${service}${NC}"
            fi
        done
    fi
}

# Function to clean up old images
cleanup_images() {
    if [[ "$1" == "--cleanup" ]]; then
        echo -e "${BLUE}🧹 Cleaning up old images...${NC}"
        docker image prune -f > "${BUILD_LOG_DIR}/cleanup.log" 2>&1
        echo -e "${GREEN}✅ Cleanup completed${NC}"
    fi
}

# Main execution
main() {
    check_prerequisites
    
    # Handle command line arguments
    case "$1" in
        --build-only)
            build_all_images
            ;;
        --push)
            build_all_images
            push_images --push
            ;;
        --cleanup)
            cleanup_images --cleanup
            ;;
        --help|-h)
            echo "Usage: $0 [OPTIONS]"
            echo ""
            echo "Options:"
            echo "  --build-only    Build images only (default)"
            echo "  --push          Build and push images to registry"
            echo "  --cleanup       Clean up old/unused images"
            echo "  --help, -h      Show this help message"
            echo ""
            echo "Environment Variables:"
            echo "  VERSION         Image version tag (default: latest)"
            echo "  REGISTRY        Docker registry prefix (default: dalab)"
            echo ""
            echo "Examples:"
            echo "  $0                           # Build all images"
            echo "  VERSION=v1.0.0 $0 --push    # Build and push with version tag"
            echo "  $0 --cleanup                 # Clean up old images"
            ;;
        *)
            build_all_images
            ;;
    esac
}

# Run main function with all arguments
main "$@" 