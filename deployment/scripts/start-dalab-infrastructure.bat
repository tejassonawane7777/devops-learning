@echo off
REM DALab Infrastructure Startup Script
REM This script starts the complete DALab development environment

echo ================================================
echo    Starting DALab Development Infrastructure
echo ================================================

echo.
echo Checking Docker...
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
    echo Please install Docker Compose.
    pause
    exit /b 1
)

echo Docker is available.

echo.
echo Starting DALab infrastructure services...
echo This may take a few minutes on first run as images are downloaded.

REM Start core services first
echo.
echo [1/3] Starting core infrastructure (PostgreSQL, Keycloak)...
docker-compose up -d postgresql keycloak

echo.
echo [2/3] Starting messaging services (Kafka, Zookeeper)...
docker-compose up -d zookeeper kafka

echo.
echo Waiting for Kafka to be ready before creating topics...
timeout /t 30 /nobreak

echo.
echo [3/3] Starting remaining services (Redis, Kafka UI, Topic Initializer)...
docker-compose up -d redis kafka-ui kafka-init

echo.
echo ================================================
echo    DALab Infrastructure Started Successfully!
echo ================================================
echo.
echo Services available at:
echo   - PostgreSQL:     localhost:5432 (user: dalab / pass: dalab)
echo   - Keycloak:       http://localhost:9080 (admin / admin)
echo   - Kafka UI:       http://localhost:8080
echo   - Redis:          localhost:6379
echo.
echo Optional monitoring (use: docker-compose --profile monitoring up -d):
echo   - Prometheus:     http://localhost:9090
echo   - Grafana:        http://localhost:3000 (admin / admin)
echo.
echo Database Information:
echo   - Common entities database: dalab_common
echo   - Service databases: da_catalog, da_policyengine, etc.
echo   - All services have their own users and permissions
echo.

echo Checking service health...
timeout /t 10 /nobreak

docker-compose ps

echo.
echo To view logs: docker-compose logs [service-name]
echo To stop all:  docker-compose down
echo To stop and remove volumes: docker-compose down -v
echo.
pause 