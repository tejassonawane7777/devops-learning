-- DALab Test Data Insertion
-- This script inserts sample data for development and testing

-- Connect to the dalab_common database
\c dalab_common;

-- Set search path
SET search_path TO dalab_common, public;

-- Insert test users
INSERT INTO dalab_common.dalab_users (user_id, keycloak_user_id, username, email, first_name, last_name, roles, enabled, email_verified) VALUES
    ('550e8400-e29b-41d4-a716-446655440001', 'kc-admin-001', 'admin', 'admin@dalab.com', 'DALab', 'Administrator', ARRAY['ADMIN', 'USER'], true, true),
    ('550e8400-e29b-41d4-a716-446655440002', 'kc-analyst-001', 'data_analyst', 'analyst@dalab.com', 'Data', 'Analyst', ARRAY['DATA_ANALYST', 'USER'], true, true),
    ('550e8400-e29b-41d4-a716-446655440003', 'kc-engineer-001', 'data_engineer', 'engineer@dalab.com', 'Data', 'Engineer', ARRAY['DATA_ENGINEER', 'USER'], true, true),
    ('550e8400-e29b-41d4-a716-446655440004', 'kc-scientist-001', 'data_scientist', 'scientist@dalab.com', 'Data', 'Scientist', ARRAY['DATA_SCIENTIST', 'USER'], true, true),
    ('550e8400-e29b-41d4-a716-446655440005', 'kc-manager-001', 'policy_manager', 'manager@dalab.com', 'Policy', 'Manager', ARRAY['POLICY_MANAGER', 'USER'], true, true)
ON CONFLICT (keycloak_user_id) DO NOTHING;

-- Insert system-defined labels
INSERT INTO dalab_common.dalab_labels (label_id, label_name, display_name, description, label_type, category, color, is_system_defined, created_by_user_id) VALUES
    ('660e8400-e29b-41d4-a716-446655440001', 'PII', 'Personally Identifiable Information', 'Data that can identify a specific individual', 'COMPLIANCE', 'Data Privacy', '#FF6B6B', true, '550e8400-e29b-41d4-a716-446655440001'),
    ('660e8400-e29b-41d4-a716-446655440002', 'PHI', 'Protected Health Information', 'Health information protected under HIPAA', 'COMPLIANCE', 'Healthcare', '#4ECDC4', true, '550e8400-e29b-41d4-a716-446655440001'),
    ('660e8400-e29b-41d4-a716-446655440003', 'FINANCIAL', 'Financial Data', 'Financial records and payment information', 'COMPLIANCE', 'Finance', '#45B7D1', true, '550e8400-e29b-41d4-a716-446655440001'),
    ('660e8400-e29b-41d4-a716-446655440004', 'CONFIDENTIAL', 'Confidential', 'Confidential business information', 'CLASSIFICATION', 'Security', '#F39C12', true, '550e8400-e29b-41d4-a716-446655440001'),
    ('660e8400-e29b-41d4-a716-446655440005', 'PUBLIC', 'Public', 'Public information safe for general access', 'CLASSIFICATION', 'Security', '#27AE60', true, '550e8400-e29b-41d4-a716-446655440001'),
    ('660e8400-e29b-41d4-a716-446655440006', 'INTERNAL', 'Internal Use', 'For internal company use only', 'CLASSIFICATION', 'Security', '#8E44AD', true, '550e8400-e29b-41d4-a716-446655440001'),
    ('660e8400-e29b-41d4-a716-446655440007', 'CUSTOMER_DATA', 'Customer Data', 'Customer information and records', 'BUSINESS', 'Customer', '#E74C3C', true, '550e8400-e29b-41d4-a716-446655440001'),
    ('660e8400-e29b-41d4-a716-446655440008', 'ANALYTICS', 'Analytics Data', 'Data used for analytics and reporting', 'BUSINESS', 'Analytics', '#3498DB', true, '550e8400-e29b-41d4-a716-446655440001'),
    ('660e8400-e29b-41d4-a716-446655440009', 'ML_TRAINING', 'Machine Learning Training', 'Data used for ML model training', 'TECHNICAL', 'Machine Learning', '#9B59B6', true, '550e8400-e29b-41d4-a716-446655440001'),
    ('660e8400-e29b-41d4-a716-446655440010', 'ARCHIVED', 'Archived', 'Data that has been archived', 'LIFECYCLE', 'Data Management', '#95A5A6', true, '550e8400-e29b-41d4-a716-446655440001')
ON CONFLICT (label_name) DO NOTHING;

-- Insert custom labels
INSERT INTO dalab_common.dalab_labels (label_id, label_name, display_name, description, label_type, category, color, is_system_defined, created_by_user_id) VALUES
    ('660e8400-e29b-41d4-a716-446655440011', 'SALES_DATA', 'Sales Data', 'Sales transactions and related information', 'CUSTOM', 'Business', '#16A085', false, '550e8400-e29b-41d4-a716-446655440002'),
    ('660e8400-e29b-41d4-a716-446655440012', 'MARKETING_DATA', 'Marketing Data', 'Marketing campaigns and customer insights', 'CUSTOM', 'Business', '#F39C12', false, '550e8400-e29b-41d4-a716-446655440002'),
    ('660e8400-e29b-41d4-a716-446655440013', 'INVENTORY_DATA', 'Inventory Data', 'Product inventory and warehouse data', 'CUSTOM', 'Operations', '#8E44AD', false, '550e8400-e29b-41d4-a716-446655440003'),
    ('660e8400-e29b-41d4-a716-446655440014', 'LOG_DATA', 'Log Data', 'Application and system logs', 'CUSTOM', 'Technical', '#34495E', false, '550e8400-e29b-41d4-a716-446655440003')
ON CONFLICT (label_name) DO NOTHING;

-- Insert test assets
INSERT INTO dalab_common.dalab_assets (
    asset_id, asset_uri, cloud_provider, service_type, asset_type, native_asset_id, region, 
    cloud_connection_id, asset_name, description, 
    business_metadata, technical_metadata, details_json,
    created_by_user_id, dalab_discovered_ts, discovered_at, 
    dalab_last_scanned_ts, last_scanned_at, owner_info, status
) VALUES
    (
        '770e8400-e29b-41d4-a716-446655440001',
        'gs://dalab-demo-bucket/customer-data/',
        'GCP',
        'GCS_BUCKET',
        'BUCKET',
        'dalab-demo-bucket',
        'us-central1',
        '880e8400-e29b-41d4-a716-446655440001',
        'Customer Data Bucket',
        'Primary bucket containing customer information and transaction data',
        '{"department": "Sales", "owner_team": "Customer Analytics", "business_criticality": "HIGH", "data_classification": "CONFIDENTIAL"}',
        '{"size_gb": 156.7, "object_count": 12547, "storage_class": "STANDARD", "created_date": "2023-01-15", "encryption": "GOOGLE_MANAGED"}',
        '{"retention_policy": "7_YEARS", "backup_enabled": true, "versioning": true}',
        '550e8400-e29b-41d4-a716-446655440002',
        '2024-01-15 10:30:00+00',
        '2024-01-15 10:30:00+00',
        '2024-12-20 08:15:00+00',
        '2024-12-20 08:15:00+00',
        'team-customer-analytics@company.com',
        'ACTIVE'
    ),
    (
        '770e8400-e29b-41d4-a716-446655440002',
        's3://dalab-analytics-bucket/sales-reports/',
        'AWS',
        'S3_BUCKET',
        'BUCKET',
        'dalab-analytics-bucket',
        'us-east-1',
        '880e8400-e29b-41d4-a716-446655440002',
        'Sales Analytics Bucket',
        'Bucket containing monthly and quarterly sales reports and dashboards',
        '{"department": "Finance", "owner_team": "Business Intelligence", "business_criticality": "MEDIUM", "refresh_frequency": "DAILY"}',
        '{"size_gb": 45.2, "object_count": 3421, "storage_class": "STANDARD_IA", "created_date": "2023-03-10", "encryption": "AES256"}',
        '{"lifecycle_policy": "90_DAYS_IA", "public_access": false, "cross_region_replication": true}',
        '550e8400-e29b-41d4-a716-446655440003',
        '2024-02-01 14:20:00+00',
        '2024-02-01 14:20:00+00',
        '2024-12-20 09:45:00+00',
        '2024-12-20 09:45:00+00',
        'team-bi@company.com',
        'ACTIVE'
    ),
    (
        '770e8400-e29b-41d4-a716-446655440003',
        'projects/dalab-demo/datasets/customer_analytics/tables/customer_profiles',
        'GCP',
        'BIGQUERY_TABLE',
        'TABLE',
        'customer_profiles',
        'us-central1',
        '880e8400-e29b-41d4-a716-446655440001',
        'Customer Profiles Table',
        'BigQuery table containing detailed customer profiles and segmentation data',
        '{"department": "Marketing", "owner_team": "Customer Insights", "business_criticality": "HIGH", "update_frequency": "HOURLY"}',
        '{"row_count": 2547891, "size_gb": 12.3, "columns": 45, "partitioned": true, "clustered": true, "schema_version": "2.1"}',
        '{"partition_field": "created_date", "cluster_fields": ["customer_id", "region"], "table_type": "PARTITIONED"}',
        '550e8400-e29b-41d4-a716-446655440004',
        '2024-01-20 11:15:00+00',
        '2024-01-20 11:15:00+00',
        '2024-12-20 10:30:00+00',
        '2024-12-20 10:30:00+00',
        'team-customer-insights@company.com',
        'ACTIVE'
    ),
    (
        '770e8400-e29b-41d4-a716-446655440004',
        'https://dalabdemoaccount.blob.core.windows.net/ml-models/',
        'AZURE',
        'BLOB_CONTAINER',
        'CONTAINER',
        'ml-models',
        'eastus',
        '880e8400-e29b-41d4-a716-446655440003',
        'ML Models Container',
        'Azure Blob container storing trained machine learning models and artifacts',
        '{"department": "Data Science", "owner_team": "ML Engineering", "business_criticality": "MEDIUM", "model_type": "PRODUCTION"}',
        '{"size_gb": 23.8, "blob_count": 156, "access_tier": "Hot", "created_date": "2023-05-12", "redundancy": "LRS"}',
        '{"versioning_enabled": true, "soft_delete_days": 30, "immutable_storage": false}',
        '550e8400-e29b-41d4-a716-446655440004',
        '2024-03-10 16:45:00+00',
        '2024-03-10 16:45:00+00',
        '2024-12-20 07:20:00+00',
        '2024-12-20 07:20:00+00',
        'team-ml-engineering@company.com',
        'ACTIVE'
    ),
    (
        '770e8400-e29b-41d4-a716-446655440005',
        's3://dalab-archive-bucket/historical-data/',
        'AWS',
        'S3_BUCKET',
        'BUCKET',
        'dalab-archive-bucket',
        'us-west-2',
        '880e8400-e29b-41d4-a716-446655440002',
        'Historical Data Archive',
        'Long-term storage for historical data older than 2 years',
        '{"department": "IT", "owner_team": "Data Management", "business_criticality": "LOW", "retention_period": "10_YEARS"}',
        '{"size_gb": 2340.7, "object_count": 45231, "storage_class": "GLACIER", "created_date": "2022-01-05", "encryption": "KMS"}',
        '{"lifecycle_policy": "IMMEDIATE_GLACIER", "public_access": false, "mfa_delete": true}',
        '550e8400-e29b-41d4-a716-446655440001',
        '2024-01-05 09:00:00+00',
        '2024-01-05 09:00:00+00',
        '2024-12-19 12:00:00+00',
        '2024-12-19 12:00:00+00',
        'team-data-management@company.com',
        'ARCHIVED'
    )
ON CONFLICT (asset_uri) DO NOTHING;

-- Insert asset label assignments
INSERT INTO dalab_common.dalab_asset_label_assignments (asset_id, label_id, confidence_score, assigned_by_system, assigned_by_user_id, source, metadata) VALUES
    -- Customer Data Bucket labels
    ('770e8400-e29b-41d4-a716-446655440001', '660e8400-e29b-41d4-a716-446655440001', 0.95, true, null, 'AUTO_ML', '{"detection_method": "content_analysis", "confidence_threshold": 0.9}'),
    ('770e8400-e29b-41d4-a716-446655440001', '660e8400-e29b-41d4-a716-446655440007', 1.0, false, '550e8400-e29b-41d4-a716-446655440002', 'USER_MANUAL', '{"verified_by": "data_analyst", "verification_date": "2024-01-15"}'),
    ('770e8400-e29b-41d4-a716-446655440001', '660e8400-e29b-41d4-a716-446655440004', 1.0, false, '550e8400-e29b-41d4-a716-446655440002', 'USER_MANUAL', '{"classification_reason": "contains_sensitive_customer_data"}'),
    
    -- Sales Analytics Bucket labels
    ('770e8400-e29b-41d4-a716-446655440002', '660e8400-e29b-41d4-a716-446655440011', 1.0, false, '550e8400-e29b-41d4-a716-446655440003', 'USER_MANUAL', '{"primary_purpose": "sales_reporting"}'),
    ('770e8400-e29b-41d4-a716-446655440002', '660e8400-e29b-41d4-a716-446655440008', 0.88, true, null, 'AUTO_ML', '{"detection_method": "filename_analysis", "pattern_match": "sales_report_*"}'),
    ('770e8400-e29b-41d4-a716-446655440002', '660e8400-e29b-41d4-a716-446655440006', 1.0, false, '550e8400-e29b-41d4-a716-446655440003', 'USER_MANUAL', '{"access_level": "internal_only"}'),
    
    -- Customer Profiles Table labels
    ('770e8400-e29b-41d4-a716-446655440003', '660e8400-e29b-41d4-a716-446655440001', 0.92, true, null, 'AUTO_ML', '{"detection_method": "schema_analysis", "pii_fields": ["email", "phone", "address"]}'),
    ('770e8400-e29b-41d4-a716-446655440003', '660e8400-e29b-41d4-a716-446655440007', 1.0, false, '550e8400-e29b-41d4-a716-446655440004', 'USER_MANUAL', '{"table_purpose": "customer_segmentation"}'),
    ('770e8400-e29b-41d4-a716-446655440003', '660e8400-e29b-41d4-a716-446655440008', 1.0, false, '550e8400-e29b-41d4-a716-446655440004', 'USER_MANUAL', '{"used_for": "customer_analytics_dashboards"}'),
    
    -- ML Models Container labels
    ('770e8400-e29b-41d4-a716-446655440004', '660e8400-e29b-41d4-a716-446655440009', 1.0, false, '550e8400-e29b-41d4-a716-446655440004', 'USER_MANUAL', '{"model_types": ["recommendation", "classification", "clustering"]}'),
    ('770e8400-e29b-41d4-a716-446655440004', '660e8400-e29b-41d4-a716-446655440006', 1.0, false, '550e8400-e29b-41d4-a716-446655440004', 'USER_MANUAL', '{"contains_proprietary_algorithms": true}'),
    
    -- Historical Data Archive labels
    ('770e8400-e29b-41d4-a716-446655440005', '660e8400-e29b-41d4-a716-446655440010', 1.0, true, null, 'SYSTEM_POLICY', '{"archive_date": "2024-01-05", "retention_policy": "10_years"}'),
    ('770e8400-e29b-41d4-a716-446655440005', '660e8400-e29b-41d4-a716-446655440001', 0.75, true, null, 'AUTO_ML', '{"detection_method": "historical_classification", "confidence_reduced": "due_to_age"|}')
ON CONFLICT (asset_id, label_id) DO NOTHING;

-- Success message
DO $$
BEGIN
    RAISE NOTICE 'DALab test data inserted successfully';
    RAISE NOTICE 'Created % users', (SELECT COUNT(*) FROM dalab_common.dalab_users);
    RAISE NOTICE 'Created % labels', (SELECT COUNT(*) FROM dalab_common.dalab_labels);
    RAISE NOTICE 'Created % assets', (SELECT COUNT(*) FROM dalab_common.dalab_assets);
    RAISE NOTICE 'Created % label assignments', (SELECT COUNT(*) FROM dalab_common.dalab_asset_label_assignments);
END $$; 