# Data Automation Lab - Keycloak Platform Configuration

This directory contains Keycloak platform configuration resources for the Data Automation Lab authentication system.

## ⚠️ **IMPORTANT: Docker Consolidation Notice**

**This directory no longer contains Docker Compose files.** All infrastructure has been consolidated following **Strategy 3: Centralized Environment Management**.

**New Infrastructure Locations**:
- **Development**: `deployment/environments/dev/docker-compose.yml`
- **Test**: `deployment/environments/test/docker-compose.yml`  
- **Production**: `deployment/environments/prod/docker-compose.yml`

## Directory Structure

```
keycloak/
├── env.dev.example             # Development environment variables
├── env.prod.example            # Production environment variables
├── env.social-login.example    # Social login configuration template
├── keycloak-health-check.sh    # Health check script for Keycloak
├── keycloak-import/            # Keycloak realm import files
├── postgres-init/              # PostgreSQL initialization scripts
├── ssl-certs/                  # SSL certificates for production
└── nginx/                      # Nginx configuration files
```

## Quick Start

### Development Environment

1. **Navigate to Docker directory:**
   ```bash
   cd src/main/docker
   ```

2. **Start Keycloak (file-based database):**
   ```bash
   docker-compose -f docker-compose.dev.yml up keycloak
   ```

3. **Access Keycloak Admin Console:**
   - URL: http://localhost:8080
   - Username: `admin`
   - Password: `admin123`

### Test Environment

1. **Start test environment:**
   ```bash
   docker-compose -f docker-compose.test.yml up
   ```

2. **Access Keycloak:**
   - URL: http://localhost:8082
   - Username: `admin`
   - Password: `admin_test_123`

### Production Environment

1. **Create production environment file:**
   ```bash
   cp env.prod.example .env
   ```

2. **Update environment variables with secure values:**
   ```bash
   # Edit .env file with production values
   nano .env
   ```

3. **Start production environment:**
   ```bash
   docker-compose -f docker-compose.prod.yml up -d
   ```

## Environment Configurations

### Development (docker-compose.dev.yml)

**Configuration:**
- **Keycloak**: Port 8080 (HTTP), 8443 (HTTPS)
- **Database**: File-based (dev-file) - Fast startup, data persists in Docker volume
- **Admin**: admin/admin123
- **Features**: Scripts enabled for development

**Services:**
- `keycloak`: Keycloak service with file-based database

**Advantages:**
- Fast startup time
- No external database dependencies
- Perfect for development and testing
- Data persists between container restarts

### Test (docker-compose.test.yml)

**Configuration:**
- **Keycloak**: Port 8082 (HTTP), 8445 (HTTPS)
- **Database**: File-based (dev-file) - Isolated test environment
- **Admin**: admin/admin_test_123
- **Features**: Optimized for testing

**Services:**
- `keycloak`: Keycloak with test configuration
- `frontend-test`: Optional frontend test container

**Advantages:**
- Isolated test environment
- Fast test execution
- No database setup required

### Production (docker-compose.prod.yml)

**Configuration:**
- **Keycloak**: Port 8080 (HTTP), 8443 (HTTPS)
- **Database**: PostgreSQL - Production-ready with clustering support
- **Security**: HTTPS enforced, strict hostname validation
- **Performance**: Optimized startup, resource limits

**Services:**
- `postgres`: PostgreSQL with production settings
- `keycloak`: Keycloak with PostgreSQL backend
- `nginx`: Reverse proxy (profile: nginx)
- `redis`: Session storage (profile: redis)

**Advantages:**
- Production-ready database
- Data persistence and backup capabilities
- Clustering and high availability support
- Advanced security features

## Database Configuration Summary

| Environment | Database Type | Port | Use Case |
|-------------|---------------|------|----------|
| Development | dev-file | 8080 | Fast development, local testing |
| Test | dev-file | 8082 | Automated testing, CI/CD |
| Production | PostgreSQL | 8080/8443 | Production deployment, clustering |

## Usage Examples

### Start Development Environment

```bash
# Start Keycloak with file database
docker-compose -f docker-compose.dev.yml up keycloak

# Start in background
docker-compose -f docker-compose.dev.yml up -d
```

### Start Test Environment

```bash
# All test services
docker-compose -f docker-compose.test.yml up

# With frontend testing
docker-compose -f docker-compose.test.yml --profile frontend up
```

### Start Production Environment

```bash
# Core services (PostgreSQL + Keycloak)
docker-compose -f docker-compose.prod.yml up -d

# With Nginx reverse proxy
docker-compose -f docker-compose.prod.yml --profile nginx up -d

# With Redis session storage
docker-compose -f docker-compose.prod.yml --profile redis up -d

# All services
docker-compose -f docker-compose.prod.yml --profile nginx --profile redis up -d
```

### Stop Services

```bash
# Stop and remove containers
docker-compose -f docker-compose.dev.yml down

# Stop and remove containers with volumes
docker-compose -f docker-compose.dev.yml down -v
```

### View Logs

```bash
# All services
docker-compose -f docker-compose.dev.yml logs

# Specific service
docker-compose -f docker-compose.dev.yml logs keycloak

# Follow logs
docker-compose -f docker-compose.dev.yml logs -f keycloak
```

## Realm Configuration

The Data Automation Lab realm (`dalab`) is automatically imported with:

### 🔑 **Important: Two Different Login Systems**

#### 1. Keycloak Admin Console (for managing Keycloak)
- **URL**: http://localhost:8080/admin
- **Username**: `admin`
- **Password**: `admin123`
- **Purpose**: To manage Keycloak configuration, realms, users, etc.

#### 2. Application Login (for Data Automation Lab UI)
- **URL**: Through your frontend application
- **Test Users**: See table below (all have password `admin`)
- **Purpose**: To log into the Data Automation Lab application

### Test Users (Password: `admin`)

| Username | Role | Email | Full Name |
|----------|------|-------|-----------|
| admin | ROLE_ADMIN | admin@dalab.com | Admin Administrator |
| cdo | ROLE_CDO | cdo@dalab.com | Sarah Johnson |
| director | ROLE_DIRECTOR | director@dalab.com | Michael Chen |
| dataengineer | ROLE_DATA_ENGINEER | dataengineer@dalab.com | Emily Rodriguez |
| datascientist | ROLE_DATA_SCIENTIST | datascientist@dalab.com | David Kumar |

### Client Configuration

- **Client ID**: `dalab-ui`
- **Redirect URIs**: Configured for localhost development
- **Public Client**: Suitable for frontend applications

See `keycloak-import/README.md` for detailed realm configuration.

## Configuration Files

### Environment Variables

Create `.env` file from examples and customize:

```bash
# Development
cp env.dev.example .env

# Production  
cp env.prod.example .env
```

**Key Variables:**
- `KEYCLOAK_ADMIN`: Admin username
- `KEYCLOAK_ADMIN_PASSWORD`: Admin password
- `POSTGRES_PASSWORD`: Database password
- `KEYCLOAK_HOSTNAME`: Public hostname for Keycloak

### Keycloak Realm Import

Place realm configuration files in `keycloak-import/` directory:

```
keycloak-import/
├── dalab-realm.json           # Main realm configuration
├── dalab-test-realm.json      # Test realm configuration
└── users.json                 # User import file
```

### PostgreSQL Initialization

Place SQL scripts in `postgres-init/` directory:

```
postgres-init/
├── 01-init-database.sql       # Database initialization
├── 02-create-users.sql        # User creation
└── 03-grant-permissions.sql   # Permission setup
```

### SSL Certificates (Production)

Place SSL certificates in `ssl-certs/` directory:

```
ssl-certs/
├── server.crt.pem            # Certificate file
├── server.key.pem            # Private key file
└── ca-bundle.crt             # Certificate authority bundle
```

## Health Checks

All services include health checks:

### Keycloak Health Check

The `keycloak-health-check.sh` script checks:
- Service availability on configured port
- Health endpoint response
- Ready state confirmation

### PostgreSQL Health Check

Built-in health check using `pg_isready`:
- Database connection availability
- Service responsiveness

### Manual Health Check

```bash
# Keycloak
curl http://localhost:8080/health/ready

# PostgreSQL
docker exec dalab-postgres-dev pg_isready -U keycloak
```

## Troubleshooting

### Common Issues

#### 1. Keycloak Startup Failure

**Error**: `Invalid value for option 'kc.db': h2`

**Solution**: Use `dev-file` instead of `h2` for development:
```yaml
environment:
  KC_DB: dev-file
```

#### 2. Port Conflicts

**Error**: `Port already in use`

**Solution**: Change ports in docker-compose file or stop conflicting services:
```bash
# Check what's using the port
netstat -ano | findstr :8080

# Kill process (Windows)
taskkill /PID <PID> /F
```

#### 3. Permission Issues

**Error**: `Permission denied` for health check script

**Solution**: Ensure script is executable:
```bash
# Linux/Mac
chmod +x keycloak-health-check.sh

# Windows (in Git Bash)
git update-index --chmod=+x keycloak-health-check.sh
```

#### 4. Database Connection Issues

**Error**: `Connection refused` to PostgreSQL

**Solution**: 
1. Ensure PostgreSQL is healthy before starting Keycloak
2. Check network connectivity
3. Verify database credentials

```bash
# Check PostgreSQL logs
docker-compose logs postgres

# Test connection
docker exec -it dalab-postgres-dev psql -U keycloak -d keycloak
```

#### 5. Volume Mount Issues

**Error**: `No such file or directory` for volume mounts

**Solution**: Create required directories:
```bash
mkdir -p keycloak-import postgres-init ssl-certs nginx/conf.d
```

### Debugging Commands

```bash
# Check container status
docker-compose ps

# View container logs
docker-compose logs [service-name]

# Execute commands in container
docker exec -it dalab-keycloak-dev bash

# Check network connectivity
docker network ls
docker network inspect dalab-dev

# View container resource usage
docker stats
```

### Performance Tuning

#### Development Environment

```yaml
# Reduce resource usage
deploy:
  resources:
    limits:
      memory: 512M
      cpus: '0.5'
```

#### Production Environment

```yaml
# Optimize for production
environment:
  KC_CACHE: ispn
  KC_CACHE_STACK: kubernetes
  
deploy:
  resources:
    limits:
      memory: 2G
      cpus: '1.0'
```

## Security Considerations

### Development

- Default passwords are used for convenience
- HTTP is enabled for local development
- Hostname validation is disabled

### Production

- **Change all default passwords**
- **Use HTTPS only**
- **Enable hostname validation**
- **Use external secrets management**
- **Regular security updates**
- **Network isolation**
- **Resource limits**

### Best Practices

1. **Secrets Management**: Use Docker secrets or external secret management
2. **Network Security**: Use custom networks with restricted access
3. **Resource Limits**: Set appropriate CPU and memory limits
4. **Monitoring**: Enable health checks and monitoring
5. **Backups**: Regular database and configuration backups
6. **Updates**: Keep images updated with security patches

## Integration with Frontend

The frontend application connects to Keycloak using these environment variables:

```env
# Development
REACT_APP_ENV: test
REACT_APP_API_BASE_URL: http://backend-test:8080/api
REACT_APP_KEYCLOAK_URL=http://localhost:8080
REACT_APP_KEYCLOAK_REALM=dalab
REACT_APP_KEYCLOAK_CLIENT_ID=dalab-ui

# Test
REACT_APP_KEYCLOAK_URL=http://localhost:8082
REACT_APP_KEYCLOAK_REALM=dalab
REACT_APP_KEYCLOAK_CLIENT_ID=dalab-ui

# Production
REACT_APP_KEYCLOAK_URL=https://auth.dalab.com
REACT_APP_KEYCLOAK_REALM=dalab
REACT_APP_KEYCLOAK_CLIENT_ID=dalab-ui
```

## Support

For additional support:
- Check container logs: `docker-compose logs [service]`
- Review Keycloak documentation: https://www.keycloak.org/documentation
- Check PostgreSQL logs for database issues
- Verify network connectivity between services

---

**Last Updated**: December 2024  
**Version**: 1.0.0  
**Maintainer**: Data Automation Lab Team 