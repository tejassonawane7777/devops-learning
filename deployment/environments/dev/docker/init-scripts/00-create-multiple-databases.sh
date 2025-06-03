#!/bin/bash
# DALab Multiple Database Creation Script
# This script creates separate databases for each microservice

set -e
set -u

function create_user_and_database() {
    local database=$1
    local user=$2
    local password=$3
    echo "Creating user '$user' and database '$database'..."
    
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
}

if [ -n "$POSTGRES_MULTIPLE_DATABASES" ]; then
    echo "Multiple database creation requested: $POSTGRES_MULTIPLE_DATABASES"
    
    # Create individual databases for each service
    create_user_and_database "dalab_common" "dalab_common_user" "dalab_common_pass"
    create_user_and_database "da_discovery" "da_discovery_user" "da_discovery_pass"
    create_user_and_database "da_catalog" "da_catalog_user" "da_catalog_pass"
    create_user_and_database "da_policyengine" "da_policyengine_user" "da_policyengine_pass"
    create_user_and_database "da_reporting" "da_reporting_user" "da_reporting_pass"
    create_user_and_database "da_autolabel" "da_autolabel_user" "da_autolabel_pass"
    create_user_and_database "da_autoarchival" "da_autoarchival_user" "da_autoarchival_pass"
    create_user_and_database "da_autodelete" "da_autodelete_user" "da_autodelete_pass"
    create_user_and_database "da_autocompliance" "da_autocompliance_user" "da_autocompliance_pass"
    create_user_and_database "da_admin" "da_admin_user" "da_admin_pass"
    
    echo "Multiple databases created successfully"
fi 