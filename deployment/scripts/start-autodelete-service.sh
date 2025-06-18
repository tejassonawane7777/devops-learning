#!/bin/bash

# DALab AutoDelete Service Startup Script
# This script starts the PostgreSQL database and da-autodelete service

set -e

echo "🚀 Starting DALab AutoDelete Service..."

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Function to check if port is in use
check_port() {
    local port=$1
    if lsof -Pi :$port -sTCP:LISTEN -t >/dev/null ; then
        return 0
    else
        return 1
    fi
}

# Function to wait for database to be ready
wait_for_database() {
    echo -e "${YELLOW}⏳ Waiting for PostgreSQL database to be ready...${NC}"
    
    local max_attempts=30
    local attempt=1
    
    while [ $attempt -le $max_attempts ]; do
        if pg_isready -h localhost -p 5432 -U dalab >/dev/null 2>&1; then
            echo -e "${GREEN}✅ PostgreSQL database is ready!${NC}"
            return 0
        fi
        
        echo -e "${YELLOW}⏳ Attempt $attempt/$max_attempts - Database not ready yet...${NC}"
        sleep 2
        attempt=$((attempt + 1))
    done
    
    echo -e "${RED}❌ Database failed to start within expected time${NC}"
    return 1
}

# Check if PostgreSQL is running
if ! check_port 5432; then
    echo -e "${YELLOW}📦 Starting PostgreSQL database...${NC}"
    
    # Start PostgreSQL using Docker Compose
    cd "$(dirname "$0")/../environments/dev"
    
    if [ ! -f "docker-compose.yml" ]; then
        echo -e "${RED}❌ docker-compose.yml not found in environments/dev directory${NC}"
        exit 1
    fi
    
    # Start only PostgreSQL service
    docker-compose up -d postgresql
    
    # Wait for database to be ready
    wait_for_database
    
    if [ $? -ne 0 ]; then
        echo -e "${RED}❌ Failed to start PostgreSQL database${NC}"
        exit 1
    fi
else
    echo -e "${GREEN}✅ PostgreSQL is already running on port 5432${NC}"
fi

# Set environment variables for the service
export DB_HOST=localhost
export DB_PORT=5432
export DB_USER=da_autodelete_user
export DB_PASS=da_autodelete_pass
export DB_POOL_SIZE=10
export JPA_DDL_AUTO=update
export JPA_SHOW_SQL=false
export KAFKA_BOOTSTRAP_SERVERS=localhost:9092
export KEYCLOAK_AUTH_SERVER_URL=http://localhost:8180

echo -e "${YELLOW}🔧 Environment variables set:${NC}"
echo "  DB_HOST: $DB_HOST"
echo "  DB_PORT: $DB_PORT"
echo "  DB_USER: $DB_USER"
echo "  DB_PASS: $DB_PASS"
echo "  KAFKA_BOOTSTRAP_SERVERS: $KAFKA_BOOTSTRAP_SERVERS"

# Navigate to the da-autodelete directory
cd "$(dirname "$0")/../../da-autodelete"

echo -e "${YELLOW}🏗️  Building da-autodelete service...${NC}"

# Build the service
./gradlew build -x test

if [ $? -ne 0 ]; then
    echo -e "${RED}❌ Build failed${NC}"
    exit 1
fi

echo -e "${GREEN}✅ Build successful!${NC}"

# Start the service
echo -e "${YELLOW}🚀 Starting da-autodelete service...${NC}"
echo -e "${YELLOW}📝 Service will be available at: http://localhost:8080${NC}"
echo -e "${YELLOW}📝 Health check: http://localhost:8080/actuator/health${NC}"
echo -e "${YELLOW}📝 API docs: http://localhost:8080/swagger-ui.html${NC}"

# Run the service
./gradlew bootRun 