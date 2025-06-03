#!/bin/bash

# DALab Legacy Dockerfile Cleanup Script
# This script removes duplicate root-level Dockerfiles to ensure only the standardized ones are used

set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "${SCRIPT_DIR}/../.." && pwd)"

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

# Microservices with potential duplicate Dockerfiles
SERVICES=(
    "da-discovery"
    "da-catalog"
    "da-policyengine"
    "da-reporting"
    "da-autolabel"
    "da-autoarchival"
    "da-autodelete"
    "da-autocompliance"
    "da-admin-service"
    "new-ui"
)

echo -e "${BLUE}🧹 DALab Legacy Dockerfile Cleanup${NC}"
echo -e "${BLUE}This script will remove root-level Dockerfiles to ensure standardization${NC}"
echo ""

# Function to backup file if needed
backup_file() {
    local file_path="$1"
    local backup_dir="${PROJECT_ROOT}/deployment/backup/legacy-dockerfiles"
    
    mkdir -p "$backup_dir"
    cp "$file_path" "$backup_dir/$(basename $(dirname $file_path))-Dockerfile.backup"
    echo -e "${YELLOW}  Backed up to: $backup_dir/$(basename $(dirname $file_path))-Dockerfile.backup${NC}"
}

# Check each microservice
for service in "${SERVICES[@]}"; do
    service_path="${PROJECT_ROOT}/${service}"
    root_dockerfile="${service_path}/Dockerfile"
    standard_dockerfile="${service_path}/src/main/docker/Dockerfile"
    
    echo -e "${BLUE}Checking ${service}...${NC}"
    
    # Check if both Dockerfiles exist
    if [[ -f "$root_dockerfile" && -f "$standard_dockerfile" ]]; then
        echo -e "${YELLOW}  Found both root and standardized Dockerfiles${NC}"
        
        # Compare content to see if they're different
        if ! cmp -s "$root_dockerfile" "$standard_dockerfile"; then
            echo -e "${YELLOW}  Dockerfiles are different, backing up root-level version${NC}"
            backup_file "$root_dockerfile"
        else
            echo -e "${GREEN}  Dockerfiles are identical${NC}"
        fi
        
        echo -e "${BLUE}  Removing root-level Dockerfile${NC}"
        rm "$root_dockerfile"
        echo -e "${GREEN}  ✅ Removed: $root_dockerfile${NC}"
        
    elif [[ -f "$root_dockerfile" && ! -f "$standard_dockerfile" ]]; then
        echo -e "${YELLOW}  Only root-level Dockerfile exists, moving to standard location${NC}"
        
        # Create the standard directory if it doesn't exist
        mkdir -p "$(dirname $standard_dockerfile)"
        
        # Move the Dockerfile to the standard location
        mv "$root_dockerfile" "$standard_dockerfile"
        echo -e "${GREEN}  ✅ Moved to: $standard_dockerfile${NC}"
        
    elif [[ ! -f "$root_dockerfile" && -f "$standard_dockerfile" ]]; then
        echo -e "${GREEN}  ✅ Already using standardized location${NC}"
        
    else
        echo -e "${RED}  ❌ No Dockerfile found for ${service}${NC}"
    fi
    
    echo ""
done

# Update .dockerignore files if they exist
echo -e "${BLUE}Updating .dockerignore files...${NC}"
for service in "${SERVICES[@]}"; do
    service_path="${PROJECT_ROOT}/${service}"
    dockerignore_file="${service_path}/.dockerignore"
    
    if [[ -f "$dockerignore_file" ]]; then
        echo -e "${BLUE}Updating .dockerignore for ${service}${NC}"
        
        # Add common ignore patterns for Java projects
        cat >> "$dockerignore_file" << 'EOF'

# Build artifacts (keep this as we copy from build/libs in Dockerfile)
# build/
.gradle/
gradle/
gradlew
gradlew.bat

# IDE files
.idea/
.vscode/
*.iml
*.ipr
*.iws

# OS files
.DS_Store
Thumbs.db

# Logs
*.log
logs/

# Temporary files
*.tmp
*.temp
EOF
        echo -e "${GREEN}  ✅ Updated .dockerignore${NC}"
    fi
done

# Create a summary report
echo -e "${BLUE}📋 Cleanup Summary${NC}"
echo ""
echo -e "${GREEN}✅ Standardization Complete!${NC}"
echo -e "${BLUE}All microservices now use the standardized Docker structure:${NC}"
echo -e "${BLUE}  - Dockerfiles located at: src/main/docker/Dockerfile${NC}"
echo -e "${BLUE}  - Consistent build context and structure${NC}"
echo -e "${BLUE}  - Legacy root-level Dockerfiles removed/moved${NC}"
echo ""

if [[ -d "${PROJECT_ROOT}/deployment/backup/legacy-dockerfiles" ]]; then
    echo -e "${YELLOW}📁 Backup files available at:${NC}"
    echo -e "${YELLOW}   ${PROJECT_ROOT}/deployment/backup/legacy-dockerfiles/${NC}"
    echo ""
fi

echo -e "${BLUE}Next steps:${NC}"
echo -e "${BLUE}1. Test Docker builds using: deployment/scripts/build-docker-images.sh${NC}"
echo -e "${BLUE}2. Update CI/CD pipelines to use the new paths${NC}"
echo -e "${BLUE}3. Remove backup files once testing is complete${NC}" 