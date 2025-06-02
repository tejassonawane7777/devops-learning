@echo off
REM DALab Complete Container Environment Startup Script (Windows)
REM Starts ALL DALab services as Docker containers including UI

setlocal EnableDelayedExpansion

echo ================================================
echo    DALab Complete Container Environment
echo    Starting ALL services as Docker containers
echo ================================================

REM Configuration
set "SCRIPT_DIR=%~dp0"
set "PROJECT_ROOT=%SCRIPT_DIR%..\..\"
set "UI_DOCKER_DIR=%PROJECT_ROOT%new-ui\src\main\docker"
set "LOG_DIR=%PROJECT_ROOT%deployment\logs\dev"

REM Create log directory
if not exist "%LOG_DIR%" mkdir "%LOG_DIR%"

REM Check prerequisites
echo.
echo [STEP 1/6] Checking prerequisites...
docker --version >nul 2>&1
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Docker is not installed or not running!
    echo Please install Docker Desktop and ensure it's running.
    pause
    exit /b 1
)

docker-compose --version >nul 2>&1
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Docker Compose is not installed!
    pause
    exit /b 1
)

echo ✅ Docker and Docker Compose are available

REM Build all microservices
echo.
echo [STEP 2/6] Building all microservices...
cd /d "%PROJECT_ROOT%"

if exist "deployment\scripts\build-all.bat" (
    call deployment\scripts\build-all.bat
) else (
    echo Building with Gradle...
    gradlew.bat build -x test
)

if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Failed to build microservices!
    pause
    exit /b 1
)

echo ✅ All microservices built successfully

REM Build UI
echo.
echo [STEP 3/6] Building UI application...
cd /d "%PROJECT_ROOT%new-ui\frontend"

if not exist "node_modules" (
    echo Installing UI dependencies...
    npm install
    if %ERRORLEVEL% NEQ 0 (
        echo ERROR: Failed to install UI dependencies!
        pause
        exit /b 1
    )
)

echo Building UI for production...
npm run build
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Failed to build UI!
    pause
    exit /b 1
)

echo ✅ UI built successfully

REM Create complete docker-compose file
echo.
echo [STEP 4/6] Creating complete docker-compose configuration...
cd /d "%UI_DOCKER_DIR%"

REM Create the complete docker-compose.yml file
(
echo version: '3.8'
echo.
echo # DALab Complete Container Environment
echo # All infrastructure + all microservices + UI as containers
echo.
echo services:
echo   # Infrastructure Services
echo   postgresql:
echo     image: postgres:15.1
echo     container_name: dalab-postgresql-complete
echo     volumes:
echo       - postgresql-data:/var/lib/postgresql/data
echo       - ../../../../docker/init-scripts:/docker-entrypoint-initdb.d
echo     environment:
echo       - POSTGRES_USER=dalab
echo       - POSTGRES_PASSWORD=dalab
echo       - POSTGRES_DB=dalab
echo       - POSTGRES_MULTIPLE_DATABASES=dalab_common,da_discovery,da_catalog,da_policyengine,da_reporting,da_autolabel,da_autoarchival,da_autodelete,da_autocompliance,da_admin
echo     ports:
echo       - "5432:5432"
echo     healthcheck:
echo       test: ["CMD-SHELL", "pg_isready -U dalab -d dalab"]
echo       interval: 10s
echo       timeout: 5s
echo       retries: 5
echo     restart: unless-stopped
echo     networks:
echo       - dalab-complete
echo.
echo   keycloak:
echo     image: quay.io/keycloak/keycloak:23.0.1
echo     container_name: dalab-keycloak-complete
echo     command: 'start-dev --import-realm'
echo     volumes:
echo       - keycloak_data:/opt/keycloak/data
echo       - ./keycloak-import:/opt/keycloak/data/import
echo       - ./keycloak-health-check.sh:/opt/keycloak/health-check.sh
echo       - ../../../../docker/keycloak/realm-config:/opt/keycloak/data/import-main
echo     environment:
echo       KC_DB: dev-file
echo       KEYCLOAK_ADMIN: admin
echo       KEYCLOAK_ADMIN_PASSWORD: admin123
echo       KC_FEATURES: scripts
echo       KC_HTTP_PORT: 8080
echo       KC_HTTPS_PORT: 8443
echo       KC_HEALTH_ENABLED: true
echo       KC_HOSTNAME_STRICT: false
echo       KC_HOSTNAME_STRICT_HTTPS: false
echo     ports:
echo       - "8180:8080"
echo       - "8443:8443"
echo     depends_on:
echo       - postgresql
echo     restart: unless-stopped
echo     networks:
echo       - dalab-complete
echo.
echo   kafka:
echo     image: confluentinc/cp-kafka:7.5.3
echo     container_name: dalab-kafka-complete
echo     depends_on:
echo       - zookeeper
echo     ports:
echo       - "9092:9092"
echo     environment:
echo       KAFKA_BROKER_ID: 1
echo       KAFKA_ZOOKEEPER_CONNECT: zookeeper:2181
echo       KAFKA_ADVERTISED_LISTENERS: PLAINTEXT://kafka:29092,PLAINTEXT_HOST://localhost:9092
echo       KAFKA_LISTENER_SECURITY_PROTOCOL_MAP: PLAINTEXT:PLAINTEXT,PLAINTEXT_HOST:PLAINTEXT
echo       KAFKA_INTER_BROKER_LISTENER_NAME: PLAINTEXT
echo       KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR: 1
echo       KAFKA_AUTO_CREATE_TOPICS_ENABLE: "true"
echo     volumes:
echo       - kafka-data:/var/lib/kafka/data
echo     restart: unless-stopped
echo     networks:
echo       - dalab-complete
echo.
echo   zookeeper:
echo     image: confluentinc/cp-zookeeper:7.5.3
echo     container_name: dalab-zookeeper-complete
echo     environment:
echo       ZOOKEEPER_CLIENT_PORT: 2181
echo       ZOOKEEPER_TICK_TIME: 2000
echo     ports:
echo       - "2181:2181"
echo     volumes:
echo       - zookeeper-data:/var/lib/zookeeper/data
echo     restart: unless-stopped
echo     networks:
echo       - dalab-complete
echo.
echo   redis:
echo     image: redis:7.2-alpine
echo     container_name: dalab-redis-complete
echo     ports:
echo       - "6379:6379"
echo     command: redis-server --appendonly yes
echo     volumes:
echo       - redis-data:/data
echo     restart: unless-stopped
echo     networks:
echo       - dalab-complete
echo.
echo   # Microservices ^(as containers^)
echo   da-discovery:
echo     build:
echo       context: ../../../../da-discovery
echo       dockerfile: Dockerfile
echo     container_name: dalab-da-discovery
echo     environment:
echo       - SPRING_PROFILES_ACTIVE=docker
echo       - SPRING_DATASOURCE_URL=jdbc:postgresql://postgresql:5432/da_discovery
echo       - SPRING_DATASOURCE_USERNAME=da_discovery_user
echo       - SPRING_DATASOURCE_PASSWORD=da_discovery_pass
echo       - KEYCLOAK_AUTH_SERVER_URL=http://keycloak:8080
echo       - KAFKA_BOOTSTRAP_SERVERS=kafka:29092
echo       - REDIS_HOST=redis
echo     ports:
echo       - "8081:8080"
echo     depends_on:
echo       - postgresql
echo       - keycloak
echo       - kafka
echo       - redis
echo     restart: unless-stopped
echo     networks:
echo       - dalab-complete
echo.
echo   da-catalog:
echo     build:
echo       context: ../../../../da-catalog
echo       dockerfile: Dockerfile
echo     container_name: dalab-da-catalog
echo     environment:
echo       - SPRING_PROFILES_ACTIVE=docker
echo       - SPRING_DATASOURCE_URL=jdbc:postgresql://postgresql:5432/da_catalog
echo       - SPRING_DATASOURCE_USERNAME=da_catalog_user
echo       - SPRING_DATASOURCE_PASSWORD=da_catalog_pass
echo       - KEYCLOAK_AUTH_SERVER_URL=http://keycloak:8080
echo       - KAFKA_BOOTSTRAP_SERVERS=kafka:29092
echo       - REDIS_HOST=redis
echo     ports:
echo       - "8082:8080"
echo     depends_on:
echo       - postgresql
echo       - keycloak
echo       - kafka
echo       - redis
echo     restart: unless-stopped
echo     networks:
echo       - dalab-complete
echo.
echo   da-policyengine:
echo     build:
echo       context: ../../../../da-policyengine
echo       dockerfile: Dockerfile
echo     container_name: dalab-da-policyengine
echo     environment:
echo       - SPRING_PROFILES_ACTIVE=docker
echo       - SPRING_DATASOURCE_URL=jdbc:postgresql://postgresql:5432/da_policyengine
echo       - SPRING_DATASOURCE_USERNAME=da_policyengine_user
echo       - SPRING_DATASOURCE_PASSWORD=da_policyengine_pass
echo       - KEYCLOAK_AUTH_SERVER_URL=http://keycloak:8080
echo       - KAFKA_BOOTSTRAP_SERVERS=kafka:29092
echo       - REDIS_HOST=redis
echo     ports:
echo       - "8083:8080"
echo     depends_on:
echo       - postgresql
echo       - keycloak
echo       - kafka
echo       - redis
echo     restart: unless-stopped
echo     networks:
echo       - dalab-complete
echo.
echo   da-reporting:
echo     build:
echo       context: ../../../../da-reporting
echo       dockerfile: Dockerfile
echo     container_name: dalab-da-reporting
echo     environment:
echo       - SPRING_PROFILES_ACTIVE=docker
echo       - SPRING_DATASOURCE_URL=jdbc:postgresql://postgresql:5432/da_reporting
echo       - SPRING_DATASOURCE_USERNAME=da_reporting_user
echo       - SPRING_DATASOURCE_PASSWORD=da_reporting_pass
echo       - KEYCLOAK_AUTH_SERVER_URL=http://keycloak:8080
echo       - KAFKA_BOOTSTRAP_SERVERS=kafka:29092
echo       - REDIS_HOST=redis
echo     ports:
echo       - "8084:8080"
echo     depends_on:
echo       - postgresql
echo       - keycloak
echo       - kafka
echo       - redis
echo     restart: unless-stopped
echo     networks:
echo       - dalab-complete
echo.
echo   da-autolabel:
echo     build:
echo       context: ../../../../da-autolabel
echo       dockerfile: Dockerfile
echo     container_name: dalab-da-autolabel
echo     environment:
echo       - SPRING_PROFILES_ACTIVE=docker
echo       - SPRING_DATASOURCE_URL=jdbc:postgresql://postgresql:5432/da_autolabel
echo       - SPRING_DATASOURCE_USERNAME=da_autolabel_user
echo       - SPRING_DATASOURCE_PASSWORD=da_autolabel_pass
echo       - KEYCLOAK_AUTH_SERVER_URL=http://keycloak:8080
echo       - KAFKA_BOOTSTRAP_SERVERS=kafka:29092
echo       - REDIS_HOST=redis
echo     ports:
echo       - "8085:8080"
echo     depends_on:
echo       - postgresql
echo       - keycloak
echo       - kafka
echo       - redis
echo     restart: unless-stopped
echo     networks:
echo       - dalab-complete
echo.
echo   da-autoarchival:
echo     build:
echo       context: ../../../../da-autoarchival
echo       dockerfile: Dockerfile
echo     container_name: dalab-da-autoarchival
echo     environment:
echo       - SPRING_PROFILES_ACTIVE=docker
echo       - SPRING_DATASOURCE_URL=jdbc:postgresql://postgresql:5432/da_autoarchival
echo       - SPRING_DATASOURCE_USERNAME=da_autoarchival_user
echo       - SPRING_DATASOURCE_PASSWORD=da_autoarchival_pass
echo       - KEYCLOAK_AUTH_SERVER_URL=http://keycloak:8080
echo       - KAFKA_BOOTSTRAP_SERVERS=kafka:29092
echo       - REDIS_HOST=redis
echo     ports:
echo       - "8086:8080"
echo     depends_on:
echo       - postgresql
echo       - keycloak
echo       - kafka
echo       - redis
echo     restart: unless-stopped
echo     networks:
echo       - dalab-complete
echo.
echo   da-autodelete:
echo     build:
echo       context: ../../../../da-autodelete
echo       dockerfile: Dockerfile
echo     container_name: dalab-da-autodelete
echo     environment:
echo       - SPRING_PROFILES_ACTIVE=docker
echo       - SPRING_DATASOURCE_URL=jdbc:postgresql://postgresql:5432/da_autodelete
echo       - SPRING_DATASOURCE_USERNAME=da_autodelete_user
echo       - SPRING_DATASOURCE_PASSWORD=da_autodelete_pass
echo       - KEYCLOAK_AUTH_SERVER_URL=http://keycloak:8080
echo       - KAFKA_BOOTSTRAP_SERVERS=kafka:29092
echo       - REDIS_HOST=redis
echo     ports:
echo       - "8087:8080"
echo     depends_on:
echo       - postgresql
echo       - keycloak
echo       - kafka
echo       - redis
echo     restart: unless-stopped
echo     networks:
echo       - dalab-complete
echo.
echo   da-autocompliance:
echo     build:
echo       context: ../../../../da-autocompliance
echo       dockerfile: Dockerfile
echo     container_name: dalab-da-autocompliance
echo     environment:
echo       - SPRING_PROFILES_ACTIVE=docker
echo       - SPRING_DATASOURCE_URL=jdbc:postgresql://postgresql:5432/da_autocompliance
echo       - SPRING_DATASOURCE_USERNAME=da_autocompliance_user
echo       - SPRING_DATASOURCE_PASSWORD=da_autocompliance_pass
echo       - KEYCLOAK_AUTH_SERVER_URL=http://keycloak:8080
echo       - KAFKA_BOOTSTRAP_SERVERS=kafka:29092
echo       - REDIS_HOST=redis
echo     ports:
echo       - "8088:8080"
echo     depends_on:
echo       - postgresql
echo       - keycloak
echo       - kafka
echo       - redis
echo     restart: unless-stopped
echo     networks:
echo       - dalab-complete
echo.
echo   da-admin-service:
echo     build:
echo       context: ../../../../da-admin-service
echo       dockerfile: Dockerfile
echo     container_name: dalab-da-admin-service
echo     environment:
echo       - SPRING_PROFILES_ACTIVE=docker
echo       - SPRING_DATASOURCE_URL=jdbc:postgresql://postgresql:5432/da_admin
echo       - SPRING_DATASOURCE_USERNAME=da_admin_user
echo       - SPRING_DATASOURCE_PASSWORD=da_admin_pass
echo       - KEYCLOAK_AUTH_SERVER_URL=http://keycloak:8080
echo       - KAFKA_BOOTSTRAP_SERVERS=kafka:29092
echo       - REDIS_HOST=redis
echo     ports:
echo       - "8089:8080"
echo     depends_on:
echo       - postgresql
echo       - keycloak
echo       - kafka
echo       - redis
echo     restart: unless-stopped
echo     networks:
echo       - dalab-complete
echo.
echo   # UI Frontend ^(as container^)
echo   dalab-ui:
echo     build:
echo       context: ../../../../new-ui/frontend
echo       dockerfile: Dockerfile.prod
echo     container_name: dalab-ui-frontend
echo     environment:
echo       - REACT_APP_KEYCLOAK_URL=http://localhost:8180
echo       - REACT_APP_API_BASE_URL=http://localhost
echo     ports:
echo       - "3000:80"
echo     depends_on:
echo       - keycloak
echo       - da-discovery
echo       - da-catalog
echo       - da-policyengine
echo       - da-reporting
echo       - da-autolabel
echo       - da-autoarchival
echo       - da-autodelete
echo       - da-autocompliance
echo       - da-admin-service
echo     restart: unless-stopped
echo     networks:
echo       - dalab-complete
echo.
echo   # Monitoring
echo   kafka-ui:
echo     image: provectuslabs/kafka-ui:latest
echo     container_name: dalab-kafka-ui-complete
echo     depends_on:
echo       - kafka
echo     ports:
echo       - "8080:8080"
echo     environment:
echo       KAFKA_CLUSTERS_0_NAME: dalab-complete
echo       KAFKA_CLUSTERS_0_BOOTSTRAPSERVERS: kafka:29092
echo       KAFKA_CLUSTERS_0_ZOOKEEPER: zookeeper:2181
echo     restart: unless-stopped
echo     networks:
echo       - dalab-complete
echo.
echo networks:
echo   dalab-complete:
echo     driver: bridge
echo.
echo volumes:
echo   postgresql-data:
echo     driver: local
echo   kafka-data:
echo     driver: local
echo   redis-data:
echo     driver: local
echo   zookeeper-data:
echo     driver: local
echo   keycloak_data:
echo     driver: local
) > docker-compose.complete.yml

echo ✅ Complete docker-compose configuration created

REM Stop any existing containers
echo.
echo [STEP 5/6] Stopping existing containers...
docker-compose -f docker-compose.complete.yml down >nul 2>&1

REM Start everything
echo [STEP 6/6] Starting complete DALab environment...
echo This may take several minutes as Docker images are built and containers started...

echo.
echo Starting infrastructure services...
docker-compose -f docker-compose.complete.yml up -d postgresql keycloak kafka zookeeper redis

echo.
echo Waiting for infrastructure to be ready...
timeout /t 30 /nobreak >nul

echo.
echo Starting all microservices...
docker-compose -f docker-compose.complete.yml up -d da-discovery da-catalog da-policyengine da-reporting da-autolabel da-autoarchival da-autodelete da-autocompliance da-admin-service

echo.
echo Waiting for microservices to be ready...
timeout /t 45 /nobreak >nul

echo.
echo Starting UI and monitoring...
docker-compose -f docker-compose.complete.yml up -d dalab-ui kafka-ui

echo.
echo Final startup wait...
timeout /t 15 /nobreak >nul

REM Display service status
echo.
echo ================================================
echo    Complete DALab Environment Status
echo ================================================
docker-compose -f docker-compose.complete.yml ps

echo.
echo ================================================
echo    ✅ Complete DALab Environment Started!
echo ================================================
echo.
echo 🌐 Access URLs:
echo   🎯 DALab Application:  http://localhost:3000
echo   🔐 Keycloak Admin:     http://localhost:8180 ^(admin/admin123^)
echo   📊 Kafka UI:           http://localhost:8080
echo.
echo 🔧 Microservice APIs:
echo   Discovery:      http://localhost:8081
echo   Catalog:        http://localhost:8082
echo   Policy Engine:  http://localhost:8083
echo   Reporting:      http://localhost:8084
echo   AutoLabel:      http://localhost:8085
echo   AutoArchival:   http://localhost:8086
echo   AutoDelete:     http://localhost:8087
echo   AutoCompliance: http://localhost:8088
echo   Admin Service:  http://localhost:8089
echo.
echo 🔑 Test Users:
echo   admin / admin ^(ADMIN^)
echo   policy.manager / password ^(POLICY_MANAGER^)
echo   data.steward / password ^(DATA_STEWARD^)
echo   data.engineer / password ^(DATA_ENGINEER^)
echo   user / password ^(USER^)
echo.
echo 🎉 Ready to use! Access the application at http://localhost:3000
echo.
echo Additional Commands:
echo   Stop all:    docker-compose -f docker-compose.complete.yml down
echo   View logs:   docker-compose -f docker-compose.complete.yml logs [service-name]
echo   Restart:     docker-compose -f docker-compose.complete.yml restart [service-name]
echo.
pause 
 
 
 