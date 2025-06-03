@echo off
REM DALab Unified Startup Script (Windows)
REM Starts infrastructure and microservices in the correct order

setlocal enabledelayedexpansion

set SCRIPT_DIR=%~dp0
set PROJECT_ROOT=%SCRIPT_DIR%\..\..\..
set DEV_ENV_DIR=%PROJECT_ROOT%\deployment\environments\dev

echo [INFO] Starting DALab Development Environment
echo.

REM Check if Docker is running
docker info >nul 2>&1
if errorlevel 1 (
    echo [ERROR] Docker is not running. Please start Docker and try again.
    exit /b 1
)
echo [SUCCESS] Docker is running

REM Start infrastructure services
echo [INFO] Starting infrastructure services...
cd /d "%DEV_ENV_DIR%"

REM Create network if it doesn't exist
docker network create dalab-network 2>nul

REM Start infrastructure services
docker-compose up -d postgresql keycloak zookeeper kafka kafka-ui redis kafka-init

REM Wait for services to be ready
echo [INFO] Waiting for infrastructure services to be ready...
timeout /t 30 /nobreak >nul

echo [SUCCESS] Infrastructure services started

REM Show service URLs
echo [INFO] Service URLs:
echo   Kafka UI:           http://localhost:8090
echo   Keycloak:           http://localhost:8180
echo   Discovery:          http://localhost:8080
echo   Catalog:            http://localhost:8081
echo   Frontend UI:        http://localhost:3000

echo [INFO] To start microservices, run:
echo   docker-compose -f docker-compose.microservices.yml up -d
