-- DALab PostgreSQL Extensions Initialization
-- This script sets up required extensions for all DALab databases

-- UUID extension for generating UUIDs
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- JSONB support (already included in PostgreSQL 15+)
-- CREATE EXTENSION IF NOT EXISTS "jsonb";

-- Full text search extensions
CREATE EXTENSION IF NOT EXISTS "pg_trgm";

-- Additional useful extensions for data processing
CREATE EXTENSION IF NOT EXISTS "btree_gin";
CREATE EXTENSION IF NOT EXISTS "btree_gist";

-- Statistics extension for query optimization
CREATE EXTENSION IF NOT EXISTS "pg_stat_statements";

-- Administrative functions
CREATE EXTENSION IF NOT EXISTS "adminpack";

-- Time series data support (if needed for metrics)
CREATE EXTENSION IF NOT EXISTS "timescaledb" CASCADE;

-- Comment extensions installed
COMMENT ON EXTENSION "uuid-ossp" IS 'DALab: UUID generation functions';
COMMENT ON EXTENSION "pg_trgm" IS 'DALab: Full text search trigram matching';
COMMENT ON EXTENSION "btree_gin" IS 'DALab: GIN index support for btree-equivalent operators';
COMMENT ON EXTENSION "btree_gist" IS 'DALab: GiST index support for btree-equivalent operators';
COMMENT ON EXTENSION "pg_stat_statements" IS 'DALab: Query statistics tracking';
COMMENT ON EXTENSION "adminpack" IS 'DALab: Administrative functions';

-- Grant usage permissions to all users
GRANT USAGE ON SCHEMA public TO PUBLIC; 