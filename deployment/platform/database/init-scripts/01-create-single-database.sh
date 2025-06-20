#!/bin/bash
# DALab Single Database Creation Script
# This script creates a database for a single microservice
# Usage: ./01-create-single-database.sh <service_name>

set -e
set -u

# Function to create user and database for a single service
create_single_user_and_database() {
    local service_name="$1"
    local database=""
    local user=""
    local password=""
    
    # Map service names to database configuration
    case "$service_name" in
        "da-discovery")
            database="da_discovery"
            user="da_discovery_user"
            password="da_discovery_pass"
            ;;
        "da-catalog")
            database="da_catalog"
            user="da_catalog_user"
            password="da_catalog_pass"
            ;;
        "da-policyengine")
            database="da_policyengine"
            user="da_policyengine_user"
            password="da_policyengine_pass"
            ;;
        "da-reporting")
            database="da_reporting"
            user="da_reporting_user"
            password="da_reporting_pass"
            ;;
        "da-autolabel")
            database="da_autolabel"
            user="da_autolabel_user"
            password="da_autolabel_pass"
            ;;
        "da-autoarchival")
            database="da_autoarchival"
            user="da_autoarchival_user"
            password="da_autoarchival_pass"
            ;;
        "da-autodelete")
            database="da_autodelete"
            user="da_autodelete_user"
            password="da_autodelete_pass"
            ;;
        "da-autocompliance")
            database="da_autocompliance"
            user="da_autocompliance_user"
            password="da_autocompliance_pass"
            ;;
        "da-admin-service")
            database="da_admin"
            user="da_admin_user"
            password="da_admin_pass"
            ;;
        *)
            echo "Error: Unknown service '$service_name'"
            echo "Supported services: da-discovery, da-catalog, da-policyengine, da-reporting, da-autolabel, da-autoarchival, da-autodelete, da-autocompliance, da-admin-service"
            exit 1
            ;;
    esac
    
    echo "Creating database '$database' and user '$user' for service '$service_name'..."
    
    # Check if database already exists
    if psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname "$POSTGRES_DB" -tAc "SELECT 1 FROM pg_database WHERE datname='$database';" | grep -q 1; then
        echo "Database '$database' already exists for service '$service_name'"
        return 0
    fi
    
    # Create user and database
    psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname "$POSTGRES_DB" <<-EOSQL
        CREATE USER $user WITH PASSWORD '$password';
        CREATE DATABASE $database;
        GRANT ALL PRIVILEGES ON DATABASE $database TO $user;
        
        -- Connect to the new database and grant schema permissions
        \c $database;
        
        -- Create schemas
        CREATE SCHEMA IF NOT EXISTS ${database}_schema;
        GRANT ALL ON SCHEMA ${database}_schema TO $user;
        GRANT ALL ON SCHEMA public TO $user;
        
        -- Grant permissions on future tables
        ALTER DEFAULT PRIVILEGES IN SCHEMA ${database}_schema GRANT ALL ON TABLES TO $user;
        ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON TABLES TO $user;
        ALTER DEFAULT PRIVILEGES IN SCHEMA ${database}_schema GRANT ALL ON SEQUENCES TO $user;
        ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON SEQUENCES TO $user;
EOSQL
    
    echo "Database '$database' and user '$user' created successfully for service '$service_name'"
}

# Main execution
if [ $# -eq 0 ]; then
    echo "Usage: $0 <service_name>"
    echo "Example: $0 da-autodelete"
    echo "Supported services: da-discovery, da-catalog, da-policyengine, da-reporting, da-autolabel, da-autoarchival, da-autodelete, da-autocompliance, da-admin-service"
    exit 1
fi

SERVICE_NAME="$1"
create_single_user_and_database "$SERVICE_NAME" 