# Individual Service Control - Test Documentation

## Enhanced DALab Master Script Functionality

The `dalab-master.sh` script has been enhanced to support starting individual services, inspired by modern Docker orchestration patterns.

## New Commands Available

### List Available Services
```bash
# Show all available services
./dalab-master.sh services

# or
./dalab-master.sh list
```

**Output:**
```
Available Services:

Infrastructure Services:
  postgresql
  redis
  zookeeper
  kafka
  kafka-init
  kafka-ui
  keycloak

Microservices:
  da-discovery
  da-catalog
  da-policyengine
  da-reporting
  da-autolabel
  da-autoarchival
  da-autodelete
  da-autocompliance
  da-admin-service
```

### Start Individual Services

#### Start Keycloak Only
```bash
# Development environment
./dalab-master.sh start dev --service=keycloak

# With health checks
./dalab-master.sh start dev --service=keycloak --health-check

# With logs
./dalab-master.sh start dev --service=keycloak --logs
```

#### Start PostgreSQL Only
```bash
# Development environment
./dalab-master.sh start dev --service=postgresql --health-check

# Test environment (will use port 5532)
./dalab-master.sh start test --service=postgresql --health-check
```

#### Start Individual Microservice
```bash
# Start just the discovery service
./dalab-master.sh start dev --service=da-discovery --health-check

# Start catalog service in test environment
./dalab-master.sh start test --service=da-catalog --logs
```

### Restart Individual Services
```bash
# Restart Keycloak
./dalab-master.sh restart dev --service=keycloak

# Restart discovery service with logs
./dalab-master.sh restart dev --service=da-discovery --logs
```

## Service-Specific Features

### Automatic Port Detection
The script automatically detects the correct ports based on environment:

**Development Environment:**
- Keycloak: http://localhost:8180
- PostgreSQL: localhost:5432
- da-discovery: http://localhost:8081

**Test Environment:**
- Keycloak: http://localhost:8280
- PostgreSQL: localhost:5532  
- da-discovery: http://localhost:8181

### Health Check Integration
Each service has tailored health checks:

- **PostgreSQL**: `pg_isready` check
- **Keycloak**: HTTP health endpoint check
- **Kafka**: Topic listing check
- **Redis**: PING check
- **Microservices**: Spring Boot actuator health check

### Service URLs Display
After starting a service, relevant URLs are displayed:

```bash
# Starting Keycloak shows:
Keycloak Admin Console: http://localhost:8180/admin
Keycloak Realm: http://localhost:8180/realms/dalab

# Starting discovery service shows:
da-discovery API: http://localhost:8081
da-discovery Health: http://localhost:8081/actuator/health
```

## Usage Examples

### Quick Development Workflow
```bash
# Start database first
./dalab-master.sh start dev --service=postgresql --health-check

# Start Keycloak for authentication
./dalab-master.sh start dev --service=keycloak --health-check

# Start specific microservice for development
./dalab-master.sh start dev --service=da-catalog --logs
```

### Testing Workflow
```bash
# Start test database
./dalab-master.sh start test --service=postgresql --health-check

# Test Keycloak integration
./dalab-master.sh start test --service=keycloak --health-check

# Start service under test
./dalab-master.sh start test --service=da-discovery --health-check
```

### Debugging Workflow
```bash
# Restart problematic service with logs
./dalab-master.sh restart dev --service=da-policyengine --logs

# Start infrastructure components only
./dalab-master.sh start dev --infrastructure-only

# Then start individual microservice for debugging
./dalab-master.sh start dev --service=da-catalog --health-check --logs
```

## Benefits

### Development Efficiency
- **Faster Startup**: Start only needed services
- **Resource Optimization**: Lower memory/CPU usage
- **Focused Testing**: Test individual components

### Debugging Advantages
- **Isolated Logs**: See logs for specific service only
- **Quick Restarts**: Restart just the problematic service
- **Health Monitoring**: Built-in health checks per service

### Environment Flexibility
- **Multi-Environment**: Same commands work for dev/test/prod
- **Port Awareness**: Automatically uses correct ports per environment
- **Network Isolation**: Respects environment network boundaries

## Integration with Existing Workflow

### Compatible with Existing Commands
```bash
# Still works - full environment
./dalab-master.sh start dev

# Still works - infrastructure only
./dalab-master.sh start dev --infrastructure-only

# Still works - microservices only
./dalab-master.sh start dev --services-only

# NEW - individual service
./dalab-master.sh start dev --service=keycloak
```

### Error Handling
- Service validation (checks if service exists)
- Environment validation
- Health check timeouts
- Dependency awareness (networks, volumes)

This enhancement provides fine-grained control while maintaining backward compatibility with existing workflows. 