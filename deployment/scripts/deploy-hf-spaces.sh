#!/bin/bash

# DALab Hugging Face Spaces CI/CD Deployment Script
# This script helps deploy the CI/CD pipeline to Hugging Face Spaces

set -e

echo "🚀 DALab CI/CD Pipeline Deployment to Hugging Face Spaces"
echo "=========================================================="

# Configuration
HF_ORG="dalabsai"  # Replace with your Hugging Face organization/username
SPACES=("dalab-build-pipeline" "dalab-test-runner" "dalab-deployment-manager")

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Function to print colored output
print_status() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

print_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# Function to URL encode the organization name
url_encode() {
    echo "$1" | sed 's/@/%40/g'
}

# Check if HF_TOKEN is set
if [ -z "$HF_TOKEN" ]; then
    print_error "HF_TOKEN environment variable is not set!"
    echo "Please set your Hugging Face token:"
    echo "export HF_TOKEN=your-huggingface-token"
    echo ""
    echo "You can get your token from: https://huggingface.co/settings/tokens"
    exit 1
fi

# Check if HF_ORG is configured
if [ "$HF_ORG" = "your-org" ]; then
    print_warning "Please update HF_ORG variable in this script with your Hugging Face organization/username"
    echo "Current value: $HF_ORG"
    echo "Please edit this script and replace 'your-org' with your actual Hugging Face username or organization"
    exit 1
fi

# URL encode the organization name for API calls
HF_ORG_ENCODED=$(url_encode "$HF_ORG")

# Ensure LICENSE is synced to each Space directory
for space in "${SPACES[@]}"; do
    cp LICENSE "deployment/hf-spaces/$space/LICENSE"
done

print_status "Starting deployment of DALab CI/CD pipeline to Hugging Face Spaces..."
print_status "Organization: $HF_ORG (encoded: $HF_ORG_ENCODED)"
print_status "Spaces to create: ${SPACES[*]}"

# Create each Space
for space in "${SPACES[@]}"; do
    print_status "Creating Space: $space"
    
    # Create the Space using Hugging Face API with Docker SDK
    response=$(curl -s -X POST "https://huggingface.co/api/repos/create" \
        -H "Authorization: Bearer $HF_TOKEN" \
        -H "Content-Type: application/json" \
        -d "{\"type\":\"space\",\"name\":\"$space\",\"organization\":\"$HF_ORG\",\"private\":true,\"sdk\":\"docker\"}")
    
    if echo "$response" | grep -q "error"; then
        print_error "Failed to create Space $space"
        echo "Response: $response"
        continue
    else
        print_success "Space $space created successfully"
    fi
    
    sleep 5
    print_status "Uploading files to Space: $space"
    
    # Prepare files for upload (Dockerfile, README.md, LICENSE, app.py, requirements.txt)
    # Assume files are in deployment/hf-spaces/$space/
    for file in Dockerfile README.md LICENSE app.py requirements.txt; do
        if [ -f "deployment/hf-spaces/$space/$file" ]; then
            print_status "Uploading $file to Space: $space"
            upload_response=$(curl -s -w "%{http_code}" -X PUT "https://huggingface.co/api/spaces/$HF_ORG/$space/files/$file" \
                -H "Authorization: Bearer $HF_TOKEN" \
                -H "Content-Type: text/plain" \
                --data-binary @"deployment/hf-spaces/$space/$file")
            http_code="${upload_response: -3}"
            if [ "$http_code" != "200" ] && [ "$http_code" != "201" ]; then
                print_error "Failed to upload $file to Space $space (HTTP $http_code)"
                echo "Response: ${upload_response%???}"
                print_warning "You may need to manually upload $file through the Hugging Face web interface"
            else
                print_success "$file uploaded to Space $space"
            fi
        else
            print_warning "$file not found for $space, skipping upload."
        fi
    done
done

print_success "🎉 All Hugging Face Spaces created successfully!"
echo ""
echo "📋 Next Steps:"
echo "1. Update your GitHub repository secrets with the Space URLs:"
echo "   HF_SPACE_BUILD_URL=https://$HF_ORG-dalab-build-pipeline.hf.space"
echo "   HF_SPACE_TEST_URL=https://$HF_ORG-dalab-test-runner.hf.space"
echo "   HF_SPACE_DEPLOY_URL=https://$HF_ORG-dalab-deployment-manager.hf.space"
echo "   HF_TOKEN=$HF_TOKEN"
echo ""
echo "2. If file uploads failed, manually upload the files:"
echo "   - Go to each Space in Hugging Face"
echo "   - Click 'Files and versions' tab"
echo "   - Upload app.py and requirements.txt from deployment/hf-spaces/[space-name]/"
echo ""
echo "3. The GitHub Actions workflow (.github/workflows/dalab-ci-cd.yml) will automatically:"
echo "   - Build all 9 microservices in parallel"
echo "   - Run unit and integration tests"
echo "   - Deploy to dev/test environments"
echo "   - Send notifications to Hugging Face Spaces"
echo ""
echo "4. Access your Spaces at:"
for space in "${SPACES[@]}"; do
    echo "   - $space: https://huggingface.co/spaces/$HF_ORG/$space"
done
echo ""
print_success "🚀 Your CI/CD pipeline is ready for dev and test environments!" 