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
- **Service management**: start/stop microservices independently  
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
- `--detached` - Run in detached mode (default)
- `--logs` - Show logs after startup
- `--health-check` - Wait for health checks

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

If you encounter issues:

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
- **Better error handling** and diagnostics
- **Comprehensive options** and flexibility
- **Reduced maintenance** burden
- **Clear documentation** and help system

## Support

For additional help:
- Review the master script help: `dalab-master.bat help`
- Check the migration guide: `MIGRATION_GUIDE.md`
- Review project documentation: `../../docs/`
- Check working log: `../../docs/workinglog.md` 