# DALab Deployment Guide

This directory contains all deployment-related configurations, scripts, and documentation for the DALab microservices platform.

## 🚀 Quick Start - Master Scripts

**New Unified Approach**: Use the master scripts for all build and deployment operations across different environments.

### Linux/macOS
```bash
# Build all services for development
./deployment/scripts/dalab-master.sh build dev

# Start infrastructure and all services for development
./deployment/scripts/dalab-master.sh start dev

# Build and start everything in one go
./deployment/scripts/dalab-master.sh build dev && ./deployment/scripts/dalab-master.sh start dev
```

### Windows
```batch
REM Build all services for development
deployment\scripts\dalab-master.bat build dev

REM Start infrastructure and all services for development
deployment\scripts\dalab-master.bat start dev

REM Build and start everything in one go
deployment\scripts\dalab-master.bat build dev && deployment\scripts\dalab-master.bat start dev
```

## 📋 Master Script Commands

### Available Commands
- `build` - Build services for specified environment
- `start` - Start services for specified environment
- `restart` - Restart services for specified environment
- `stop` - Stop services for specified environment
- `status` - Show status of services
- `clean` - Clean build artifacts and containers
- `help` - Show detailed help

### Environments
- `dev` - Development environment (default)
- `test` - Test environment  
- `prod` - Production environment

### Build Options
- `--skip-tests` - Skip running tests during build
- `--skip-docker` - Skip Docker image building
- `--parallel` - Build services in parallel (default)
- `--sequential` - Build services sequentially
- `--services=LIST` - Build specific services only (comma-separated)
- `--frontend-only` - Build only frontend services
- `--backend-only` - Build only backend services

### Start Options
- `--infrastructure-only` - Start only infrastructure services
- `--services-only` - Start only microservices (requires infra running)
- `--detached` - Run in detached mode (default)
- `--logs` - Show logs after startup
- `--health-check` - Wait for health checks before proceeding

## 📝 Usage Examples

### Development Workflow
```bash
# Full development setup
./dalab-master.sh build dev --skip-docker
./dalab-master.sh start dev --health-check

# Start only infrastructure (for local service development)
./dalab-master.sh start dev --infrastructure-only

# Build specific services only
./dalab-master.sh build dev --services=da-catalog,da-discovery

# Frontend development
./dalab-master.sh build dev --frontend-only
./dalab-master.sh start dev --infrastructure-only
```

### Production Deployment
```bash
# Production build with all checks
./dalab-master.sh build prod

# Production start with health checks and logs
./dalab-master.sh start prod --health-check --logs
```

### Maintenance Operations
```bash
# Check service status
./dalab-master.sh status dev

# View logs
./dalab-master.sh logs dev

# Clean restart
./dalab-master.sh clean dev
./dalab-master.sh build dev
./dalab-master.sh start dev
```

## 🏗️ Architecture Overview

The DALab platform consists of:

### Infrastructure Services
- **PostgreSQL** - Primary database (port 5432)
- **Keycloak** - Authentication and authorization (port 8180)
- **Kafka** - Event streaming platform (port 9092)
- **Kafka UI** - Kafka management interface (port 8090)
- **Redis** - Caching and session storage (port 6379)
- **Zookeeper** - Kafka coordination (port 2181)

### Microservices
- **da-discovery** - Asset discovery service (port 8080)
- **da-catalog** - Data catalog and metadata management (port 8081)
- **da-policyengine** - Policy management and evaluation (port 8082)
- **da-reporting** - Reporting and notification service (port 8083)
- **da-autolabel** - Smart labeling with ML/AI (port 8084)
- **da-autoarchival** - Automated archival management (port 8085)
- **da-autodelete** - Secure deletion automation (port 8086)
- **da-autocompliance** - Compliance monitoring (port 8087)
- **da-admin-service** - Administration and system management (port 8088)

### Frontend
- **new-ui** - React-based user interface (port 3000)

## 📂 Directory Structure

```
deployment/
├── scripts/
│   ├── dalab-master.sh              # 🆕 Unified Linux/macOS script
│   ├── dalab-master.bat             # 🆕 Unified Windows script
│   ├── diagnose-startup-issues.bat  # Diagnostic utilities
│   └── (legacy scripts - deprecated)
├── environments/
│   ├── dev/                         # Development environment
│   ├── test/                        # Test environment
│   └── prod/                        # Production environment
├── docs/                            # Deployment documentation
├── logs/                            # Build and runtime logs
└── README.md                        # This file
```

## 🔧 Environment Configuration

Each environment directory contains:
- `docker-compose.yml` - Infrastructure services
- `docker-compose.microservices.yml` - Microservices
- `env.{environment}.example` - Environment variables template
- `.env.{environment}` - Actual environment variables (create from example)

### Setting Up Environment Variables

1. Copy the example file:
   ```bash
   cd deployment/environments/dev
   cp env.dev.example .env.dev
   ```

2. Edit `.env.dev` with your specific configurations:
   ```bash
   # Database configuration
   POSTGRES_PASSWORD=your_secure_password
   
   # Keycloak configuration
   KEYCLOAK_ADMIN_PASSWORD=your_admin_password
   
   # Social login (optional)
   GOOGLE_CLIENT_ID=your_google_client_id
   GOOGLE_CLIENT_SECRET=your_google_client_secret
   ```

## 🚨 Prerequisites

### Required Software
- **Docker** (v20.10+) and **Docker Compose** (v2.0+)
- **Java 21** (for backend services)
- **Node.js 18+** (for frontend)
- **Git** (for source code management)

### System Requirements
- **RAM**: Minimum 8GB, Recommended 16GB
- **Storage**: 10GB free space
- **CPU**: 4+ cores recommended
- **Network**: Internet access for downloading dependencies

### Platform-Specific Requirements

**Windows:**
- WSL2 enabled (recommended for better Docker performance)
- Windows Terminal or PowerShell 5.1+

**macOS:**
- Homebrew (for dependency management)
- Xcode Command Line Tools

**Linux:**
- Docker installed via package manager
- User added to docker group

## 📊 Service Health Monitoring

The master scripts include built-in health checks for all services:

### Infrastructure Health
- PostgreSQL: Database connectivity
- Kafka: Topic listing capability  
- Keycloak: Admin API responsiveness
- Redis: Connection testing

### Microservice Health
All microservices expose Spring Boot Actuator health endpoints at:
`http://localhost:{port}/actuator/health`

### Health Check Timeouts
- Infrastructure services: 30-60 seconds
- Microservices: 30 seconds per service
- Overall startup: ~5-10 minutes for full stack

## 🐛 Troubleshooting

### Common Issues

**Docker not running:**
```bash
# Check Docker status
docker info

# Start Docker (Linux)
sudo systemctl start docker

# Start Docker Desktop (Windows/macOS)
```

**Port conflicts:**
```bash
# Check what's using a port
netstat -tulpn | grep :8080  # Linux
netstat -an | findstr :8080  # Windows

# Kill process using port
sudo kill -9 $(lsof -t -i:8080)  # Linux/macOS
```

**Memory issues:**
- Increase Docker memory allocation to 8GB+
- Close other applications
- Use `--sequential` build option to reduce parallel load

**Build failures:**
```bash
# Clean everything and rebuild
./dalab-master.sh clean dev
./dalab-master.sh build dev --sequential
```

### Log Locations
- Build logs: `deployment/logs/build/`
- Docker logs: `deployment/logs/docker/`
- Runtime logs: Use `./dalab-master.sh logs dev`

### Diagnostic Tools
```bash
# Run comprehensive diagnostics
./deployment/scripts/diagnose-startup-issues.bat  # Windows
```

## 🔄 Migration from Legacy Scripts

### Deprecated Scripts (still available but not recommended)
- `build-all.sh` / `build-all.bat` → Use `dalab-master.sh build`
- `start-all-unified.bat` → Use `dalab-master.bat start`
- `build-docker-images.sh` → Use `dalab-master.sh build`
- `start-microservices.sh` → Use `dalab-master.sh start --services-only`

### Migration Steps
1. Replace old script calls with master script commands
2. Update CI/CD pipelines to use new scripts
3. Update documentation to reference master scripts
4. Test new scripts in development environment

## 📚 Additional Documentation

- [Startup Issues Resolution](docs/microservice-startup-fixes-summary.md)
- [Social Login Setup](docs/social-login-setup.md)
- [Environment Configuration](environments/dev/README.md)
- [Working Log](../docs/workinglog.md)

## 🤝 Support

For issues and questions:
1. Check the troubleshooting section above
2. Review logs in `deployment/logs/`
3. Run diagnostic scripts for detailed analysis
4. Consult the working log for recent changes

---

**Note**: The master scripts (`dalab-master.sh` and `dalab-master.bat`) are the recommended approach for all deployment operations. Legacy scripts are maintained for compatibility but should be migrated to the new unified approach. 