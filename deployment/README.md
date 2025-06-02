# DALab Deployment Infrastructure

This deployment project centralizes all infrastructure, configuration, and deployment scripts for the DALab (Data Automation Lab) platform across development, test, and production environments.

## 📁 Project Structure

```
deployment/
├── environments/          # Environment-specific configurations
│   ├── dev/              # Development environment
│   ├── test/             # Testing environment
│   └── prod/             # Production environment
├── platform/             # Infrastructure components
│   ├── nginx/            # Load balancer and API gateway
│   ├── keycloak/         # Identity and access management
│   ├── database/         # Database configurations and init scripts
│   ├── monitoring/       # Prometheus and Grafana
│   └── kafka/            # Message broker configuration
├── scripts/              # Build and deployment scripts
│   ├── build-all.sh      # Linux/macOS build script
│   ├── build-all.bat     # Windows build script
│   ├── start-dev.sh      # Development environment startup
│   └── test-parallel-build.bat  # Build performance testing
├── gradle/               # Gradle wrapper for deployment scripts
│   └── wrapper/          # Gradle wrapper files (deployment copy)
└── docs/                 # Deployment documentation
    ├── docker-microservices.md     # Docker configuration for all microservices
    ├── infrastructure-setup.md     # Platform infrastructure deployment
    ├── deployment-structure.md     # Overall deployment architecture
    ├── port-configuration.md      # Service port mappings and networking
    └── port-fixes-summary.md      # Port configuration changes summary
```

### 📋 Directory Organization Notes

- **gradle/**: Deployment-specific copy of Gradle wrapper for deployment scripts
- **Root gradle/**: Main Gradle wrapper used by root build system (gradlew)
- **platform/**: All infrastructure components organized by service type
- **environments/**: Complete environment configurations for dev/test/prod
- **scripts/**: All build, deployment, and utility scripts centralized

## 🎯 Key Features

### Environment Management
- **Development**: Full stack with hot-reload, debug capabilities
- **Test**: Isolated testing environment with test data
- **Production**: High-availability, secure, optimized configuration

### Platform Components
- **Keycloak**: OAuth2/OIDC authentication with social login
- **PostgreSQL**: Multi-database setup for all 9 microservices
- **Kafka**: Event-driven messaging for Smart Agents
- **Redis**: Caching and session management
- **Monitoring**: Grafana dashboards and Prometheus metrics

### Microservices Support
- **9 Spring Boot Services**: da-discovery, da-catalog, da-policyengine, da-reporting, da-autolabel, da-autoarchival, da-autodelete, da-autocompliance, da-admin-service
- **Frontend**: React TypeScript UI with Keycloak integration
- **Common Libraries**: da-protos for shared entities and protobuf

## 🚀 Quick Start

### Development Environment
```bash
# 1. Start development infrastructure
cd deployment/environments/dev
./start-dev.sh

# 2. Access services
# - Frontend: http://localhost:3000
# - Keycloak: http://localhost:8180
# - Kafka UI: http://localhost:8090
# - Database: localhost:5432
```

### Production Environment
```bash
# 1. Configure environment variables
cp deployment/environments/prod/.env.example .env
# Edit .env with your configuration

# 2. Deploy production stack
cd deployment/environments/prod
docker-compose up -d

# 3. Access via HTTPS
# - Frontend: https://localhost
# - API Gateway: https://localhost/api/v1/*
# - Keycloak: https://localhost/auth
```

## 📋 Environment Configurations

### Development (`environments/dev/`)
- Docker Compose setup with hot-reload
- Debug ports exposed for all services
- Test data pre-loaded
- Social login with development OAuth apps

### Test (`environments/test/`)
- Clean slate testing environment
- Automated test data setup
- Performance monitoring enabled
- Integration test configuration

### Production (`environments/prod/`)
- High-availability setup
- SSL/TLS termination
- Resource optimization
- Backup and monitoring
- Security hardening

## 🔧 Platform Components

### Keycloak Authentication
- OAuth2/OIDC provider
- Social login (Google, Facebook)
- Role-based access control (9 roles)
- Multi-realm support

### Database Infrastructure
- PostgreSQL cluster setup
- 10 databases (9 services + common)
- Automated schema migration
- Backup and recovery

### Monitoring Stack
- Grafana dashboards for each service
- Prometheus metrics collection
- Log aggregation with ELK stack
- Health check endpoints

### Messaging Infrastructure
- Kafka cluster with 14 topics
- Event-driven architecture support
- Smart Agent coordination
- Real-time updates

## 📦 Build and Deployment

### Build Scripts
- **build-all.sh**: Build all services in parallel
- **build-service.sh**: Build individual service
- **test-all.sh**: Run all tests
- **package.sh**: Create deployment packages

### Deployment Scripts
- **deploy-dev.sh**: Deploy development environment
- **deploy-test.sh**: Deploy test environment
- **deploy-prod.sh**: Deploy production environment
- **rollback.sh**: Rollback to previous version

### Utility Scripts
- **health-check.sh**: Check all service health
- **logs.sh**: Aggregate logs from all services
- **backup.sh**: Backup databases and configurations
- **cleanup.sh**: Clean up old deployments

## 🔐 Security

### Authentication & Authorization
- Keycloak with OAuth2/OIDC
- JWT token validation
- Role-based access control
- Social login integration

### Network Security
- HTTPS/TLS encryption
- Internal service communication
- Firewall configuration
- API rate limiting

### Data Security
- Database encryption
- Secret management
- SSL certificate management
- Audit logging

## 📊 Monitoring & Observability

### Application Metrics
- Service health checks
- Performance metrics
- Business KPIs
- Error tracking

### Infrastructure Metrics
- Resource utilization
- Database performance
- Network latency
- Storage usage

### Dashboards
- Executive dashboard (governance, cost savings)
- Operations dashboard (service health)
- Development dashboard (build metrics)
- Business dashboard (usage analytics)

## 🔄 CI/CD Integration

### GitHub Actions
- Automated testing on pull requests
- Build and deployment pipelines
- Security scanning
- Performance regression detection

### Deployment Strategies
- Blue-green deployment
- Rolling updates
- Canary deployments
- Rollback capabilities

## 📚 Documentation

### Configuration Guides
- **[Docker Microservices](docs/docker-microservices.md)** - Standardized Docker configuration for all 10 microservices
- **[Infrastructure Setup Guide](docs/infrastructure-setup.md)** - Complete infrastructure deployment and configuration
- **[Port Configuration Guide](docs/port-configuration.md)** - Complete port allocation and networking setup
- **[Development Environment Setup](environments/dev/README.md)** - Comprehensive development guide
- **[Production Deployment Guide](environments/prod/README.md)** - High-availability production setup
- **[Social Login Configuration](../docs/social-login-setup.md)** - Google/Facebook OAuth2 setup

### Architecture Documentation
- **[Platform Architecture](platform/README.md)** - Infrastructure components overview
- **[Security Architecture](../docs/security-architecture.md)** - Authentication and authorization
- **[Monitoring Setup](platform/monitoring/README.md)** - Prometheus and Grafana
- **[Database Schema](platform/database/README.md)** - Database design and initialization

### Deployment Guides
- **[Deployment Structure](docs/deployment-structure.md)** - Complete deployment organization
- **[Port Fixes Summary](docs/port-fixes-summary.md)** - Port configuration resolution
- **[Aggregation Workflow Architecture](docs/aggregation-workflow-architecture.md)** - Cross-service integration patterns

## 🔗 Related Projects

- **Microservices**: Individual service repositories
- **UI**: React frontend application
- **Documentation**: Technical design documents
- **Scripts**: Legacy deployment scripts (to be migrated)

## 📝 License

This deployment infrastructure is part of the DALab project and follows the same licensing terms.

---

**Version**: 1.0.0  
**Last Updated**: 2025-01-03  
**Maintainer**: DALab Development Team 