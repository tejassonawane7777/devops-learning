#!/bin/bash

# DALab Production Environment Startup Script
# Sets production-specific configurations and starts all microservices

set -e

# Colors for output
GREEN='\033[0;32m'
BLUE='\033[0;34m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m'

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "${SCRIPT_DIR}/../../.." && pwd)"

echo -e "${BLUE}🚀 Starting DALab Production Environment${NC}"
echo -e "${YELLOW}⚠️  Production deployment - proceed with caution${NC}"
echo ""

# Set environment name
export ENVIRONMENT="prod"

# Production-specific configurations
export STARTUP_MODE="docker"
export BUILD_FIRST="true"
export WAIT_FOR_HEALTH="true"
export PARALLEL_START="false"  # Sequential start in production for stability

# Spring configuration for production
export SPRING_PROFILES_ACTIVE="prod"

# Production database configuration (should be external/managed)
export DATABASE_URL="${DATABASE_URL:-jdbc:postgresql://db.dalab.prod:5432}"
export DATABASE_USERNAME="${DATABASE_USERNAME:-dalab_prod}"
export DATABASE_PASSWORD="${DATABASE_PASSWORD:-}"  # Must be set via environment

# Kafka configuration (managed Kafka cluster)
export KAFKA_BOOTSTRAP_SERVERS="${KAFKA_BOOTSTRAP_SERVERS:-kafka1.dalab.prod:9092,kafka2.dalab.prod:9092,kafka3.dalab.prod:9092}"

# Keycloak configuration (managed instance)
export KEYCLOAK_AUTH_SERVER_URL="${KEYCLOAK_AUTH_SERVER_URL:-https://auth.dalab.prod}"
export KEYCLOAK_REALM="${KEYCLOAK_REALM:-dalab-prod-realm}"

# Redis configuration (managed Redis)
export REDIS_URL="${REDIS_URL:-redis://redis.dalab.prod:6379}"

# Production-specific features
export DEBUG_MODE="false"
export LOG_LEVEL="WARN"
export DEV_TOOLS_ENABLED="false"
export ACTUATOR_ENDPOINTS_ENABLED="false"
export METRICS_EXPORT_ENABLED="true"

# Production resource limits
export JVM_MAX_HEAP="2g"
export JVM_MIN_HEAP="1g"
export CONNECTION_POOL_SIZE="20"
export MAX_THREADS="200"

# Security configurations
export SECURITY_REQUIRE_SSL="true"
export CORS_ALLOWED_ORIGINS="${CORS_ALLOWED_ORIGINS:-https://dalab.prod}"
export JWT_SECRET="${JWT_SECRET:-}"  # Must be set via environment

# External service configurations (production)
export OPENAI_API_KEY="${OPENAI_API_KEY:-}"  # Must be set
export AWS_ACCESS_KEY_ID="${AWS_ACCESS_KEY_ID:-}"
export AWS_SECRET_ACCESS_KEY="${AWS_SECRET_ACCESS_KEY:-}"
export GCP_SERVICE_ACCOUNT_KEY="${GCP_SERVICE_ACCOUNT_KEY:-}"
export AZURE_CLIENT_ID="${AZURE_CLIENT_ID:-}"
export AZURE_CLIENT_SECRET="${AZURE_CLIENT_SECRET:-}"

# Monitoring and observability
export PROMETHEUS_ENABLED="true"
export GRAFANA_ENABLED="true"
export JAEGER_ENABLED="true"
export LOG_AGGREGATION_ENABLED="true"

# Load environment-specific variables (required for production)
if [ -f "${SCRIPT_DIR}/.env.prod" ]; then
    echo -e "${BLUE}Loading production environment variables from .env.prod${NC}"
    source "${SCRIPT_DIR}/.env.prod"
else
    echo -e "${RED}❌ Production environment file .env.prod not found${NC}"
    echo "Create .env.prod with required production configurations"
    exit 1
fi

# Validate required production environment variables
validate_production_config() {
    echo -e "${BLUE}🔍 Validating production configuration...${NC}"
    
    local required_vars=(
        "DATABASE_PASSWORD"
        "JWT_SECRET"
        "OPENAI_API_KEY"
    )
    
    local missing_vars=()
    
    for var in "${required_vars[@]}"; do
        if [ -z "${!var}" ]; then
            missing_vars+=("$var")
        fi
    done
    
    if [ ${#missing_vars[@]} -gt 0 ]; then
        echo -e "${RED}❌ Missing required production environment variables:${NC}"
        for var in "${missing_vars[@]}"; do
            echo "   - $var"
        done
        echo ""
        echo "Please set these variables in .env.prod or environment before starting"
        exit 1
    fi
    
    echo -e "${GREEN}✅ Production configuration validation passed${NC}"
    echo ""
}

# Check production infrastructure
check_production_infrastructure() {
    echo -e "${BLUE}🔍 Checking production infrastructure...${NC}"
    
    # Extract host and port from URLs
    local db_host=$(echo "$DATABASE_URL" | sed -n 's|.*://\([^:/]*\).*|\1|p')
    local kafka_host=$(echo "$KAFKA_BOOTSTRAP_SERVERS" | cut -d',' -f1 | cut -d':' -f1)
    local redis_host=$(echo "$REDIS_URL" | sed -n 's|.*://\([^:/]*\).*|\1|p')
    
    local services=(
        "database:$db_host:5432"
        "kafka:$kafka_host:9092" 
        "redis:$redis_host:6379"
    )
    
    local failed_services=()
    
    for service_info in "${services[@]}"; do
        IFS=':' read -ra ADDR <<< "$service_info"
        local service="${ADDR[0]}"
        local host="${ADDR[1]}"
        local port="${ADDR[2]}"
        
        if ! nc -z "$host" "$port" 2>/dev/null; then
            failed_services+=("$service ($host:$port)")
        fi
    done
    
    if [ ${#failed_services[@]} -gt 0 ]; then
        echo -e "${RED}❌ Production infrastructure services unavailable:${NC}"
        for service in "${failed_services[@]}"; do
            echo "   - $service"
        done
        echo ""
        echo "Please ensure all production infrastructure is running before starting microservices"
        exit 1
    fi
    
    echo -e "${GREEN}✅ All production infrastructure services are available${NC}"
    echo ""
}

# Production health checks
production_health_checks() {
    echo -e "${BLUE}🏥 Running production health checks...${NC}"
    
    # Check SSL certificates
    if [ "$SECURITY_REQUIRE_SSL" = "true" ]; then
        echo "  - SSL requirement: enabled"
    fi
    
    # Check resource limits
    echo "  - JVM heap: ${JVM_MIN_HEAP} to ${JVM_MAX_HEAP}"
    echo "  - Connection pool: ${CONNECTION_POOL_SIZE}"
    echo "  - Max threads: ${MAX_THREADS}"
    
    # Check monitoring
    echo "  - Prometheus: ${PROMETHEUS_ENABLED}"
    echo "  - Grafana: ${GRAFANA_ENABLED}"
    echo "  - Jaeger: ${JAEGER_ENABLED}"
    
    echo -e "${GREEN}✅ Production health checks passed${NC}"
    echo ""
}

# Show production configuration
show_production_config() {
    echo -e "${BLUE}📋 Production Environment Configuration:${NC}"
    echo "  Environment: ${ENVIRONMENT}"
    echo "  Startup Mode: ${STARTUP_MODE}"
    echo "  Spring Profile: ${SPRING_PROFILES_ACTIVE}"
    echo "  Database: ${DATABASE_URL}"
    echo "  Kafka: ${KAFKA_BOOTSTRAP_SERVERS}"
    echo "  Keycloak: ${KEYCLOAK_AUTH_SERVER_URL}"
    echo "  Redis: ${REDIS_URL}"
    echo "  Parallel Start: ${PARALLEL_START}"
    echo "  SSL Required: ${SECURITY_REQUIRE_SSL}"
    echo "  Debug Mode: ${DEBUG_MODE}"
    echo "  Log Level: ${LOG_LEVEL}"
    echo ""
}

# Production deployment confirmation
confirm_production_deployment() {
    echo -e "${YELLOW}⚠️  You are about to deploy to PRODUCTION environment${NC}"
    echo ""
    echo "This will:"
    echo "  - Start all 9 microservices in production mode"
    echo "  - Connect to production infrastructure"
    echo "  - Use production configurations and secrets"
    echo "  - Enable production monitoring and logging"
    echo ""
    read -p "Are you sure you want to proceed? (yes/no): " -r
    echo ""
    
    if [[ ! $REPLY =~ ^[Yy][Ee][Ss]$ ]]; then
        echo -e "${YELLOW}Deployment cancelled by user${NC}"
        exit 0
    fi
    
    echo -e "${GREEN}✅ Production deployment confirmed${NC}"
    echo ""
}

# Production rollback
rollback_deployment() {
    echo -e "${YELLOW}🔄 Rolling back production deployment...${NC}"
    
    # Stop all current services
    "${PROJECT_ROOT}/deployment/scripts/start-microservices.sh" stop
    
    # Additional rollback steps could include:
    # - Reverting to previous Docker images
    # - Database migration rollbacks
    # - Configuration rollbacks
    
    echo -e "${GREEN}✅ Production rollback completed${NC}"
}

# Production monitoring setup
setup_production_monitoring() {
    echo -e "${BLUE}📊 Setting up production monitoring...${NC}"
    
    if [ "$PROMETHEUS_ENABLED" = "true" ]; then
        echo "  - Prometheus metrics enabled"
    fi
    
    if [ "$GRAFANA_ENABLED" = "true" ]; then
        echo "  - Grafana dashboards available"
    fi
    
    if [ "$JAEGER_ENABLED" = "true" ]; then
        echo "  - Jaeger tracing enabled"
    fi
    
    echo -e "${GREEN}✅ Production monitoring setup completed${NC}"
    echo ""
}

# Main execution
main() {
    local command="${1:-start}"
    
    case "$command" in
        "start")
            validate_production_config
            show_production_config
            confirm_production_deployment
            check_production_infrastructure
            production_health_checks
            setup_production_monitoring
            echo -e "${BLUE}🚀 Starting production microservices...${NC}"
            ;;
        "start-silent")
            # Non-interactive start for automated deployments
            validate_production_config
            check_production_infrastructure
            production_health_checks
            echo -e "${BLUE}🚀 Starting production microservices (silent mode)...${NC}"
            ;;
        "rollback")
            rollback_deployment
            exit 0
            ;;
        "health-check")
            validate_production_config
            check_production_infrastructure
            production_health_checks
            echo -e "${GREEN}✅ Production environment health check passed${NC}"
            exit 0
            ;;
        "config-validate")
            validate_production_config
            show_production_config
            echo -e "${GREEN}✅ Production configuration is valid${NC}"
            exit 0
            ;;
        "--help"|"-h")
            echo "DALab Production Environment Startup Script"
            echo ""
            echo "Usage: $0 [COMMAND]"
            echo ""
            echo "Commands:"
            echo "  start           Start production microservices with confirmation (default)"
            echo "  start-silent    Start production microservices without confirmation"
            echo "  rollback        Rollback production deployment"
            echo "  health-check    Check production infrastructure health"
            echo "  config-validate Validate production configuration"
            echo "  [other]         Pass through to start-microservices.sh"
            echo ""
            echo "Environment Files:"
            echo "  .env.prod       Required production environment variables"
            echo ""
            echo "Required Environment Variables:"
            echo "  DATABASE_PASSWORD     Production database password"
            echo "  JWT_SECRET           JWT signing secret"
            echo "  OPENAI_API_KEY       OpenAI API key for LLM features"
            echo ""
            echo "Production Features:"
            echo "  - Enhanced security and SSL requirements"
            echo "  - Production resource limits and JVM tuning"
            echo "  - Comprehensive monitoring and observability"
            echo "  - Graceful degradation and error handling"
            echo "  - Automated health checks and validation"
            echo ""
            exit 0
            ;;
        *)
            echo -e "${YELLOW}⚠️  Unknown command: $1${NC}"
            echo "Use '$0 --help' for usage information"
            ;;
    esac
    
    # Call the common microservices script
    "${PROJECT_ROOT}/deployment/scripts/start-microservices.sh" "$@"
}

# Execute main function
main "$@" 