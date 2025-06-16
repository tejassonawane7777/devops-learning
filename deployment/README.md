# DALab Deployment Module

**Status**: Production Ready with Complete CI/CD Pipeline  
**Last Updated**: January 27, 2025

## 📋 **Table of Contents**

1. [🎯 Overview](#-overview)
2. [🏗️ Architecture](#️-architecture)
3. [📁 Directory Structure](#-directory-structure)
4. [🚀 Quick Start](#-quick-start)
5. [🔧 Environment Management](#-environment-management)
6. [📊 Monitoring & Observability](#-monitoring--observability)
7. [🔄 CI/CD Pipeline](#-cicd-pipeline)
8. [📚 Documentation](#-documentation)
9. [🔍 Troubleshooting](#-troubleshooting)

---

## 🎯 **Overview**

The DALab deployment module provides comprehensive infrastructure management for the complete microservices ecosystem. This includes:

- **Multi-Environment Support**: Development, testing, and production configurations
- **Complete Infrastructure**: PostgreSQL, Keycloak, Kafka, Redis, monitoring stack
- **CI/CD Pipeline**: Hugging Face Spaces-based zero-cost automation
- **Production Monitoring**: Prometheus, Grafana, Alertmanager with comprehensive dashboards
- **Security**: JWT + RBAC, social login, SSL/TLS configuration

## 🏗️ **Architecture**

```
┌─────────────────────────────────────────────────────────────┐
│                    DALab Deployment Module                  │
├─────────────────────────────────────────────────────────────┤
│  Environments  │  Platform  │  Scripts  │  CI/CD  │  Docs  │
│                │            │           │         │        │
│ • dev/         │ • nginx/   │ • build/  │ • hf-   │ • api/ │
│ • test/        │ • keycloak/│ • deploy/ │   spaces│ • user │
│ • prod/        │ • database/│ • monitor/│         │   guides│
│                │ • monitoring│           │         │        │
└─────────────────────────────────────────────────────────────┘
```

## 📁 **Directory Structure**

```
deployment/
├── environments/                    # Environment-specific configurations
│   ├── dev/                        # Development environment
│   │   ├── docker-compose.yml      # Development services
│   │   ├── docker-compose.microservices.yml  # Microservices
│   │   ├── .env.example            # Environment variables template
│   │   └── README.md               # Development setup guide
│   ├── test/                       # Testing environment
│   │   ├── docker-compose.yml      # Test services with isolation
│   │   ├── docker-compose.microservices.yml  # Test microservices
│   │   └── start-test.sh           # Test environment management
│   └── prod/                       # Production environment
│       ├── docker-compose.yml      # Production services with HA
│       ├── .env.example            # Production environment variables
│       └── start-prod.sh           # Production deployment
├── platform/                       # Infrastructure components
│   ├── nginx/                      # Load balancer and API gateway
│   │   ├── nginx.conf              # Production nginx configuration
│   │   └── ssl/                    # SSL certificates
│   ├── keycloak/                   # Identity and access management
│   │   ├── realm-config/           # Realm configurations
│   │   ├── keycloak-health-check.sh
│   │   └── env.social-login.example
│   ├── database/                   # Database configurations
│   │   ├── init-scripts/           # Database initialization
│   │   │   ├── 00-create-multiple-databases.sh
│   │   │   ├── 01-init-extensions.sql
│   │   │   ├── 01-create-schemas-and-users.sql
│   │   │   ├── 02-create-common-schema.sql
│   │   │   └── 03-insert-test-data.sql
│   │   └── docker-compose-database.yml
│   ├── prometheus/                 # Monitoring configuration
│   │   ├── prometheus.yml          # Main Prometheus config
│   │   ├── alerts.yml              # Alert rules
│   │   └── recording_rules.yml     # Performance optimization
│   ├── alertmanager/               # Alert management
│   │   └── alertmanager.yml        # Alert routing configuration
│   └── grafana/                    # Dashboard configuration
│       └── provisioning/
│           ├── dashboards/         # Dashboard definitions
│           │   ├── dalab-overview.json
│           │   └── dalab-business-metrics.json
│           └── datasources/        # Data source configuration
│               └── prometheus.yml
├── hf-spaces/                      # CI/CD Pipeline Infrastructure
│   ├── dalab-build-pipeline/       # Build management Space
│   │   ├── app.py                  # Streamlit build dashboard
│   │   └── requirements.txt        # Python dependencies
│   ├── dalab-test-runner/          # Test execution Space
│   │   ├── app.py                  # Streamlit test dashboard
│   │   └── requirements.txt        # Python dependencies
│   ├── dalab-deployment-manager/   # Deployment management Space
│   │   ├── app.py                  # Streamlit deployment dashboard
│   │   └── requirements.txt        # Python dependencies
│   └── README.md                   # CI/CD setup guide
├── scripts/                        # Build and deployment scripts
│   ├── dalab-master.sh             # Linux/macOS master script
│   ├── dalab-master.bat            # Windows master script
│   ├── build-all.sh                # Cross-platform build script
│   ├── build-all.bat               # Windows build script
│   └── README.md                   # Scripts documentation
├── docs/                           # Deployment documentation
│   ├── port-configuration.md       # Port allocation guide
│   ├── docker-microservices.md     # Microservices Docker guide
│   ├── infrastructure-setup.md     # Infrastructure setup guide
│   ├── monitoring-setup.md         # Monitoring configuration
│   ├── kafka-consolidation-summary.md  # Kafka optimization
│   ├── port-fixes-summary.md       # Port configuration fixes
│   └── deployment-structure.md     # This documentation
├── gradle/                         # Deployment-specific Gradle wrapper
│   └── wrapper/
└── README.md                       # This file
```

## 🚀 **Quick Start**

### **Development Environment**
```bash
# Navigate to deployment directory
cd deployment

# Start development environment
./scripts/dalab-master.sh start dev

# Or use environment-specific script
cd environments/dev
./start-dev.sh
```

### **Production Environment**
```bash
# Navigate to deployment directory
cd deployment

# Start production environment
./scripts/dalab-master.sh start prod

# Or use environment-specific script
cd environments/prod
./start-prod.sh
```

### **Build All Services**
```bash
# Build all microservices
./scripts/dalab-master.sh build

# Or use dedicated build script
./scripts/build-all.sh
```

## 🔧 **Environment Management**

### **Development Environment**
- **Purpose**: Local development with hot reload and debugging
- **Services**: All 9 microservices + infrastructure (PostgreSQL, Keycloak, Kafka)
- **Ports**: 8081-8089 for microservices, 8180 for Keycloak
- **Features**: Debug mode, development tools, parallel startup

### **Test Environment**
- **Purpose**: Automated testing and validation
- **Services**: Isolated test instances with separate ports
- **Ports**: 8181-8188 for microservices (offset by 100)
- **Features**: Test data, mock external services, automated testing

### **Production Environment**
- **Purpose**: High-availability production deployment
- **Services**: Full production stack with monitoring and security
- **Features**: SSL/TLS, load balancing, monitoring, alerting
- **Monitoring**: Prometheus, Grafana, Alertmanager, Node Exporter

## 📊 **Monitoring & Observability**

### **Monitoring Stack**
- **Prometheus**: Metrics collection and storage
- **Grafana**: Visualization and dashboards
- **Alertmanager**: Alert routing and notification
- **Node Exporter**: System-level metrics

### **Available Dashboards**
1. **DALab System Overview**: System health, resource usage, performance metrics
2. **DALab Business Metrics**: Governance score, compliance violations, cost analysis

### **Access Points**
- **Grafana**: http://localhost:3001 (admin/admin)
- **Prometheus**: http://localhost:9090
- **Alertmanager**: http://localhost:9093

## 🔄 **CI/CD Pipeline**

### **Hugging Face Spaces Architecture**
The DALab CI/CD pipeline uses Hugging Face Spaces for zero-cost automation:

1. **Build Pipeline Space** (`hf-spaces/dalab-build-pipeline/`)
   - Streamlit dashboard for build management
   - Real-time build status for all 9 microservices
   - GitHub integration with automatic build triggers

2. **Test Runner Space** (`hf-spaces/dalab-test-runner/`)
   - Comprehensive test execution dashboard
   - Test coverage analysis with visual charts
   - Integration with TestContainers for database/Kafka testing

3. **Deployment Manager Space** (`hf-spaces/dalab-deployment-manager/`)
   - Environment health status for dev/test environments
   - Deployment history with success rates and analytics
   - Health check automation and validation

### **Benefits**
- **Zero Infrastructure Cost**: Free CPU Basic tier (2 vCPU, 16GB RAM per Space)
- **No Maintenance**: Hugging Face handles all infrastructure
- **ML/AI Focus**: Perfect for AI-powered DALab services
- **Enterprise Features**: Real-time monitoring, analytics, automation

### **GitHub Actions Integration**
- Multi-stage CI/CD pipeline (build → test → deploy)
- Parallel microservice builds with matrix strategy
- Integration testing with TestContainers
- Environment-specific deployments (dev/test)

## 📚 **Documentation**

### **Core Documentation**
- **[Port Configuration Guide](docs/port-configuration.md)**: Detailed port allocation
- **[Docker Microservices Guide](docs/docker-microservices.md)**: Container configuration
- **[Infrastructure Setup Guide](docs/infrastructure-setup.md)**: Complete setup instructions
- **[Monitoring Setup Guide](docs/monitoring-setup.md)**: Monitoring configuration

### **Environment-Specific Guides**
- **[Development Environment](environments/dev/README.md)**: Development setup
- **[Production Environment](environments/prod/README.md)**: Production deployment

### **CI/CD Documentation**
- **[Hugging Face Spaces Setup](hf-spaces/README.md)**: CI/CD pipeline configuration

## 🔍 **Troubleshooting**

### **Common Issues**

1. **Port Conflicts**
   ```bash
   # Check for running services
   docker ps
   
   # Stop conflicting services
   docker stop <container-name>
   ```

2. **Build Failures**
   ```bash
   # Clean and rebuild
   ./gradlew clean build
   
   # Check Java version
   java -version
   ```

3. **Service Startup Issues**
   ```bash
   # Check service logs
   docker logs <service-name>
   
   # Check service health
   curl http://localhost:8080/actuator/health
   ```

### **Health Checks**

All services include health check endpoints:
```bash
# Microservice health
curl http://localhost:8081/actuator/health  # da-discovery
curl http://localhost:8082/actuator/health  # da-catalog
# ... etc for all services

# Infrastructure health
curl http://localhost:8180/health/ready     # Keycloak
curl http://localhost:9090/-/healthy        # Prometheus
curl http://localhost:3001/api/health       # Grafana
```

### **Performance Optimization**

1. **Resource Limits**: Configure appropriate CPU and memory limits
2. **Connection Pooling**: Optimize database connection pool sizes
3. **Caching**: Enable Redis caching for frequent operations
4. **Monitoring**: Use Prometheus metrics for performance tuning

---

## 🎯 **Next Steps**

1. **Testing & Quality Assurance**: Implement comprehensive test suite
2. **Documentation & Polish**: Complete API documentation and user guides
3. **Production Deployment**: Set up production environment with monitoring
4. **Kubernetes Support**: Add Kubernetes deployment configurations

---

**Last Updated**: January 27, 2025  
**Version**: 2.0 - Complete CI/CD Pipeline Implementation  
**Author**: DALab Development Team 