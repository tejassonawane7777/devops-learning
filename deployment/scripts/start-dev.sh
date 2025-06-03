#!/bin/bash

# DALab Development Environment Startup Script (Main Entry Point)
# Delegates to environment-specific script for modular deployment

set -e

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "${SCRIPT_DIR}/../.." && pwd)"

echo -e "${BLUE}🚀 DALab Development Environment${NC}"
echo "Delegating to environment-specific script..."
echo ""

# Check if the environment-specific script exists
DEV_SCRIPT="${PROJECT_ROOT}/deployment/environments/dev/start-dev.sh"

if [ ! -f "$DEV_SCRIPT" ]; then
    echo -e "${RED}❌ Environment-specific script not found: $DEV_SCRIPT${NC}"
    echo "Please ensure the deployment/environments/dev/start-dev.sh script exists"
        exit 1
    fi
    
# Make sure the script is executable
chmod +x "$DEV_SCRIPT"

# Delegate to the environment-specific script
echo -e "${GREEN}➡️  Executing: $DEV_SCRIPT $@${NC}"
    echo ""
    
exec "$DEV_SCRIPT" "$@" 