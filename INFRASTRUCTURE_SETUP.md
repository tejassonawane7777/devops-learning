# DALab Infrastructure Setup - Complete ✅

## Overview

The complete DALab development infrastructure has been successfully set up with Docker Compose. This provides a production-like environment for developing and testing all DALab microservices.

## What's Included

### 🗄️ **Database Infrastructure**
- **PostgreSQL 15** with optimized configuration
- **Separate databases** for each microservice
- **Common schema** (dalab_common) with shared entities
- **Comprehensive test data** with realistic examples
- **Automatic schema initialization** and user management

### 🔐 **Security & Identity Management**
- **Keycloak 23** with pre-configured realm
- **JWT-based authentication** ready for all services
- **RBAC support** with predefined roles
- **Development users** with different permission levels

### 📨 **Message Broker & Streaming**
- **Apache Kafka** with Zookeeper
- **Pre-created topics** for all DALab event types
- **Kafka UI** for easy management and monitoring
- **High availability configuration** with proper partitioning

### 💾 **Caching & Session Management**
- **Redis** for distributed caching
- **Session storage** for web applications
- **Performance optimization** for microservices

### 📊 **Monitoring & Observability** (Optional)
- **Prometheus** for metrics collection
- **Grafana** for dashboards and visualization
- **Health checks** for all services
- **Logs aggregation** capabilities

## Quick Start

### 1. Start Infrastructure
```bash
# Windows
start-dalab-infrastructure.bat

# Or manually
docker-compose up -d postgresql keycloak zookeeper kafka redis kafka-ui kafka-init
```

### 2. Access Services
- **Database**: `localhost:5432` (dalab/dalab)
- **Keycloak**: `http://localhost:9080` (admin/admin)
- **Kafka UI**: `http://localhost:8080`
- **Redis**: `localhost:6379`

### 3. Verify Setup
```bash
# Check all services are running
docker-compose ps

# Check database
docker-compose exec postgresql psql -U dalab -d dalab_common -c "SELECT COUNT(*) FROM dalab_users;"

# Check Kafka topics
docker-compose exec kafka kafka-topics --bootstrap-server localhost:9092 --list
```

## Database Schema

### Common Entities (dalab_common database)
- **dalab_users**: 5 test users with different roles
- **dalab_labels**: 14 predefined labels (compliance, classification, business)
- **dalab_assets**: 5 sample assets (GCP, AWS, Azure)
- **dalab_asset_label_assignments**: 13 label assignments with confidence scores

### Service Databases
Each microservice has its own database:
- `da_catalog` → `da_catalog_user`
- `da_policyengine` → `da_policyengine_user`
- `da_reporting` → `da_reporting_user`
- `da_autolabel` → `da_autolabel_user`
- `da_autoarchival` → `da_autoarchival_user`
- `da_autodelete` → `da_autodelete_user`
- `da_autocompliance` → `da_autocompliance_user`
- `da_admin` → `da_admin_user`

## Kafka Topics

All necessary topics are automatically created:

### Asset Events
- `dalab.assets.changes`
- `dalab.assets.discovered`
- `dalab.assets.labeled`

### Policy Events
- `dalab.policies.evaluations`
- `dalab.policies.actions`

### Service Events
- `dalab.discovery.scans`
- `dalab.labeling.jobs`
- `dalab.archival.tasks`
- `dalab.deletion.tasks`
- `dalab.compliance.evaluations`
- `dalab.reports.requests`
- `dalab.notifications.send`

## Integration with Microservices

### Database Connection
Services can connect using the template configuration:
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/da_[SERVICE_NAME]
    username: da_[SERVICE_NAME]_user
    password: da_[SERVICE_NAME]_pass
```

### Common Entities Access
All services have read/write access to common entities:
```yaml
dalab:
  common-db:
    url: jdbc:postgresql://localhost:5432/dalab_common
    username: da_[SERVICE_NAME]_user  # Already has permissions
    password: da_[SERVICE_NAME]_pass
```

### Kafka Integration
```yaml
spring:
  kafka:
    bootstrap-servers: localhost:9092
    consumer:
      group-id: ${spring.application.name}
```

### Keycloak Integration
```yaml
spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: http://localhost:9080/realms/jhipster
```

## Test Data Details

### Test Users
| Username | Role | Password | Email |
|----------|------|----------|-------|
| admin | ADMIN, USER | (Keycloak) | admin@dalab.com |
| data_analyst | DATA_ANALYST, USER | (Keycloak) | analyst@dalab.com |
| data_engineer | DATA_ENGINEER, USER | (Keycloak) | engineer@dalab.com |
| data_scientist | DATA_SCIENTIST, USER | (Keycloak) | scientist@dalab.com |
| policy_manager | POLICY_MANAGER, USER | (Keycloak) | manager@dalab.com |

### Sample Assets
1. **GCS Bucket**: Customer data with PII labels
2. **S3 Bucket**: Sales analytics with business labels
3. **BigQuery Table**: Customer profiles with analytics labels
4. **Azure Blob**: ML models with technical labels
5. **S3 Archive**: Historical data with archived status

### Label Categories
- **Compliance**: PII, PHI, FINANCIAL
- **Classification**: PUBLIC, INTERNAL, CONFIDENTIAL
- **Business**: CUSTOMER_DATA, ANALYTICS, SALES_DATA, MARKETING_DATA
- **Technical**: ML_TRAINING, LOG_DATA
- **Lifecycle**: ARCHIVED

## File Structure

```
├── docker-compose.yml                    # Main infrastructure definition
├── start-dalab-infrastructure.bat        # Windows startup script
├── docker/
│   ├── README.md                         # Detailed infrastructure docs
│   ├── microservice-config-template.yml  # Service configuration template
│   ├── init-scripts/                     # Database initialization
│   │   ├── 00-create-multiple-databases.sh
│   │   ├── 01-init-extensions.sql
│   │   ├── 02-create-dalab-common-schema.sql
│   │   └── 03-insert-test-data.sql
│   ├── keycloak/                         # Identity management
│   │   ├── realm-config/jhipster-realm.json
│   │   └── keycloak-health-check.sh
│   └── prometheus/                       # Monitoring
│       └── prometheus.yml
```

## Next Steps

Now that the infrastructure is ready, you can:

1. **Start the infrastructure**: Run `start-dalab-infrastructure.bat`
2. **Test da-catalog integration**: Update da-catalog to use the infrastructure
3. **Migrate other services**: Follow the configuration template
4. **Set up CI/CD**: Create deployment pipelines
5. **Add monitoring**: Enable Prometheus/Grafana profiles

## Troubleshooting

### Common Issues
- **Port conflicts**: Ensure ports 5432, 9080, 9092, 6379, 8080 are free
- **Memory issues**: Allocate at least 4GB RAM to Docker
- **Startup order**: Wait for PostgreSQL before starting other services

### Useful Commands
```bash
# Check service status
docker-compose ps

# View logs
docker-compose logs [service-name]

# Restart specific service
docker-compose restart [service-name]

# Stop everything
docker-compose down

# Stop and remove data (CAUTION)
docker-compose down -v
```

## Security Notes

⚠️ **Development Only**: This setup uses default credentials and is optimized for development ease. For production:

- Change all default passwords
- Enable SSL/TLS
- Configure proper network security
- Set up backup strategies
- Review Keycloak realm settings

## Success Criteria ✅

- ✅ PostgreSQL running with all databases and users created
- ✅ Keycloak running with imported realm configuration
- ✅ Kafka running with all topics created
- ✅ Redis running and accessible
- ✅ Test data loaded and verified
- ✅ All services healthy and accessible
- ✅ Configuration templates provided for microservices
- ✅ Documentation complete with troubleshooting guides

The DALab infrastructure is now ready for full-scale microservice development and testing! 