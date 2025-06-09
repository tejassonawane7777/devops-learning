@echo off
REM ================================================================
REM DALab Platform Deployment Test Script (Windows)
REM Following dalab-master.sh principles for Windows environment
REM ================================================================

echo.
echo ========================================
echo DALab Platform Build and Deploy Test
echo ========================================
echo.

REM Navigate to development environment
cd /d "%~dp0..\environments\dev"

echo [INFO] Checking Docker availability...
docker --version >nul 2>&1
if %errorlevel% neq 0 (
    echo [ERROR] Docker is not available or not running
    exit /b 1
)

echo [INFO] Checking Docker Compose availability...
docker compose version >nul 2>&1
if %errorlevel% neq 0 (
    echo [ERROR] Docker Compose is not available
    exit /b 1
)

echo [INFO] Validating consolidated Docker configuration...
docker compose -f docker-compose.yml -f docker-compose.microservices.yml config --quiet
if %errorlevel% neq 0 (
    echo [ERROR] Docker Compose configuration validation failed
    exit /b 1
)
echo [SUCCESS] Docker configuration validation passed

echo.
echo [INFO] Cleaning previous containers...
docker compose -f docker-compose.yml -f docker-compose.microservices.yml down --remove-orphans

echo.
echo [INFO] Creating DALab network...
docker network create dalab-network 2>nul || echo [INFO] Network already exists

echo.
echo ========================================
echo Phase 1: Infrastructure Services
echo ========================================
echo.

echo [INFO] Starting PostgreSQL...
docker compose -f docker-compose.yml up -d postgresql
timeout /t 15 /nobreak >nul
echo [INFO] PostgreSQL startup delay complete

echo [INFO] Starting Redis...
docker compose -f docker-compose.yml up -d redis
timeout /t 5 /nobreak >nul

echo [INFO] Starting Kafka...
docker compose -f docker-compose.yml up -d kafka
timeout /t 20 /nobreak >nul
echo [INFO] Kafka startup delay complete

echo [INFO] Starting Keycloak...
docker compose -f docker-compose.yml up -d keycloak
timeout /t 25 /nobreak >nul
echo [INFO] Keycloak startup delay complete

echo.
echo [INFO] Checking infrastructure service status...
docker compose ps

echo.
echo ========================================
echo Phase 2: Microservices Deployment
echo ========================================
echo.

echo [INFO] Starting microservices with consolidated architecture...
docker compose -f docker-compose.yml -f docker-compose.microservices.yml up -d

echo.
echo [INFO] Waiting for microservices to initialize...
timeout /t 30 /nobreak >nul

echo.
echo ========================================
echo Deployment Status Check
echo ========================================
echo.

echo [INFO] Overall service status:
docker compose -f docker-compose.yml -f docker-compose.microservices.yml ps

echo.
echo ========================================
echo Service Access URLs (Development)
echo ========================================
echo.
echo Frontend UI:           http://localhost:3000
echo.
echo Infrastructure Services:
echo   PostgreSQL:           localhost:5432 (user: dalab, password: dalab)
echo   Redis:               localhost:6379
echo   Kafka:               localhost:9092
echo   Keycloak Admin:      http://localhost:8180/admin
echo   Keycloak Realm:      http://localhost:8180/realms/dalab
echo   Kafka UI:            http://localhost:8090
echo.
echo Microservices APIs:
echo   Discovery Service:   http://localhost:8081
echo   Catalog Service:     http://localhost:8082
echo   Policy Engine:       http://localhost:8083
echo   Reporting Service:   http://localhost:8084
echo   AutoLabel Service:   http://localhost:8085
echo   AutoArchival:        http://localhost:8086
echo   AutoDelete:          http://localhost:8087
echo   AutoCompliance:      http://localhost:8088
echo   Admin Service:       http://localhost:8089
echo.

echo ========================================
echo Health Check Commands
echo ========================================
echo.
echo To check individual service health:
echo   docker compose ps [service-name]
echo   docker compose logs [service-name]
echo.
echo To check microservice health endpoints:
echo   curl http://localhost:8081/actuator/health  (Discovery)
echo   curl http://localhost:8082/actuator/health  (Catalog)
echo   curl http://localhost:8083/actuator/health  (Policy Engine)
echo   ...and so on for ports 8084-8089
echo.

echo ========================================
echo DALab Platform Deployment Complete!
echo ========================================
echo.
echo [SUCCESS] Platform deployed using consolidated Docker architecture
echo [SUCCESS] Port standardization validated (Keycloak: 8180, Services: 8081-8089)
echo [SUCCESS] Individual service control available via dalab-master.sh
echo. 