-- DALab Database Initialization Script
-- Creates all required schemas and service users for the microservices

-- Enable required extensions
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS "pg_stat_statements";
CREATE EXTENSION IF NOT EXISTS "pgcrypto";
CREATE EXTENSION IF NOT EXISTS "pg_trgm";
CREATE EXTENSION IF NOT EXISTS "btree_gin";
CREATE EXTENSION IF NOT EXISTS "btree_gist";

-- Set timezone to UTC for consistency
SET timezone = 'UTC';

-- Create custom schemas for each microservice
CREATE SCHEMA IF NOT EXISTS dalab_common;
CREATE SCHEMA IF NOT EXISTS dalab_catalog;
CREATE SCHEMA IF NOT EXISTS dalab_discovery;
CREATE SCHEMA IF NOT EXISTS dalab_policyengine;
CREATE SCHEMA IF NOT EXISTS dalab_reporting;
CREATE SCHEMA IF NOT EXISTS dalab_autolabel;
CREATE SCHEMA IF NOT EXISTS dalab_autoarchival;
CREATE SCHEMA IF NOT EXISTS dalab_autodelete;
CREATE SCHEMA IF NOT EXISTS dalab_autocompliance;
CREATE SCHEMA IF NOT EXISTS dalab_admin;

-- Create service users for each microservice
-- Each service gets its own user with restricted permissions

-- Discovery Service User
CREATE USER da_discovery_user WITH PASSWORD 'discovery_secure_2024';
GRANT CONNECT ON DATABASE dalab_db TO da_discovery_user;
GRANT USAGE ON SCHEMA dalab_common, dalab_discovery TO da_discovery_user;
GRANT ALL PRIVILEGES ON SCHEMA dalab_discovery TO da_discovery_user;
GRANT SELECT, INSERT, UPDATE ON ALL TABLES IN SCHEMA dalab_common TO da_discovery_user;

-- Catalog Service User
CREATE USER da_catalog_user WITH PASSWORD 'catalog_secure_2024';
GRANT CONNECT ON DATABASE dalab_db TO da_catalog_user;
GRANT USAGE ON SCHEMA dalab_common, dalab_catalog TO da_catalog_user;
GRANT ALL PRIVILEGES ON SCHEMA dalab_catalog TO da_catalog_user;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA dalab_common TO da_catalog_user;

-- Policy Engine User
CREATE USER da_policyengine_user WITH PASSWORD 'policy_secure_2024';
GRANT CONNECT ON DATABASE dalab_db TO da_policyengine_user;
GRANT USAGE ON SCHEMA dalab_common, dalab_policyengine TO da_policyengine_user;
GRANT ALL PRIVILEGES ON SCHEMA dalab_policyengine TO da_policyengine_user;
GRANT SELECT, INSERT, UPDATE ON ALL TABLES IN SCHEMA dalab_common TO da_policyengine_user;
GRANT SELECT ON ALL TABLES IN SCHEMA dalab_catalog TO da_policyengine_user;

-- Reporting Service User
CREATE USER da_reporting_user WITH PASSWORD 'reporting_secure_2024';
GRANT CONNECT ON DATABASE dalab_db TO da_reporting_user;
GRANT USAGE ON SCHEMA dalab_common, dalab_reporting TO da_reporting_user;
GRANT ALL PRIVILEGES ON SCHEMA dalab_reporting TO da_reporting_user;
GRANT SELECT ON ALL TABLES IN SCHEMA dalab_catalog, dalab_policyengine, dalab_discovery TO da_reporting_user;
GRANT SELECT, INSERT, UPDATE ON ALL TABLES IN SCHEMA dalab_common TO da_reporting_user;

-- Auto-Label Service User
CREATE USER da_autolabel_user WITH PASSWORD 'autolabel_secure_2024';
GRANT CONNECT ON DATABASE dalab_db TO da_autolabel_user;
GRANT USAGE ON SCHEMA dalab_common, dalab_autolabel TO da_autolabel_user;
GRANT ALL PRIVILEGES ON SCHEMA dalab_autolabel TO da_autolabel_user;
GRANT SELECT, INSERT, UPDATE ON ALL TABLES IN SCHEMA dalab_common TO da_autolabel_user;
GRANT SELECT, UPDATE ON ALL TABLES IN SCHEMA dalab_catalog TO da_autolabel_user;

-- Auto-Archival Service User
CREATE USER da_autoarchival_user WITH PASSWORD 'autoarchival_secure_2024';
GRANT CONNECT ON DATABASE dalab_db TO da_autoarchival_user;
GRANT USAGE ON SCHEMA dalab_common, dalab_autoarchival TO da_autoarchival_user;
GRANT ALL PRIVILEGES ON SCHEMA dalab_autoarchival TO da_autoarchival_user;
GRANT SELECT, INSERT, UPDATE ON ALL TABLES IN SCHEMA dalab_common TO da_autoarchival_user;
GRANT SELECT, UPDATE ON ALL TABLES IN SCHEMA dalab_catalog TO da_autoarchival_user;

-- Auto-Delete Service User
CREATE USER da_autodelete_user WITH PASSWORD 'autodelete_secure_2024';
GRANT CONNECT ON DATABASE dalab_db TO da_autodelete_user;
GRANT USAGE ON SCHEMA dalab_common, dalab_autodelete TO da_autodelete_user;
GRANT ALL PRIVILEGES ON SCHEMA dalab_autodelete TO da_autodelete_user;
GRANT SELECT, INSERT, UPDATE ON ALL TABLES IN SCHEMA dalab_common TO da_autodelete_user;
GRANT SELECT, UPDATE ON ALL TABLES IN SCHEMA dalab_catalog TO da_autodelete_user;

-- Auto-Compliance Service User
CREATE USER da_autocompliance_user WITH PASSWORD 'compliance_secure_2024';
GRANT CONNECT ON DATABASE dalab_db TO da_autocompliance_user;
GRANT USAGE ON SCHEMA dalab_common, dalab_autocompliance TO da_autocompliance_user;
GRANT ALL PRIVILEGES ON SCHEMA dalab_autocompliance TO da_autocompliance_user;
GRANT SELECT ON ALL TABLES IN SCHEMA dalab_catalog, dalab_policyengine TO da_autocompliance_user;
GRANT SELECT, INSERT, UPDATE ON ALL TABLES IN SCHEMA dalab_common TO da_autocompliance_user;

-- Admin Service User (highest privileges)
CREATE USER da_admin_service_user WITH PASSWORD 'admin_secure_2024';
GRANT CONNECT ON DATABASE dalab_db TO da_admin_service_user;
GRANT USAGE ON ALL SCHEMAS IN DATABASE dalab_db TO da_admin_service_user;
GRANT ALL PRIVILEGES ON SCHEMA dalab_admin TO da_admin_service_user;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA dalab_common TO da_admin_service_user;
GRANT SELECT ON ALL TABLES IN SCHEMA dalab_catalog, dalab_discovery, dalab_policyengine, 
    dalab_reporting, dalab_autolabel, dalab_autoarchival, dalab_autodelete, dalab_autocompliance TO da_admin_service_user;

-- Create utility functions
CREATE OR REPLACE FUNCTION dalab_common.update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE 'plpgsql';

CREATE OR REPLACE FUNCTION dalab_common.generate_uuid()
RETURNS UUID AS $$
BEGIN
    RETURN uuid_generate_v4();
END;
$$ LANGUAGE 'plpgsql';

-- Set default privileges for future objects in each schema
ALTER DEFAULT PRIVILEGES IN SCHEMA dalab_common GRANT ALL ON TABLES TO da_admin_service_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA dalab_catalog GRANT ALL ON TABLES TO da_catalog_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA dalab_discovery GRANT ALL ON TABLES TO da_discovery_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA dalab_policyengine GRANT ALL ON TABLES TO da_policyengine_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA dalab_reporting GRANT ALL ON TABLES TO da_reporting_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA dalab_autolabel GRANT ALL ON TABLES TO da_autolabel_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA dalab_autoarchival GRANT ALL ON TABLES TO da_autoarchival_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA dalab_autodelete GRANT ALL ON TABLES TO da_autodelete_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA dalab_autocompliance GRANT ALL ON TABLES TO da_autocompliance_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA dalab_admin GRANT ALL ON TABLES TO da_admin_service_user;

-- Set default privileges for sequences
ALTER DEFAULT PRIVILEGES IN SCHEMA dalab_common GRANT ALL ON SEQUENCES TO da_admin_service_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA dalab_catalog GRANT ALL ON SEQUENCES TO da_catalog_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA dalab_discovery GRANT ALL ON SEQUENCES TO da_discovery_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA dalab_policyengine GRANT ALL ON SEQUENCES TO da_policyengine_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA dalab_reporting GRANT ALL ON SEQUENCES TO da_reporting_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA dalab_autolabel GRANT ALL ON SEQUENCES TO da_autolabel_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA dalab_autoarchival GRANT ALL ON SEQUENCES TO da_autoarchival_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA dalab_autodelete GRANT ALL ON SEQUENCES TO da_autodelete_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA dalab_autocompliance GRANT ALL ON SEQUENCES TO da_autocompliance_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA dalab_admin GRANT ALL ON SEQUENCES TO da_admin_service_user;

-- Comment for tracking
COMMENT ON DATABASE dalab_db IS 'DALab Microservices Database - Initialized with unified schema';

-- Log completion
DO $$
BEGIN
    RAISE NOTICE 'DALab database schemas and users created successfully at %', NOW();
END $$; 