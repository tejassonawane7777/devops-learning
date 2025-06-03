-- DALab Common Schema Creation Script
-- Creates tables for entities shared across all microservices

-- Ensure we're using the dalab_common schema
SET search_path TO dalab_common;

-- Table: dalab_users
-- Stores DALab-specific user information linked to Keycloak users
CREATE TABLE IF NOT EXISTS dalab_users (
    user_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    keycloak_subject_id VARCHAR(255) UNIQUE NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    full_name VARCHAR(255),
    roles TEXT[] DEFAULT '{}',
    profile_photo_url VARCHAR(2048),
    job_title VARCHAR(255),
    department VARCHAR(255),
    phone_number VARCHAR(50),
    created_ts TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    last_modified_ts TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    
    -- Constraints
    CONSTRAINT ck_user_email_format CHECK (email ~* '^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$'),
    CONSTRAINT ck_user_roles_valid CHECK (roles <@ ARRAY['ADMIN', 'DATA_ENGINEER', 'DATA_ANALYST', 'POLICY_MANAGER', 'AUDITOR', 'CDO', 'VP', 'VIEWER'])
);

-- Indexes for dalab_users
CREATE INDEX IF NOT EXISTS idx_user_keycloak_subject_id ON dalab_users(keycloak_subject_id);
CREATE INDEX IF NOT EXISTS idx_user_email ON dalab_users(email);
CREATE INDEX IF NOT EXISTS idx_user_roles ON dalab_users USING GIN(roles);
CREATE INDEX IF NOT EXISTS idx_user_department ON dalab_users(department);
CREATE INDEX IF NOT EXISTS idx_user_job_title ON dalab_users(job_title);

-- Table: dalab_labels
-- Defines the taxonomy of labels that can be applied to assets
CREATE TABLE IF NOT EXISTS dalab_labels (
    label_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    label_name VARCHAR(255) UNIQUE NOT NULL,
    label_category VARCHAR(100),
    description TEXT,
    created_by_user_id UUID,
    created_ts TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    last_modified_ts TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    
    -- Foreign key to users table
    CONSTRAINT fk_label_created_by_user FOREIGN KEY (created_by_user_id) REFERENCES dalab_users(user_id) ON DELETE SET NULL,
    
    -- Constraints
    CONSTRAINT ck_label_category_valid CHECK (label_category IN ('Sensitivity', 'Compliance', 'Data Type', 'Business Domain', 'Governance', 'Classification'))
);

-- Indexes for dalab_labels
CREATE UNIQUE INDEX IF NOT EXISTS idx_label_name ON dalab_labels(label_name);
CREATE INDEX IF NOT EXISTS idx_label_category ON dalab_labels(label_category);
CREATE INDEX IF NOT EXISTS idx_label_created_by ON dalab_labels(created_by_user_id);

-- Table: dalab_assets
-- Central repository for metadata about discovered data assets
CREATE TABLE IF NOT EXISTS dalab_assets (
    asset_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    asset_uri VARCHAR(2048) UNIQUE NOT NULL,
    cloud_provider VARCHAR(20) NOT NULL,
    service_type VARCHAR(50) NOT NULL,
    asset_name VARCHAR(255),
    description TEXT,
    technical_metadata JSONB DEFAULT '{}',
    dalab_discovered_ts TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    dalab_last_scanned_ts TIMESTAMP WITH TIME ZONE,
    dalab_usage_metrics JSONB DEFAULT '{}',
    dalab_policy_status JSONB DEFAULT '{}',
    dalab_lineage_info JSONB DEFAULT '{}',
    owner_info TEXT,
    status VARCHAR(20) DEFAULT 'ACTIVE',
    created_ts TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    last_modified_ts TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    
    -- Constraints
    CONSTRAINT ck_asset_cloud_provider_valid CHECK (cloud_provider IN ('AWS', 'GCP', 'AZURE', 'OCI')),
    CONSTRAINT ck_asset_status_valid CHECK (status IN ('ACTIVE', 'ARCHIVED', 'PENDING_DELETION', 'DELETED')),
    CONSTRAINT ck_asset_service_type_valid CHECK (service_type IN (
        'S3_BUCKET', 'RDS_INSTANCE', 'REDSHIFT_CLUSTER', 'DYNAMODB_TABLE',
        'GCS_BUCKET', 'BIGQUERY_DATASET', 'BIGQUERY_TABLE', 'CLOUD_SQL_INSTANCE',
        'BLOB_STORAGE', 'SQL_DATABASE', 'COSMOS_DB', 'DATA_LAKE'
    ))
);

-- Indexes for dalab_assets
CREATE UNIQUE INDEX IF NOT EXISTS idx_asset_uri ON dalab_assets(asset_uri);
CREATE INDEX IF NOT EXISTS idx_asset_cloud_provider ON dalab_assets(cloud_provider);
CREATE INDEX IF NOT EXISTS idx_asset_service_type ON dalab_assets(service_type);
CREATE INDEX IF NOT EXISTS idx_asset_status ON dalab_assets(status);
CREATE INDEX IF NOT EXISTS idx_asset_name ON dalab_assets(asset_name);
CREATE INDEX IF NOT EXISTS idx_asset_discovered_ts ON dalab_assets(dalab_discovered_ts);
CREATE INDEX IF NOT EXISTS idx_asset_last_scanned_ts ON dalab_assets(dalab_last_scanned_ts);
CREATE INDEX IF NOT EXISTS idx_asset_owner_info ON dalab_assets USING GIN(to_tsvector('english', owner_info));

-- GIN indexes for JSONB fields
CREATE INDEX IF NOT EXISTS idx_asset_technical_metadata ON dalab_assets USING GIN(technical_metadata);
CREATE INDEX IF NOT EXISTS idx_asset_usage_metrics ON dalab_assets USING GIN(dalab_usage_metrics);
CREATE INDEX IF NOT EXISTS idx_asset_policy_status ON dalab_assets USING GIN(dalab_policy_status);
CREATE INDEX IF NOT EXISTS idx_asset_lineage_info ON dalab_assets USING GIN(dalab_lineage_info);

-- Table: dalab_asset_label_assignments
-- Join table for the many-to-many relationship between assets and labels
CREATE TABLE IF NOT EXISTS dalab_asset_label_assignments (
    asset_id UUID NOT NULL,
    label_id UUID NOT NULL,
    assigned_by_user_id UUID,
    assigned_ts TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    confidence_score DECIMAL(3,2) CHECK (confidence_score >= 0.0 AND confidence_score <= 1.0),
    source VARCHAR(50) DEFAULT 'SYSTEM',
    
    -- Primary key
    PRIMARY KEY (asset_id, label_id),
    
    -- Foreign keys
    CONSTRAINT fk_assignment_asset FOREIGN KEY (asset_id) REFERENCES dalab_assets(asset_id) ON DELETE CASCADE,
    CONSTRAINT fk_assignment_label FOREIGN KEY (label_id) REFERENCES dalab_labels(label_id) ON DELETE CASCADE,
    CONSTRAINT fk_assignment_user FOREIGN KEY (assigned_by_user_id) REFERENCES dalab_users(user_id) ON DELETE SET NULL,
    
    -- Constraints
    CONSTRAINT ck_assignment_source_valid CHECK (source IN ('USER', 'SYSTEM', 'SMART_LABEL_ML', 'SMART_LABEL_RULE', 'POLICY_ENGINE'))
);

-- Indexes for dalab_asset_label_assignments
CREATE INDEX IF NOT EXISTS idx_assignment_asset_id ON dalab_asset_label_assignments(asset_id);
CREATE INDEX IF NOT EXISTS idx_assignment_label_id ON dalab_asset_label_assignments(label_id);
CREATE INDEX IF NOT EXISTS idx_assignment_assigned_by ON dalab_asset_label_assignments(assigned_by_user_id);
CREATE INDEX IF NOT EXISTS idx_assignment_source ON dalab_asset_label_assignments(source);
CREATE INDEX IF NOT EXISTS idx_assignment_assigned_ts ON dalab_asset_label_assignments(assigned_ts);
CREATE INDEX IF NOT EXISTS idx_assignment_confidence_score ON dalab_asset_label_assignments(confidence_score);

-- Create triggers to automatically update last_modified_ts
CREATE OR REPLACE FUNCTION update_last_modified_ts()
RETURNS TRIGGER AS $$
BEGIN
    NEW.last_modified_ts = NOW();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Apply triggers to tables with last_modified_ts
CREATE TRIGGER tr_user_update_timestamp
    BEFORE UPDATE ON dalab_users
    FOR EACH ROW
    EXECUTE FUNCTION update_last_modified_ts();

CREATE TRIGGER tr_label_update_timestamp
    BEFORE UPDATE ON dalab_labels
    FOR EACH ROW
    EXECUTE FUNCTION update_last_modified_ts();

CREATE TRIGGER tr_asset_update_timestamp
    BEFORE UPDATE ON dalab_assets
    FOR EACH ROW
    EXECUTE FUNCTION update_last_modified_ts();

-- Insert some default system labels
INSERT INTO dalab_labels (label_name, label_category, description, created_by_user_id) VALUES
    ('PII', 'Sensitivity', 'Personally Identifiable Information', NULL),
    ('PHI', 'Sensitivity', 'Protected Health Information', NULL),
    ('Public', 'Sensitivity', 'Public information', NULL),
    ('Internal', 'Sensitivity', 'Internal use only', NULL),
    ('Confidential', 'Sensitivity', 'Confidential information', NULL),
    ('Restricted', 'Sensitivity', 'Restricted access information', NULL),
    
    ('GDPR', 'Compliance', 'General Data Protection Regulation', NULL),
    ('HIPAA', 'Compliance', 'Health Insurance Portability and Accountability Act', NULL),
    ('SOX', 'Compliance', 'Sarbanes-Oxley Act', NULL),
    ('PCI-DSS', 'Compliance', 'Payment Card Industry Data Security Standard', NULL),
    
    ('Customer Data', 'Data Type', 'Customer related data', NULL),
    ('Financial Data', 'Data Type', 'Financial information', NULL),
    ('Employee Data', 'Data Type', 'Employee information', NULL),
    ('Operational Data', 'Data Type', 'Operational metrics and logs', NULL),
    ('Analytics Data', 'Data Type', 'Data used for analytics and reporting', NULL),
    
    ('Sales', 'Business Domain', 'Sales department data', NULL),
    ('Marketing', 'Business Domain', 'Marketing department data', NULL),
    ('Finance', 'Business Domain', 'Finance department data', NULL),
    ('HR', 'Business Domain', 'Human Resources data', NULL),
    ('IT', 'Business Domain', 'Information Technology data', NULL)
ON CONFLICT (label_name) DO NOTHING;

-- Grant permissions to service users (these users should be created in the previous script)
GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA dalab_common TO dalab_catalog_user;
GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA dalab_common TO dalab_discovery_user;
GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA dalab_common TO dalab_policyengine_user;
GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA dalab_common TO dalab_reporting_user;
GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA dalab_common TO dalab_autolabel_user;
GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA dalab_common TO dalab_autoarchival_user;
GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA dalab_common TO dalab_autodelete_user;
GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA dalab_common TO dalab_autocompliance_user;
GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA dalab_common TO dalab_admin_user;

-- Grant sequence permissions
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA dalab_common TO dalab_catalog_user;
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA dalab_common TO dalab_discovery_user;
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA dalab_common TO dalab_policyengine_user;
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA dalab_common TO dalab_reporting_user;
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA dalab_common TO dalab_autolabel_user;
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA dalab_common TO dalab_autoarchival_user;
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA dalab_common TO dalab_autodelete_user;
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA dalab_common TO dalab_autocompliance_user;
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA dalab_common TO dalab_admin_user;

-- Comments for documentation
COMMENT ON TABLE dalab_users IS 'DALab users with Keycloak integration';
COMMENT ON TABLE dalab_labels IS 'Label taxonomy for asset classification';
COMMENT ON TABLE dalab_assets IS 'Central catalog of discovered data assets';
COMMENT ON TABLE dalab_asset_label_assignments IS 'Many-to-many relationship between assets and labels';

COMMENT ON COLUMN dalab_users.keycloak_subject_id IS 'Link to Keycloak user subject ID';
COMMENT ON COLUMN dalab_assets.asset_uri IS 'Unique identifier in source cloud system';
COMMENT ON COLUMN dalab_asset_label_assignments.confidence_score IS 'ML model confidence score (0.0-1.0)';
COMMENT ON COLUMN dalab_asset_label_assignments.source IS 'Source of the label assignment';

-- Reset search path
RESET search_path; 