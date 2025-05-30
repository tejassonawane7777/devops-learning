-- DALab Common Schema Creation
-- This script creates the common schema and tables for shared entities

-- Connect to the dalab_common database
\c dalab_common;

-- Create the dalab_common schema
CREATE SCHEMA IF NOT EXISTS dalab_common;

-- Set search path to include the new schema
SET search_path TO dalab_common, public;

-- Create Users table
CREATE TABLE IF NOT EXISTS dalab_common.dalab_users (
    user_id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    keycloak_user_id VARCHAR(255) UNIQUE NOT NULL,
    username VARCHAR(255) UNIQUE NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    first_name VARCHAR(255),
    last_name VARCHAR(255),
    roles TEXT[],
    enabled BOOLEAN DEFAULT true,
    email_verified BOOLEAN DEFAULT false,
    created_ts TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    last_modified_ts TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL
);

-- Create indexes for Users table
CREATE INDEX IF NOT EXISTS idx_users_keycloak_id ON dalab_common.dalab_users(keycloak_user_id);
CREATE INDEX IF NOT EXISTS idx_users_username ON dalab_common.dalab_users(username);
CREATE INDEX IF NOT EXISTS idx_users_email ON dalab_common.dalab_users(email);
CREATE INDEX IF NOT EXISTS idx_users_enabled ON dalab_common.dalab_users(enabled);

-- Create Labels table
CREATE TABLE IF NOT EXISTS dalab_common.dalab_labels (
    label_id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    label_name VARCHAR(255) UNIQUE NOT NULL,
    display_name VARCHAR(255),
    description TEXT,
    label_type VARCHAR(50) DEFAULT 'CUSTOM',
    category VARCHAR(100),
    color VARCHAR(20),
    is_system_defined BOOLEAN DEFAULT false,
    parent_label_id UUID REFERENCES dalab_common.dalab_labels(label_id),
    metadata JSONB,
    created_by_user_id UUID REFERENCES dalab_common.dalab_users(user_id),
    created_ts TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    last_modified_ts TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL
);

-- Create indexes for Labels table
CREATE UNIQUE INDEX IF NOT EXISTS idx_labels_name ON dalab_common.dalab_labels(label_name);
CREATE INDEX IF NOT EXISTS idx_labels_type ON dalab_common.dalab_labels(label_type);
CREATE INDEX IF NOT EXISTS idx_labels_category ON dalab_common.dalab_labels(category);
CREATE INDEX IF NOT EXISTS idx_labels_system_defined ON dalab_common.dalab_labels(is_system_defined);
CREATE INDEX IF NOT EXISTS idx_labels_parent ON dalab_common.dalab_labels(parent_label_id);
CREATE INDEX IF NOT EXISTS idx_labels_created_by ON dalab_common.dalab_labels(created_by_user_id);

-- Create Assets table
CREATE TABLE IF NOT EXISTS dalab_common.dalab_assets (
    asset_id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    asset_uri VARCHAR(2048) UNIQUE NOT NULL,
    cloud_provider VARCHAR(20) NOT NULL,
    service_type VARCHAR(50) NOT NULL,
    asset_type VARCHAR(50),
    native_asset_id VARCHAR(500),
    region VARCHAR(50),
    cloud_connection_id UUID,
    asset_name VARCHAR(255),
    description TEXT,
    business_metadata JSONB,
    technical_metadata JSONB,
    details_json JSONB,
    created_by_user_id UUID REFERENCES dalab_common.dalab_users(user_id),
    dalab_discovered_ts TIMESTAMP WITH TIME ZONE,
    discovered_at TIMESTAMP WITH TIME ZONE,
    dalab_last_scanned_ts TIMESTAMP WITH TIME ZONE,
    last_scanned_at TIMESTAMP WITH TIME ZONE,
    dalab_usage_metrics JSONB,
    dalab_policy_status JSONB,
    dalab_lineage_info JSONB,
    owner_info TEXT,
    status VARCHAR(20) DEFAULT 'ACTIVE',
    created_ts TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    last_modified_ts TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL
);

-- Create indexes for Assets table
CREATE UNIQUE INDEX IF NOT EXISTS idx_asset_uri ON dalab_common.dalab_assets(asset_uri);
CREATE INDEX IF NOT EXISTS idx_asset_cloud_provider ON dalab_common.dalab_assets(cloud_provider);
CREATE INDEX IF NOT EXISTS idx_asset_service_type ON dalab_common.dalab_assets(service_type);
CREATE INDEX IF NOT EXISTS idx_asset_status ON dalab_common.dalab_assets(status);
CREATE INDEX IF NOT EXISTS idx_asset_name ON dalab_common.dalab_assets(asset_name);
CREATE INDEX IF NOT EXISTS idx_asset_type ON dalab_common.dalab_assets(asset_type);
CREATE INDEX IF NOT EXISTS idx_asset_native_id ON dalab_common.dalab_assets(native_asset_id);
CREATE INDEX IF NOT EXISTS idx_asset_region ON dalab_common.dalab_assets(region);
CREATE INDEX IF NOT EXISTS idx_asset_cloud_connection ON dalab_common.dalab_assets(cloud_connection_id);
CREATE INDEX IF NOT EXISTS idx_asset_created_by ON dalab_common.dalab_assets(created_by_user_id);

-- Create JSONB indexes for better query performance
CREATE INDEX IF NOT EXISTS idx_asset_business_metadata_gin ON dalab_common.dalab_assets USING GIN (business_metadata);
CREATE INDEX IF NOT EXISTS idx_asset_technical_metadata_gin ON dalab_common.dalab_assets USING GIN (technical_metadata);
CREATE INDEX IF NOT EXISTS idx_asset_policy_status_gin ON dalab_common.dalab_assets USING GIN (dalab_policy_status);
CREATE INDEX IF NOT EXISTS idx_asset_lineage_info_gin ON dalab_common.dalab_assets USING GIN (dalab_lineage_info);

-- Create Asset Label Assignments table
CREATE TABLE IF NOT EXISTS dalab_common.dalab_asset_label_assignments (
    asset_id UUID NOT NULL REFERENCES dalab_common.dalab_assets(asset_id) ON DELETE CASCADE,
    label_id UUID NOT NULL REFERENCES dalab_common.dalab_labels(label_id) ON DELETE CASCADE,
    confidence_score DOUBLE PRECISION DEFAULT 1.0,
    assigned_by_system BOOLEAN DEFAULT false,
    assigned_by_user_id UUID REFERENCES dalab_common.dalab_users(user_id),
    source VARCHAR(50) DEFAULT 'USER_MANUAL',
    assigned_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    metadata JSONB,
    PRIMARY KEY (asset_id, label_id)
);

-- Create indexes for Asset Label Assignments table
CREATE INDEX IF NOT EXISTS idx_asset_label_asset_id ON dalab_common.dalab_asset_label_assignments(asset_id);
CREATE INDEX IF NOT EXISTS idx_asset_label_label_id ON dalab_common.dalab_asset_label_assignments(label_id);
CREATE INDEX IF NOT EXISTS idx_asset_label_confidence ON dalab_common.dalab_asset_label_assignments(confidence_score);
CREATE INDEX IF NOT EXISTS idx_asset_label_source ON dalab_common.dalab_asset_label_assignments(source);
CREATE INDEX IF NOT EXISTS idx_asset_label_assigned_by ON dalab_common.dalab_asset_label_assignments(assigned_by_user_id);
CREATE INDEX IF NOT EXISTS idx_asset_label_assigned_at ON dalab_common.dalab_asset_label_assignments(assigned_at);

-- Create triggers to automatically update last_modified_ts
CREATE OR REPLACE FUNCTION update_last_modified_ts()
RETURNS TRIGGER AS $$
BEGIN
    NEW.last_modified_ts = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Apply triggers to tables with last_modified_ts
CREATE TRIGGER trigger_users_update_last_modified
    BEFORE UPDATE ON dalab_common.dalab_users
    FOR EACH ROW EXECUTE FUNCTION update_last_modified_ts();

CREATE TRIGGER trigger_labels_update_last_modified
    BEFORE UPDATE ON dalab_common.dalab_labels
    FOR EACH ROW EXECUTE FUNCTION update_last_modified_ts();

CREATE TRIGGER trigger_assets_update_last_modified
    BEFORE UPDATE ON dalab_common.dalab_assets
    FOR EACH ROW EXECUTE FUNCTION update_last_modified_ts();

-- Grant permissions to the common user
GRANT ALL PRIVILEGES ON SCHEMA dalab_common TO dalab_common_user;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA dalab_common TO dalab_common_user;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA dalab_common TO dalab_common_user;
GRANT ALL PRIVILEGES ON ALL FUNCTIONS IN SCHEMA dalab_common TO dalab_common_user;

-- Grant read access to all service users for common entities
GRANT USAGE ON SCHEMA dalab_common TO da_catalog_user, da_policyengine_user, da_reporting_user, da_autolabel_user, da_autoarchival_user, da_autodelete_user, da_autocompliance_user, da_admin_user;
GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA dalab_common TO da_catalog_user, da_policyengine_user, da_reporting_user, da_autolabel_user, da_autoarchival_user, da_autodelete_user, da_autocompliance_user, da_admin_user;
GRANT USAGE ON ALL SEQUENCES IN SCHEMA dalab_common TO da_catalog_user, da_policyengine_user, da_reporting_user, da_autolabel_user, da_autoarchival_user, da_autodelete_user, da_autocompliance_user, da_admin_user;

-- Comments on tables
COMMENT ON TABLE dalab_common.dalab_users IS 'DALab users synchronized from Keycloak';
COMMENT ON TABLE dalab_common.dalab_labels IS 'Asset classification labels and taxonomy';
COMMENT ON TABLE dalab_common.dalab_assets IS 'Discovered data assets from various cloud providers';
COMMENT ON TABLE dalab_common.dalab_asset_label_assignments IS 'Assignments of labels to assets with confidence scores';

-- Success message
DO $$
BEGIN
    RAISE NOTICE 'DALab common schema created successfully';
END $$; 