# DALab Infrastructure & Microservices Architecture Overview

**Last Updated**: January 27, 2025  
**Status**: Production Ready - Complete Implementation

## 🏗️ **Architecture Overview**

DALab (Data Automation Lab) is a comprehensive enterprise-grade data governance platform built with a microservices architecture. The system consists of **9 microservices**, **shared infrastructure components**, and a **modern React frontend**, all orchestrated through Docker containers.

### **High-Level Architecture**

```
┌─────────────────────────────────────────────────────────────────┐
│                        DALab Platform                          │
├─────────────────────────────────────────────────────────────────┤
│  Frontend (React + TypeScript)                                 │
│  └── new-ui/ (Port 3000)                                       │
├─────────────────────────────────────────────────────────────────┤
│  Microservices Layer (Ports 8081-8089)                         │
│  ├── da-discovery (8081)    │ da-catalog (8082)                │
│  ├── da-policyengine (8083) │ da-reporting (8084)              │
│  ├── da-autolabel (8085)    │ da-autoarchival (8086)           │
│  ├── da-autodelete (8087)   │ da-autocompliance (8088)         │
│  └── da-admin-service (8089)                                   │
├─────────────────────────────────────────────────────────────────┤
│  Infrastructure Layer                                          │
│  ├── PostgreSQL (5432)      │ Keycloak (8180)                  │
│  ├── Kafka (9092)           │ Redis (6379)                     │
│  └── Monitoring Stack (Prometheus/Grafana)                     │
└─────────────────────────────────────────────────────────────────┘
```

## 📊 **Microservices Breakdown**

### **1. da-discovery (Port 8081)**
**Purpose**: Multi-cloud asset discovery and scanning
- **Database**: `da_discovery` schema
- **Key Features**: 
  - AWS, GCP, Azure, OCI resource scanning
  - Configurable discovery rules
  - Event-driven architecture with Kafka
  - Real-time asset detection
- **APIs**: 8 REST endpoints for scan management, configuration, statistics
- **Technology**: Spring Boot, JPA, Kafka, Cloud provider SDKs

### **2. da-catalog (Port 8082)**
**Purpose**: Central data catalog and metadata management
- **Database**: `da_catalog` schema + `dalab_common` (shared entities)
- **Key Features**:
  - Asset metadata management
  - Business metadata and stewardship
  - Usage analytics and lineage tracking
  - Advanced search and filtering
- **APIs**: 8 REST endpoints for asset CRUD, search, lineage
- **Technology**: Spring Boot, JPA, Redis caching, Kafka events

### **3. da-policyengine (Port 8083)**
**Purpose**: Policy management and rule evaluation
- **Database**: `da_policyengine` schema
- **Key Features**:
  - Policy lifecycle management
  - Easy Rules integration
  - Draft workflow with approval process
  - Impact analysis and preview
- **APIs**: 12 REST endpoints for policy CRUD, evaluation, drafts
- **Technology**: Spring Boot, Easy Rules engine, JPA

### **4. da-reporting (Port 8084)**
**Purpose**: Analytics, dashboards, and cross-service reporting
- **Database**: `da_reporting` schema
- **Key Features**:
  - Governance score calculation
  - Cost savings analysis
  - Cross-service data aggregation
  - Notification system
- **APIs**: 6 REST endpoints for dashboards, reports, notifications
- **Technology**: Spring Boot, OpenFeign clients, JPA

### **5. da-autolabel (Port 8085)**
**Purpose**: AI-powered data classification and labeling
- **Database**: `da_autolabel` schema
- **Key Features**:
  - OpenAI/Ollama LLM integration
  - Batch labeling jobs
  - Confidence scoring
  - Active learning feedback
- **APIs**: 8 REST endpoints for ML jobs, results, feedback
- **Technology**: Spring Boot, LLM clients, JPA, Kafka

### **6. da-autoarchival (Port 8086)**
**Purpose**: Automated data archival and storage optimization
- **Database**: `da_autoarchival` schema
- **Key Features**:
  - Multi-cloud storage management
  - Cost estimation and optimization
  - Automated archival policies
  - Asset restoration
- **APIs**: 7 REST endpoints for archival tasks, cost estimation
- **Technology**: Spring Boot, Cloud storage clients, JPA

### **7. da-autodelete (Port 8087)**
**Purpose**: Secure data deletion and compliance validation
- **Database**: `da_autodelete` schema
- **Key Features**:
  - Compliance validation before deletion
  - Secure erasure protocols
  - Audit trails and verification
  - Quarantine management
- **APIs**: 7 REST endpoints for deletion tasks, compliance checks
- **Technology**: Spring Boot, Compliance validators, JPA

### **8. da-autocompliance (Port 8088)**
**Purpose**: Regulatory compliance monitoring and risk assessment
- **Database**: `da_autocompliance` schema
- **Key Features**:
  - Multi-regulation support (GDPR, HIPAA, SOX, PCI-DSS)
  - Real-time violation detection
  - Risk assessment and heatmaps
  - Compliance control evaluation
- **APIs**: 9 REST endpoints for violations, regulations, controls
- **Technology**: Spring Boot, Rule engine, JPA

### **9. da-admin-service (Port 8089)**
**Purpose**: System administration and user management
- **Database**: `da_admin` schema
- **Key Features**:
  - Keycloak integration for user management
  - Role-based access control (RBAC)
  - System health monitoring
  - Cloud connection management
- **APIs**: 12 REST endpoints for users, system monitoring, jobs
- **Technology**: Spring Boot, Keycloak client, JPA

## 🗄️ **Database Architecture**

### **Database Strategy: Multi-Database with Shared Schema**

DALab uses a **hybrid database approach** combining:
- **Service-specific databases** for isolated data
- **Shared common schema** (`dalab_common`) for cross-service entities

### **Database Structure**

```
PostgreSQL Instance (Port 5432)
├── dalab_common (Shared Schema)
│   ├── dalab_users           # User profiles and roles
│   ├── dalab_assets          # Central asset repository
│   ├── dalab_labels          # Label taxonomy
│   └── dalab_asset_label_assignments # Asset-label relationships
├── da_discovery              # Discovery service data
├── da_catalog                # Catalog service data
├── da_policyengine           # Policy engine data
├── da_reporting              # Reporting service data
├── da_autolabel              # Auto-labeling service data
├── da_autoarchival           # Archival service data
├── da_autodelete             # Deletion service data
├── da_autocompliance         # Compliance service data
└── da_admin                  # Admin service data
```

### **Shared Entities (da-protos)**

The `da-protos` module contains shared entities used across multiple services:

```java
// Core shared entities
com.dalab.common.model.entity.Asset                    // Central asset representation
com.dalab.common.model.entity.Label                    // Label taxonomy
com.dalab.common.model.entity.User                     // User profiles
com.dalab.common.model.entity.AssetLabelAssignment     // Asset-label relationships
```

### **Database Users and Permissions**

Each service has dedicated database users with appropriate permissions:

```sql
-- Service-specific users
da_discovery_user      -- Full access to da_discovery + read access to dalab_common
da_catalog_user        -- Full access to da_catalog + read/write access to dalab_common
da_policyengine_user   -- Full access to da_policyengine + read access to dalab_common
-- ... similar pattern for other services
```

## 🔄 **Event-Driven Architecture (Kafka)**

### **Kafka Topics Configuration**

DALab uses **14 Kafka topics** for inter-service communication:

#### **Asset Events**
- `dalab.assets.changes` - Asset metadata changes
- `dalab.assets.discovered` - New asset discoveries
- `dalab.assets.labeled` - Asset labeling events

#### **Policy Events**
- `dalab.policies.evaluations` - Policy evaluation results
- `dalab.policies.actions` - Policy action triggers

#### **Service-Specific Events**
- `discovery-resource-events` - Discovery scan events
- `discovery-log-events` - Discovery log analysis
- `dalab.labeling.jobs` - Auto-labeling job events
- `dalab.archival.tasks` - Archival task events
- `dalab.deletion.tasks` - Deletion task events
- `dalab.compliance.evaluations` - Compliance evaluations
- `dalab.reports.requests` - Report generation requests
- `dalab.notifications.send` - Notification events

### **Event Flow Example**

```
1. da-discovery discovers new S3 bucket
   ↓
2. Publishes ResourceEvent to 'discovery-resource-events'
   ↓
3. da-catalog consumes event and updates asset catalog
   ↓
4. da-autolabel triggers labeling job for new asset
   ↓
5. Publishes LabelingEvent to 'dalab.assets.labeled'
   ↓
6. da-policyengine evaluates policies against labeled asset
   ↓
7. Publishes PolicyEvaluationEvent to 'dalab.policies.evaluations'
```

## 🔐 **Security & Authentication**

### **Keycloak Integration**

- **Port**: 8180
- **Realm**: `dalab-realm`
- **Authentication**: JWT + RBAC
- **Social Login**: Google/Facebook OAuth2 integration

### **Role-Based Access Control (RBAC)**

```java
// Supported roles
ADMIN           // System administration
CDO             // Chief Data Officer
DIRECTOR        // Director level access
DATA_ENGINEER   // Data engineering tasks
DATA_ANALYST    // Data analysis and reporting
POLICY_MANAGER  // Policy management
AUDITOR         // Audit and compliance
VIEWER          // Read-only access
```

### **JWT Configuration**

```yaml
spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: http://localhost:8180/realms/dalab
          jwk-set-uri: http://localhost:8180/realms/dalab/protocol/openid-connect/certs
```

## 🐳 **Docker & Deployment**

### **Container Architecture**

All services follow standardized container patterns:

```yaml
# Standard microservice configuration
da-discovery:
  build:
    context: ../../../da-discovery
    dockerfile: src/main/docker/Dockerfile
  ports:
    - "8081:8080"  # External:Internal
  environment:
    - SPRING_PROFILES_ACTIVE=dev
    - SPRING_DATASOURCE_URL=jdbc:postgresql://postgresql:5432/da_discovery
    - KAFKA_BOOTSTRAP_SERVERS=kafka:29092
    - KEYCLOAK_AUTH_SERVER_URL=http://keycloak:8080
```

### **Environment Management**

- **Development**: `deployment/environments/dev/`
- **Testing**: `deployment/environments/test/`
- **Production**: `deployment/environments/prod/`

### **Port Standardization**

| Service | External Port | Internal Port | Purpose |
|---------|---------------|---------------|---------|
| new-ui | 3000 | 3000 | React frontend |
| da-discovery | 8081 | 8080 | Asset discovery |
| da-catalog | 8082 | 8080 | Data catalog |
| da-policyengine | 8083 | 8080 | Policy management |
| da-reporting | 8084 | 8080 | Analytics & reporting |
| da-autolabel | 8085 | 8080 | AI labeling |
| da-autoarchival | 8086 | 8080 | Data archival |
| da-autodelete | 8087 | 8080 | Secure deletion |
| da-autocompliance | 8088 | 8080 | Compliance monitoring |
| da-admin-service | 8089 | 8080 | System administration |
| Keycloak | 8180 | 8080 | Authentication |
| PostgreSQL | 5432 | 5432 | Database |
| Kafka | 9092 | 9092 | Message broker |

## 📊 **Monitoring & Observability**

### **Monitoring Stack**

- **Prometheus**: Metrics collection (Port 9090)
- **Grafana**: Dashboards and visualization (Port 3001)
- **Alertmanager**: Alert routing and notification (Port 9093)

### **Health Checks**

All services include Spring Boot Actuator endpoints:

```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus
  endpoint:
    health:
      show-details: when-authorized
```

### **Available Dashboards**

1. **DALab System Overview**: System health, resource usage, performance metrics
2. **DALab Business Metrics**: Governance score, compliance violations, cost analysis

## 🚀 **Development Workflow**

### **Build System**

```bash
# Build all services
./gradlew build

# Build specific service
./gradlew :da-catalog:build

# Run tests
./gradlew test
```

### **Local Development**

```bash
# Start infrastructure
cd deployment/environments/dev
docker-compose up -d

# Start specific service
./gradlew :da-catalog:bootRun

# Start frontend
cd new-ui/frontend
npm start
```

### **CI/CD Pipeline**

DALab uses Hugging Face Spaces for zero-cost CI/CD:

- **Build Pipeline**: Automated builds and testing
- **Test Runner**: Comprehensive test execution
- **Deployment Manager**: Production deployment automation

## 🔧 **Configuration Management**

### **Environment Variables**

Each service supports environment-specific configuration:

```yaml
# Database configuration
SPRING_DATASOURCE_URL=jdbc:postgresql://postgresql:5432/da_catalog
SPRING_DATASOURCE_USERNAME=da_catalog_user
SPRING_DATASOURCE_PASSWORD=da_catalog_pass

# Kafka configuration
KAFKA_BOOTSTRAP_SERVERS=kafka:29092

# Keycloak configuration
KEYCLOAK_AUTH_SERVER_URL=http://keycloak:8080
```

### **Profile-Specific Configuration**

- **dev**: Development settings with debugging
- **test**: Test environment with mock services
- **prod**: Production settings with security hardening

## 📈 **Performance & Scalability**

### **Performance Targets**

- **Response Time**: <2 seconds for all API endpoints
- **Throughput**: Support for 1000+ concurrent users
- **Availability**: 99.9% uptime target

### **Scaling Strategy**

- **Horizontal Scaling**: Multiple instances per service
- **Database Scaling**: Read replicas for reporting services
- **Caching**: Redis for frequently accessed data
- **Load Balancing**: Nginx for request distribution

## 🔍 **Troubleshooting**

### **Common Issues**

1. **Database Connection**: Verify PostgreSQL is running and accessible
2. **Kafka Connectivity**: Check Kafka broker status and topic configuration
3. **Authentication**: Validate Keycloak realm configuration
4. **Service Discovery**: Ensure all services are registered and healthy

### **Logging**

```yaml
logging:
  level:
    com.dalab: INFO
    org.springframework.kafka: INFO
    org.springframework.security: INFO
```

### **Health Check Commands**

```bash
# Check service health
curl http://localhost:8081/actuator/health

# Check database connectivity
docker-compose exec postgresql pg_isready -U dalab

# Check Kafka topics
docker-compose exec kafka kafka-topics --bootstrap-server localhost:9092 --list
```

## 📚 **Documentation Structure**

- **API Documentation**: OpenAPI/Swagger for all endpoints
- **User Guides**: Role-specific usage instructions
- **Developer Guides**: Service development and contribution
- **Deployment Guides**: Environment setup and configuration

This comprehensive infrastructure overview demonstrates DALab's enterprise-grade architecture with proper separation of concerns, scalability, security, and maintainability. 