@echo off
REM DALab Startup Issues Diagnostic Script (Windows)
REM This script helps identify common startup problems

setlocal enabledelayedexpansion

echo [DIAG] DALab Startup Issues Diagnostic Report
echo ========================================
echo.

REM Check Docker
echo [DIAG] Checking Docker...
docker info >nul 2>&1
if errorlevel 1 (
    echo [ERROR] Docker is not running
) else (
    echo [OK] Docker is installed and running
)
echo.

REM Check ports
echo [DIAG] Checking port availability...
netstat -an | findstr ":5432 " >nul 2>&1
if not errorlevel 1 echo [WARN] Port 5432 (PostgreSQL) is in use
netstat -an | findstr ":8180 " >nul 2>&1
if not errorlevel 1 echo [WARN] Port 8180 (Keycloak) is in use
netstat -an | findstr ":9092 " >nul 2>&1
if not errorlevel 1 echo [WARN] Port 9092 (Kafka) is in use
netstat -an | findstr ":6379 " >nul 2>&1
if not errorlevel 1 echo [WARN] Port 6379 (Redis) is in use
echo.

REM Check JAR files
echo [DIAG] Checking JAR files...
if exist "%~dp0\..\..\da-discovery\build\libs\da-discovery.jar" (
    echo [OK] da-discovery.jar exists
) else (
    echo [WARN] da-discovery.jar missing
)
if exist "%~dp0\..\..\da-catalog\build\libs\da-catalog.jar" (
    echo [OK] da-catalog.jar exists
) else (
    echo [WARN] da-catalog.jar missing
)
echo.

REM Check Dockerfiles
echo [DIAG] Checking Dockerfiles...
if exist "%~dp0\..\..\da-discovery\src\main\docker\Dockerfile" (
    echo [OK] da-discovery Dockerfile exists
) else (
    echo [ERROR] da-discovery Dockerfile missing
)
if exist "%~dp0\..\..\da-catalog\src\main\docker\Dockerfile" (
    echo [OK] da-catalog Dockerfile exists
) else (
    echo [ERROR] da-catalog Dockerfile missing
)
echo.

REM Check infrastructure services
echo [DIAG] Checking infrastructure services...
docker ps --filter "name=dalab-postgresql" --filter "status=running" --quiet | findstr . >nul 2>&1
if not errorlevel 1 (
    echo [OK] postgresql is running
) else (
    echo [ERROR] postgresql is not running
)
docker ps --filter "name=dalab-keycloak" --filter "status=running" --quiet | findstr . >nul 2>&1
if not errorlevel 1 (
    echo [OK] keycloak is running
) else (
    echo [ERROR] keycloak is not running
)
docker ps --filter "name=dalab-kafka" --filter "status=running" --quiet | findstr . >nul 2>&1
if not errorlevel 1 (
    echo [OK] kafka is running
) else (
    echo [ERROR] kafka is not running
)
docker ps --filter "name=dalab-redis" --filter "status=running" --quiet | findstr . >nul 2>&1
if not errorlevel 1 (
    echo [OK] redis is running
) else (
    echo [ERROR] redis is not running
)
echo.

echo [DIAG] Diagnostic complete. See above for any issues found.
