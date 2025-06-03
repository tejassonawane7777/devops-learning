@echo off
REM DALab Microservices Startup Issues Fix Script (Windows Batch Version)
REM This script addresses configuration mismatches, port conflicts, and Docker setup issues

setlocal enabledelayedexpansion

set SCRIPT_DIR=%~dp0
set PROJECT_ROOT=%SCRIPT_DIR%\..\..

echo [INFO] DALab Microservices Startup Issues Fix
echo ========================================
echo.

REM Fix 1: Update da-catalog application.properties
echo [INFO] Fixing da-catalog application.properties...
(
echo # DALab Da-catalog Service Configuration
echo # Standardized configuration for Docker and local development
echo.
echo spring.application.name=da-catalog
echo.
echo # Server Configuration
echo server.port=8081
echo server.servlet.context-path=/api/v1/catalog
echo.
echo # Database Configuration - using infrastructure PostgreSQL
echo spring.datasource.url=jdbc:postgresql://${DB_HOST:localhost}:${DB_PORT:5432}/da_catalog
echo spring.datasource.username=${DB_USER:da_catalog_user}
echo spring.datasource.password=${DB_PASS:da_catalog_pass}
echo spring.datasource.driver-class-name=org.postgresql.Driver
echo.
echo # Connection Pool Configuration
echo spring.datasource.hikari.maximum-pool-size=${DB_POOL_SIZE:10}
echo spring.datasource.hikari.minimum-idle=2
echo spring.datasource.hikari.connection-timeout=30000
echo spring.datasource.hikari.idle-timeout=600000
echo spring.datasource.hikari.max-lifetime=1800000
echo.
echo # JPA Configuration
echo spring.jpa.hibernate.ddl-auto=${JPA_DDL_AUTO:update}
echo spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect
echo spring.jpa.properties.hibernate.default_schema=da_catalog_schema
echo spring.jpa.properties.hibernate.jdbc.time_zone=UTC
echo spring.jpa.properties.hibernate.format_sql=true
echo spring.jpa.show-sql=${JPA_SHOW_SQL:false}
echo.
echo # Kafka Configuration - using infrastructure Kafka
echo spring.kafka.bootstrap-servers=${KAFKA_BOOTSTRAP_SERVERS:localhost:9092}
echo spring.kafka.consumer.group-id=${spring.application.name}
echo spring.kafka.consumer.auto-offset-reset=earliest
echo spring.kafka.consumer.key-deserializer=org.apache.kafka.common.serialization.StringDeserializer
echo spring.kafka.consumer.value-deserializer=org.apache.kafka.common.serialization.StringDeserializer
echo spring.kafka.consumer.properties.spring.json.trusted.packages=com.dalab.*
echo spring.kafka.producer.key-serializer=org.apache.kafka.common.serialization.StringSerializer
echo spring.kafka.producer.value-serializer=org.apache.kafka.common.serialization.StringSerializer
echo spring.kafka.producer.retries=3
echo spring.kafka.producer.acks=all
echo.
echo # Security Configuration - using infrastructure Keycloak
echo spring.security.oauth2.resourceserver.jwt.issuer-uri=${KEYCLOAK_AUTH_SERVER_URL:http://localhost:8180}/realms/dalab-realm
echo spring.security.oauth2.resourceserver.jwt.jwk-set-uri=${KEYCLOAK_AUTH_SERVER_URL:http://localhost:8180}/realms/dalab-realm/protocol/openid-connect/certs
echo.
echo # Redis Configuration
echo spring.data.redis.host=${REDIS_HOST:localhost}
echo spring.data.redis.port=${REDIS_PORT:6379}
echo spring.data.redis.password=${REDIS_PASS:}
echo spring.data.redis.timeout=2000ms
echo.
echo # Management/Actuator Configuration
echo management.endpoints.web.exposure.include=health,info,metrics,prometheus
echo management.endpoint.health.show-details=when-authorized
echo management.metrics.export.prometheus.enabled=true
echo management.endpoint.health.probes.enabled=true
echo.
echo # Logging Configuration
echo logging.level.com.dalab=${LOG_LEVEL:INFO}
echo logging.level.org.springframework.kafka=INFO
echo logging.level.org.springframework.security=INFO
echo logging.level.org.hibernate.SQL=${SQL_LOG_LEVEL:WARN}
echo logging.pattern.console=%%d{HH:mm:ss.SSS} [%%thread] %%-5level [%%logger{36}] - %%msg%%n
echo.
echo # DALab Specific Configuration
echo dalab.service.name=Da-catalog Service
echo dalab.service.version=1.0.0
echo dalab.service.description=Da-catalog microservice for DALab platform
echo.
echo # Common entities database connection ^(for da-protos entities^)
echo dalab.common-db.url=jdbc:postgresql://${DB_HOST:localhost}:${DB_PORT:5432}/dalab_common
echo dalab.common-db.username=${DB_USER:dalab}
echo dalab.common-db.password=${DB_PASS:dalab}
echo.
echo # Kafka topics
echo dalab.kafka.topics.asset-changes=dalab.assets.changes
echo dalab.kafka.topics.asset-discovered=dalab.assets.discovered
echo dalab.kafka.topics.asset-labeled=dalab.assets.labeled
echo dalab.kafka.topics.policy-evaluations=dalab.policies.evaluations
echo.
echo # CORS Configuration
echo dalab.security.allowed-origins=${CORS_ORIGINS:http://localhost:3000,http://localhost:4200}
echo.
echo # JWT Claims Configuration
echo dalab.security.jwt.claims.user-id=sub
echo dalab.security.jwt.claims.username=preferred_username
echo dalab.security.jwt.claims.roles=realm_access.roles
echo.
echo # Profile specific overrides
echo spring.profiles.active=${SPRING_PROFILES_ACTIVE:dev}
) > "%PROJECT_ROOT%\da-catalog\src\main\resources\application.properties"

echo [SUCCESS] Updated da-catalog application.properties

REM Fix 2: Update da-discovery application.properties (if it doesn't exist)
if not exist "%PROJECT_ROOT%\da-discovery\src\main\resources\application.properties" (
    echo [INFO] Creating da-discovery application.properties...
    mkdir "%PROJECT_ROOT%\da-discovery\src\main\resources" 2>nul
    (
    echo # DALab Da-discovery Service Configuration
    echo # Standardized configuration for Docker and local development
    echo.
    echo spring.application.name=da-discovery
    echo.
    echo # Server Configuration
    echo server.port=8080
    echo server.servlet.context-path=/api/v1/discovery
    echo.
    echo # Database Configuration - using infrastructure PostgreSQL
    echo spring.datasource.url=jdbc:postgresql://${DB_HOST:localhost}:${DB_PORT:5432}/da_discovery
    echo spring.datasource.username=${DB_USER:da_discovery_user}
    echo spring.datasource.password=${DB_PASS:da_discovery_pass}
    echo spring.datasource.driver-class-name=org.postgresql.Driver
    echo.
    echo # JPA Configuration
    echo spring.jpa.hibernate.ddl-auto=${JPA_DDL_AUTO:update}
    echo spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect
    echo spring.jpa.properties.hibernate.default_schema=da_discovery_schema
    echo spring.jpa.properties.hibernate.jdbc.time_zone=UTC
    echo spring.jpa.show-sql=${JPA_SHOW_SQL:false}
    echo.
    echo # Kafka Configuration
    echo spring.kafka.bootstrap-servers=${KAFKA_BOOTSTRAP_SERVERS:localhost:9092}
    echo spring.kafka.consumer.group-id=${spring.application.name}
    echo.
    echo # Security Configuration
    echo spring.security.oauth2.resourceserver.jwt.issuer-uri=${KEYCLOAK_AUTH_SERVER_URL:http://localhost:8180}/realms/dalab-realm
    echo.
    echo # Management Configuration
    echo management.endpoints.web.exposure.include=health,info,metrics,prometheus
    echo management.endpoint.health.show-details=when-authorized
    echo.
    echo # Profile specific overrides
    echo spring.profiles.active=${SPRING_PROFILES_ACTIVE:dev}
    ) > "%PROJECT_ROOT%\da-discovery\src\main\resources\application.properties"
    echo [SUCCESS] Created da-discovery application.properties
)

REM Fix 3: Create Docker Compose microservices file
echo [INFO] Creating Docker Compose microservices configuration...
(
echo version: '3.8'
echo.
echo # DALab Microservices Docker Compose Configuration
echo # This file contains the microservices definitions to be used with docker-compose
echo.
echo services:
echo.
echo   # Discovery Service
echo   da-discovery:
echo     image: dalab/da-discovery:latest
echo     container_name: dalab-da-discovery
echo     ports:
echo       - "8080:8080"
echo     environment:
echo       - SPRING_PROFILES_ACTIVE=dev
echo       - DB_HOST=postgresql
echo       - DB_PORT=5432
echo       - DB_USER=da_discovery_user
echo       - DB_PASS=da_discovery_pass
echo       - KAFKA_BOOTSTRAP_SERVERS=kafka:29092
echo       - KEYCLOAK_AUTH_SERVER_URL=http://keycloak:8080
echo       - REDIS_HOST=redis
echo       - REDIS_PORT=6379
echo     depends_on:
echo       - postgresql
echo       - kafka
echo       - redis
echo     networks:
echo       - dalab-network
echo     restart: unless-stopped
echo.
echo   # Catalog Service  
echo   da-catalog:
echo     image: dalab/da-catalog:latest
echo     container_name: dalab-da-catalog
echo     ports:
echo       - "8081:8081"
echo     environment:
echo       - SPRING_PROFILES_ACTIVE=dev
echo       - SERVER_PORT=8081
echo       - DB_HOST=postgresql
echo       - DB_PORT=5432
echo       - DB_USER=da_catalog_user
echo       - DB_PASS=da_catalog_pass
echo       - KAFKA_BOOTSTRAP_SERVERS=kafka:29092
echo       - KEYCLOAK_AUTH_SERVER_URL=http://keycloak:8080
echo       - REDIS_HOST=redis
echo       - REDIS_PORT=6379
echo     depends_on:
echo       - postgresql
echo       - kafka
echo       - redis
echo     networks:
echo       - dalab-network
echo     restart: unless-stopped
echo.
echo networks:
echo   dalab-network:
echo     external: true
) > "%PROJECT_ROOT%\deployment\environments\dev\docker-compose.microservices.yml"

echo [SUCCESS] Created microservices Docker Compose configuration

REM Fix 4: Create unified startup script
echo [INFO] Creating unified startup script...
(
echo @echo off
echo REM DALab Unified Startup Script ^(Windows^)
echo REM Starts infrastructure and microservices in the correct order
echo.
echo setlocal enabledelayedexpansion
echo.
echo set SCRIPT_DIR=%%~dp0
echo set PROJECT_ROOT=%%SCRIPT_DIR%%\..\..\..
echo set DEV_ENV_DIR=%%PROJECT_ROOT%%\deployment\environments\dev
echo.
echo echo [INFO] Starting DALab Development Environment
echo echo.
echo.
echo REM Check if Docker is running
echo docker info ^>nul 2^>^&1
echo if errorlevel 1 ^(
echo     echo [ERROR] Docker is not running. Please start Docker and try again.
echo     exit /b 1
echo ^)
echo echo [SUCCESS] Docker is running
echo.
echo REM Start infrastructure services
echo echo [INFO] Starting infrastructure services...
echo cd /d "%%DEV_ENV_DIR%%"
echo.
echo REM Create network if it doesn't exist
echo docker network create dalab-network 2^>nul
echo.
echo REM Start infrastructure services
echo docker-compose up -d postgresql keycloak zookeeper kafka kafka-ui redis kafka-init
echo.
echo REM Wait for services to be ready
echo echo [INFO] Waiting for infrastructure services to be ready...
echo timeout /t 30 /nobreak ^>nul
echo.
echo echo [SUCCESS] Infrastructure services started
echo.
echo REM Show service URLs
echo echo [INFO] Service URLs:
echo echo   Kafka UI:           http://localhost:8090
echo echo   Keycloak:           http://localhost:8180
echo echo   Discovery:          http://localhost:8080
echo echo   Catalog:            http://localhost:8081
echo echo   Frontend UI:        http://localhost:3000
echo.
echo echo [INFO] To start microservices, run:
echo echo   docker-compose -f docker-compose.microservices.yml up -d
) > "%PROJECT_ROOT%\deployment\scripts\start-all-unified.bat"

echo [SUCCESS] Created unified startup script

REM Fix 5: Create diagnostic script
echo [INFO] Creating diagnostic script...
(
echo @echo off
echo REM DALab Startup Issues Diagnostic Script ^(Windows^)
echo REM This script helps identify common startup problems
echo.
echo setlocal enabledelayedexpansion
echo.
echo echo [DIAG] DALab Startup Issues Diagnostic Report
echo echo ========================================
echo echo.
echo.
echo REM Check Docker
echo echo [DIAG] Checking Docker...
echo docker info ^>nul 2^>^&1
echo if errorlevel 1 ^(
echo     echo [ERROR] Docker is not running
echo ^) else ^(
echo     echo [OK] Docker is installed and running
echo ^)
echo echo.
echo.
echo REM Check ports
echo echo [DIAG] Checking port availability...
echo netstat -an ^| findstr ":5432 " ^>nul 2^>^&1
echo if not errorlevel 1 echo [WARN] Port 5432 ^(PostgreSQL^) is in use
echo netstat -an ^| findstr ":8180 " ^>nul 2^>^&1
echo if not errorlevel 1 echo [WARN] Port 8180 ^(Keycloak^) is in use
echo netstat -an ^| findstr ":9092 " ^>nul 2^>^&1
echo if not errorlevel 1 echo [WARN] Port 9092 ^(Kafka^) is in use
echo netstat -an ^| findstr ":6379 " ^>nul 2^>^&1
echo if not errorlevel 1 echo [WARN] Port 6379 ^(Redis^) is in use
echo echo.
echo.
echo REM Check JAR files
echo echo [DIAG] Checking JAR files...
echo if exist "%%~dp0\..\..\da-discovery\build\libs\da-discovery.jar" ^(
echo     echo [OK] da-discovery.jar exists
echo ^) else ^(
echo     echo [WARN] da-discovery.jar missing
echo ^)
echo if exist "%%~dp0\..\..\da-catalog\build\libs\da-catalog.jar" ^(
echo     echo [OK] da-catalog.jar exists
echo ^) else ^(
echo     echo [WARN] da-catalog.jar missing
echo ^)
echo echo.
echo.
echo REM Check Dockerfiles
echo echo [DIAG] Checking Dockerfiles...
echo if exist "%%~dp0\..\..\da-discovery\src\main\docker\Dockerfile" ^(
echo     echo [OK] da-discovery Dockerfile exists
echo ^) else ^(
echo     echo [ERROR] da-discovery Dockerfile missing
echo ^)
echo if exist "%%~dp0\..\..\da-catalog\src\main\docker\Dockerfile" ^(
echo     echo [OK] da-catalog Dockerfile exists
echo ^) else ^(
echo     echo [ERROR] da-catalog Dockerfile missing
echo ^)
echo echo.
echo.
echo REM Check infrastructure services
echo echo [DIAG] Checking infrastructure services...
echo docker ps --filter "name=dalab-postgresql" --filter "status=running" --quiet ^| findstr . ^>nul 2^>^&1
echo if not errorlevel 1 ^(
echo     echo [OK] postgresql is running
echo ^) else ^(
echo     echo [ERROR] postgresql is not running
echo ^)
echo docker ps --filter "name=dalab-keycloak" --filter "status=running" --quiet ^| findstr . ^>nul 2^>^&1
echo if not errorlevel 1 ^(
echo     echo [OK] keycloak is running
echo ^) else ^(
echo     echo [ERROR] keycloak is not running
echo ^)
echo docker ps --filter "name=dalab-kafka" --filter "status=running" --quiet ^| findstr . ^>nul 2^>^&1
echo if not errorlevel 1 ^(
echo     echo [OK] kafka is running
echo ^) else ^(
echo     echo [ERROR] kafka is not running
echo ^)
echo docker ps --filter "name=dalab-redis" --filter "status=running" --quiet ^| findstr . ^>nul 2^>^&1
echo if not errorlevel 1 ^(
echo     echo [OK] redis is running
echo ^) else ^(
echo     echo [ERROR] redis is not running
echo ^)
echo echo.
echo.
echo echo [DIAG] Diagnostic complete. See above for any issues found.
) > "%PROJECT_ROOT%\deployment\scripts\diagnose-startup-issues.bat"

echo [SUCCESS] Created diagnostic script

echo.
echo [SUCCESS] All fixes applied successfully!
echo.
echo Next steps:
echo 1. Run the diagnostic script: deployment\scripts\diagnose-startup-issues.bat
echo 2. Start services: deployment\scripts\start-all-unified.bat
echo 3. Check Docker Compose status in deployment\environments\dev
echo.
echo Press any key to continue...
pause >nul 