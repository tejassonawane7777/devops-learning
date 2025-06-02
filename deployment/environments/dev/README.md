# Development Environment

This directory contains all configuration files and scripts needed for the DALab development environment.

## 🚀 Quick Start

```bash
# Start full development stack
cd deployment
./scripts/start-dev.sh

# Or start individual components
docker-compose -f environments/dev/docker-compose.yml up -d
```

## 📁 Files

### Core Configuration
- `docker-compose.yml` - Main development stack definition
- `env.dev.example` - Environment variables template
- `env.social-login.example` - Social login configuration template

### Service Ports (Development)
- **Frontend (new-ui)**: http://localhost:3000
- **Keycloak**: http://localhost:8180
- **PostgreSQL**: localhost:5432
- **Redis**: localhost:6379
- **Kafka**: localhost:9092
- **Kafka UI**: http://localhost:8090

### Microservices Ports
- **da-discovery**: http://localhost:8081
- **da-catalog**: http://localhost:8082
- **da-policyengine**: http://localhost:8083
- **da-reporting**: http://localhost:8084
- **da-autolabel**: http://localhost:8085
- **da-autoarchival**: http://localhost:8086
- **da-autodelete**: http://localhost:8087
- **da-autocompliance**: http://localhost:8088
- **da-admin-service**: http://localhost:8089

## 🔧 Configuration

### Environment Variables
Copy and customize the environment files:
```bash
cp env.dev.example .env
cp env.social-login.example .env.social-login
```

### Database Setup
The development environment automatically:
- Creates 10 databases for all services
- Initializes common schema with test data
- Sets up database users and permissions

### Authentication Setup
Keycloak is pre-configured with:
- DALab realm
- 5 test users with different roles
- Development OAuth2 applications
- Social login providers (when configured)

## 🔑 Test Users

| Username | Password | Role | Description |
|----------|----------|------|-------------|
| admin | admin | ADMIN | Full system access |
| policy.manager | password | POLICY_MANAGER | Policy management |
| data.steward | password | DATA_STEWARD | Data governance |
| data.engineer | password | DATA_ENGINEER | Data operations |
| user | password | USER | Basic access |

## 🧪 Development Features

### Hot Reload
- Frontend: React hot reload enabled
- Backend: Spring Boot DevTools for automatic restart
- Configuration: Volume mounts for live config updates

### Debug Support
- Debug ports exposed for all services
- JVM debug arguments configured
- IDE remote debugging support

### Test Data
- Pre-loaded with sample assets, labels, policies
- Realistic data for comprehensive testing
- Reset scripts available for clean state

## 📊 Monitoring

### Available Dashboards
- **Kafka UI**: http://localhost:8090/kafka-ui
- **Health Checks**: All services expose /actuator/health
- **Logs**: Centralized logging via Docker Compose

### Development Tools
- **pgAdmin**: Database administration
- **Redis Commander**: Cache inspection
- **API Documentation**: OpenAPI/Swagger endpoints

## 🔄 Common Operations

### Start Services
```bash
# Full stack
docker-compose up -d

# Infrastructure only
docker-compose up -d postgres keycloak kafka redis

# Specific service
docker-compose up -d da-discovery
```

### View Logs
```bash
# All services
docker-compose logs -f

# Specific service
docker-compose logs -f da-discovery

# Follow logs
docker-compose logs -f --tail=100
```

### Reset Environment
```bash
# Stop and remove all containers
docker-compose down -v

# Clean up volumes and networks
docker system prune -f

# Restart fresh
docker-compose up -d
```

### Rebuild Services
```bash
# Rebuild all services
docker-compose build

# Rebuild specific service
docker-compose build da-discovery

# Force rebuild
docker-compose build --no-cache
```

## 🐛 Troubleshooting

### Common Issues

**Services fail to start**
- Check port conflicts with `netstat -an | findstr :8080`
- Ensure Docker has enough memory (8GB recommended)
- Verify environment variables are set correctly

**Database connection errors**
- Wait for PostgreSQL to fully initialize (30-60 seconds)
- Check database logs: `docker-compose logs postgres`
- Verify database schemas are created

**Keycloak authentication issues**
- Ensure Keycloak is fully started before services
- Check realm configuration in Keycloak admin console
- Verify JWT token configuration in services

**Frontend not loading**
- Check if Keycloak is accessible at http://localhost:8180
- Verify API base URLs in frontend configuration
- Check browser console for CORS errors

### Diagnostic Commands
```bash
# Check service health
curl http://localhost:8081/actuator/health

# Check Keycloak realm
curl http://localhost:8180/auth/realms/jhipster

# Check database connectivity
docker-compose exec postgres psql -U admin -d discovery -c "\dt"

# Check Kafka topics
docker-compose exec kafka kafka-topics.sh --list --bootstrap-server localhost:9092
```

## 📝 Development Workflow

1. **Start Infrastructure**: `docker-compose up -d postgres keycloak kafka redis`
2. **Start Services**: Run individual services from IDE or `docker-compose up -d`
3. **Start Frontend**: `cd new-ui/frontend && npm start`
4. **Access Application**: http://localhost:3000
5. **Login**: Use test users or create new accounts
6. **Develop**: Make changes with hot reload
7. **Test**: Run integration tests against development stack

---

**Environment**: Development  
**Updated**: 2025-01-03  
**Maintainer**: DALab Development Team 

## 🌐 Service Access Information

### Infrastructure Services
- **PostgreSQL Database**: `localhost:5432`
  - Username: `dalab` | Password: `dalab`
  - Database: `dalab` (primary) + 10 service-specific databases
  
- **Keycloak (Identity & Access Management)**: `http://localhost:8180`
  - Admin Console: `http://localhost:8180/admin`
  - Admin Username: `admin` | Password: `admin`
  - DALab Realm: `http://localhost:8180/auth/realms/dalab`
  
- **Kafka Message Broker**: `localhost:9092`
  - Bootstrap Servers: `localhost:9092`
  - 14 Auto-created Topics (see Kafka UI for details)
  
- **Kafka UI (Management Interface)**: `http://localhost:8090`
  - Cluster: `dalab-local`
  - Topics, Consumers, Messages, Schema Registry
  
- **Redis Cache**: `localhost:6379`
  - No authentication in development
  - Used for session management and application caching

### 🔍 Troubleshooting & Diagnostics

#### Port Conflicts
If you encounter port conflicts, check:
- **Port 8180**: Keycloak (changed from 9080 for consistency)
- **Port 8090**: Kafka UI (changed from 8080 to avoid conflicts)
- **Port 5432**: PostgreSQL
- **Port 6379**: Redis
- **Port 9092**: Kafka

#### Service Dependencies
1. **PostgreSQL** must be healthy before Keycloak starts
2. **Keycloak** must be ready before microservices start
3. **Kafka** must be available for event-driven communication
4. **Redis** must be accessible for caching and sessions