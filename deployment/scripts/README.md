# DALab Deployment Scripts

This directory contains the consolidated DALab deployment and management scripts.

## Available Scripts

### Primary Scripts
- **`dalab-master.bat`** - Windows master script for all DALab operations
- **`dalab-master.sh`** - Linux/Unix master script for all DALab operations  
- **`diagnose-startup-issues.bat`** - Windows diagnostic script for troubleshooting

### Documentation
- **`MIGRATION_GUIDE.md`** - Guide for migrating from old scripts to master scripts
- **`README.md`** - This file

## Quick Start

### Windows
```cmd
# Show help
dalab-master.bat help

# Build all services for development
dalab-master.bat build dev

# Start infrastructure and services
dalab-master.bat start dev

# Check service status
dalab-master.bat status dev

# Run diagnostics if needed
diagnose-startup-issues.bat
```

### Linux/Unix
```bash
# Show help
./dalab-master.sh help

# Build all services for development  
./dalab-master.sh build dev

# Start infrastructure and services
./dalab-master.sh start dev

# Check service status
./dalab-master.sh status dev
```

## Key Features

### Master Script Capabilities
- **Multi-environment support**: dev, test, prod
- **Flexible build options**: parallel/sequential, selective service building
- **Infrastructure management**: start/stop infrastructure services independently
- **Service management**: start/stop individual services or microservices groups
- **Container management**: graceful handling of existing containers with recreation options
- **Health monitoring**: built-in health checks and status reporting
- **Comprehensive logging**: detailed operation logs and diagnostics

### Build Options
- `--skip-tests` - Skip running tests
- `--skip-docker` - Skip Docker image building
- `--parallel` - Build services in parallel (default)
- `--sequential` - Build services sequentially
- `--services=LIST` - Build specific services only
- `--frontend-only` - Build only frontend
- `--backend-only` - Build only backend services

### Start Options  
- `--infrastructure-only` - Start only infrastructure services
- `--services-only` - Start only microservices
- `--service=NAME` - Start a specific service (e.g., keycloak, postgresql)
- `--detached` - Run in detached mode (default)
- `--logs` - Show logs after startup
- `--health-check` - Wait for health checks before proceeding
- `--recreate` - **NEW**: Recreate containers even if they already exist

### Enhanced Container Management
The master scripts now include intelligent container management that:
- **Automatically detects existing containers** (running or stopped)
- **Starts stopped containers** without recreation (graceful restart)
- **Recreates containers** when using `--recreate` option
- **Handles corrupted containers** with automatic cleanup and recreation
- **Provides fallback mechanisms** for failed container operations

## Environments

- **dev** - Development environment (default)
  - Uses `deployment/environments/dev/docker-compose.yml`
  - Local PostgreSQL, Redis, Kafka, Keycloak
  - Debug logging enabled

- **test** - Test environment
  - Uses `deployment/environments/test/docker-compose.yml`
  - Test database configurations
  - Integration test settings

- **prod** - Production environment  
  - Uses `deployment/environments/prod/docker-compose.yml`
  - Production-optimized configurations
  - Security hardened settings

## Examples

### Development Workflow
```bash
# 1. Build everything for development (skip tests for speed)
dalab-master.bat build dev --skip-tests

# 2. Start infrastructure first
dalab-master.bat start dev --infrastructure-only

# 3. Wait for infrastructure, then start services
dalab-master.bat start dev --services-only

# 4. Check everything is running
dalab-master.bat status dev
```

### Container Management Examples
```bash
# Graceful start (automatically handles existing containers)
dalab-master.bat start dev

# Force recreate all containers
dalab-master.bat start dev --recreate

# Start specific service (handles existing containers gracefully)
dalab-master.bat start dev --service=postgresql

# Recreate specific service
dalab-master.bat start dev --service=keycloak --recreate

# Recreate only infrastructure services
dalab-master.bat start dev --infrastructure-only --recreate

# List all available services
dalab-master.bat services
```

### Individual Service Management
```bash
# Start PostgreSQL with health checks
dalab-master.bat start dev --service=postgresql --health-check

# Start Keycloak in test environment
dalab-master.bat start test --service=keycloak --logs

# Restart individual microservice with logs
dalab-master.bat restart dev --service=da-discovery --logs

# Start specific microservice
dalab-master.bat start dev --service=da-catalog --health-check
```

### Production Deployment
```bash
# 1. Build with full tests for production
dalab-master.bat build prod

# 2. Start everything with health checks
dalab-master.bat start prod --health-check --logs
```

### Selective Operations
```bash
# Build only specific services
dalab-master.bat build dev --services=da-catalog,da-discovery

# Start only infrastructure for testing
dalab-master.bat start dev --infrastructure-only

# View logs during startup
dalab-master.bat start dev --logs
```

## Troubleshooting

### Common Container Issues
If containers already exist and cause startup failures:

1. **Use graceful start** (default behavior):
   ```bash
   dalab-master.bat start dev
   ```
   This automatically detects and starts existing containers.

2. **Force recreation** if containers are corrupted:
   ```bash
   dalab-master.bat start dev --recreate
   ```

3. **Restart specific problematic service**:
   ```bash
   dalab-master.bat restart dev --service=postgresql --logs
   ```

### General Troubleshooting
If you encounter other issues:

1. **Check master script help**:
   ```bash
   dalab-master.bat help
   ```

2. **Run diagnostics**:
   ```bash
   diagnose-startup-issues.bat
   ```

3. **Check service status**:
   ```bash
   dalab-master.bat status dev
   ```

4. **Restart with logs**:
   ```bash
   dalab-master.bat restart dev --logs
   ```

5. **List available services**:
   ```bash
   dalab-master.bat services
   ```

## Available Services

### Infrastructure Services
- `postgresql` - PostgreSQL database
- `redis` - Redis cache (available in test/prod, disabled in dev to reduce resource usage)
- `kafka` - Apache Kafka message broker (KRaft mode - no Zookeeper needed)
- `kafka-ui` - Kafka UI interface (available in prod only, disabled in dev/test to reduce resource usage)
- `keycloak` - Authentication service

### Microservices
- `da-discovery` - Asset discovery service
- `da-catalog` - Data catalog service
- `da-policyengine` - Policy management service
- `da-reporting` - Reporting and analytics service
- `da-autolabel` - AI-powered labeling service
- `da-autoarchival` - Automated archival service
- `da-autodelete` - Automated deletion service
- `da-autocompliance` - Compliance monitoring service
- `da-admin-service` - Administration service

## Script Consolidation

This directory has been consolidated from multiple legacy scripts. See `MIGRATION_GUIDE.md` for details on how to migrate from old scripts.

### What Was Removed
- `build-all.bat/.sh` - Replaced by master script build command
- `start-all-unified.bat` - Replaced by master script start command  
- `build-docker-images.bat/.sh` - Integrated into master script
- `start-microservices.sh` - Replaced by master script with --services-only
- `start-dev.sh` - Replaced by master script start dev
- `fix-microservice-startup-issues.bat/.sh` - Legacy fixes no longer needed
- Various other utility and test scripts

### Benefits of Consolidation
- **Single interface** for all operations
- **Consistent behavior** across environments
- **Intelligent container management** with graceful handling
- **Better error handling** and diagnostics
- **Comprehensive options** and flexibility
- **Reduced maintenance** burden
- **Clear documentation** and help system

## Recent Enhancements

### Container Management Enhancement (January 27, 2025)
- **New `--recreate` option**: Forces recreation of containers even if they exist
- **Graceful container handling**: Automatically detects and manages existing containers
- **Enhanced error recovery**: Multiple fallback mechanisms for container startup failures
- **Intelligent state detection**: Distinguishes between running, stopped, and corrupted containers
- **Individual service control**: Start, stop, and restart specific services

## Support

For additional help:
- Review the master script help: `dalab-master.bat help`
- Check the migration guide: `MIGRATION_GUIDE.md`
- Review project documentation: `../../docs/`
- Check working log: `../../docs/workinglog.md` 