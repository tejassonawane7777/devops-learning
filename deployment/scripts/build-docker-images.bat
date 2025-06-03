@echo off
setlocal enabledelayedexpansion

REM DALab Docker Image Build Script (Windows)
REM Builds Docker images for all microservices using their standardized Dockerfiles
REM This script harmonizes the deployment module with individual microservice Docker configurations

REM Configuration
set PROJECT_ROOT=%~dp0..\..
set BUILD_LOG_DIR=%PROJECT_ROOT%\deployment\logs\docker-build
if "%VERSION%"=="" set VERSION=latest
if "%REGISTRY%"=="" set REGISTRY=dalab

REM Service definitions
set SERVICES=da-discovery da-catalog da-policyengine da-reporting da-autolabel da-autoarchival da-autodelete da-autocompliance da-admin-service new-ui

REM Colors for output
set RED=[91m
set GREEN=[92m
set YELLOW=[93m
set BLUE=[94m
set NC=[0m

REM Create log directory
if not exist "%BUILD_LOG_DIR%" mkdir "%BUILD_LOG_DIR%"

echo %BLUE%[%date% %time%] 🐳 Starting DALab Docker Image Build Process%NC%
echo %BLUE%Project Root: %PROJECT_ROOT%%NC%
echo %BLUE%Registry: %REGISTRY%%NC%
echo %BLUE%Version: %VERSION%%NC%
echo %BLUE%Build Logs: %BUILD_LOG_DIR%%NC%
echo.

REM Handle specific service build
if not "%1"=="" (
    if not "%1"=="--push" if not "%1"=="--cleanup" if not "%1"=="--help" if not "%1"=="--parallel" (
        set SERVICES=%1
        echo %BLUE%Building specific service: %1%NC%
    )
)

REM Show help and exit if requested
if "%1"=="--help" (
    echo Usage: %0 [SERVICE_NAME] [OPTIONS]
    echo.
    echo Arguments:
    echo   SERVICE_NAME    Build specific service only
    echo.
    echo Options:
    echo   --push          Build and push images to registry
    echo   --cleanup       Clean up old/unused images
    echo   --parallel      Build services in parallel ^(Linux/macOS only^)
    echo   --help          Show this help message
    echo.
    echo Environment Variables:
    echo   VERSION         Image version tag ^(default: latest^)
    echo   REGISTRY        Docker registry prefix ^(default: dalab^)
    echo.
    echo Examples:
    echo   %0                           # Build all images
    echo   %0 new-ui                    # Build only new-ui service
    echo   set VERSION=v1.0.0 ^&^& %0 --push    # Build and push with version tag
    echo   %0 --cleanup                 # Clean up old images
    goto :end
)

REM Check prerequisites
echo %BLUE%Checking prerequisites...%NC%

docker --version >nul 2>&1
if errorlevel 1 (
    echo %RED%❌ Docker is not installed or not in PATH%NC%
    exit /b 1
)

docker info >nul 2>&1
if errorlevel 1 (
    echo %RED%❌ Docker daemon is not running%NC%
    exit /b 1
)

echo %GREEN%✅ Prerequisites check passed%NC%
echo.

REM Function to build Docker image for a service
:build_service_image
set service_name=%1
set service_path=%PROJECT_ROOT%\%service_name%
set dockerfile_path=%service_path%\src\main\docker\Dockerfile
set image_tag=%REGISTRY%/%service_name%:%VERSION%

echo %BLUE%Building %service_name%...%NC%

REM Check if Dockerfile exists
if not exist "%dockerfile_path%" (
    echo %RED%❌ Dockerfile not found at %dockerfile_path%%NC%
    exit /b 1
)

REM Check if JAR/build artifacts exist (handle different naming for new-ui)
if "%service_name%"=="new-ui" (
    REM new-ui uses different naming: dalab-ui-*.jar
    if not exist "%service_path%\build\libs\dalab-ui-*.jar" (
        echo %YELLOW%⚠️  JAR not found for new-ui, building first...%NC%
        cd /d "%service_path%"
        call gradlew build > "%BUILD_LOG_DIR%\%service_name%-jar-build.log" 2>&1
        if errorlevel 1 (
            echo %RED%❌ Failed to build JAR for %service_name%%NC%
            exit /b 1
        )
    )
) else (
    REM Other services use standard naming: service-name.jar
    set jar_path=%service_path%\build\libs\%service_name%.jar
    if not exist "!jar_path!" (
        echo %YELLOW%⚠️  JAR not found at !jar_path!, building first...%NC%
        cd /d "%service_path%"
        call gradlew bootJar > "%BUILD_LOG_DIR%\%service_name%-jar-build.log" 2>&1
        if errorlevel 1 (
            echo %RED%❌ Failed to build JAR for %service_name%%NC%
            exit /b 1
        )
    )
)

REM Build Docker image
cd /d "%service_path%"
docker build --file src\main\docker\Dockerfile --tag %image_tag% --tag %REGISTRY%/%service_name%:latest . > "%BUILD_LOG_DIR%\%service_name%-docker-build.log" 2>&1

if errorlevel 1 (
    echo %RED%❌ Failed to build %service_name% image%NC%
    exit /b 1
) else (
    echo %GREEN%✅ %service_name% image built successfully%NC%
    REM Get image size
    for /f "tokens=*" %%i in ('docker images %image_tag% --format "{{.Size}}"') do set image_size=%%i
    echo %BLUE%   📦 Image size: !image_size!%NC%
)
goto :eof

REM Main build process
echo %BLUE%🏗️  Building Docker images for all services...%NC%
echo.

set BUILD_FAILED=0
set SUCCESSFUL_BUILDS=
set FAILED_BUILDS=

for %%s in (%SERVICES%) do (
    call :build_service_image %%s
    if errorlevel 1 (
        set FAILED_BUILDS=!FAILED_BUILDS! %%s
        set BUILD_FAILED=1
    ) else (
        set SUCCESSFUL_BUILDS=!SUCCESSFUL_BUILDS! %%s
    )
    echo.
)

REM Report results
echo %BLUE%📊 Build Summary:%NC%
echo %GREEN%✅ Successful builds:%NC%
for %%s in (%SUCCESSFUL_BUILDS%) do (
    echo    - %%s
)

if %BUILD_FAILED%==1 (
    echo %RED%❌ Failed builds:%NC%
    for %%s in (%FAILED_BUILDS%) do (
        echo    - %%s
    )
    echo.
    echo %RED%❌ Build process completed with errors%NC%
    echo %BLUE%Check logs in %BUILD_LOG_DIR% for details%NC%
    exit /b 1
) else (
    echo.
    echo %GREEN%🎉 All Docker images built successfully!%NC%
    
    REM List all built images
    echo.
    echo %BLUE%📋 Built Images:%NC%
    docker images --filter "reference=%REGISTRY%/*:%VERSION%" --format "table {{.Repository}}:{{.Tag}}\t{{.Size}}\t{{.CreatedAt}}"
)

REM Handle push option
if "%1"=="--push" (
    echo.
    echo %BLUE%🚀 Pushing images to registry...%NC%
    
    for %%s in (%SERVICES%) do (
        set image_tag=%REGISTRY%/%%s:%VERSION%
        echo %BLUE%Pushing !image_tag!...%NC%
        
        docker push "!image_tag!" > "%BUILD_LOG_DIR%\%%s-push.log" 2>&1
        if errorlevel 1 (
            echo %RED%❌ Failed to push %%s%NC%
        ) else (
            echo %GREEN%✅ %%s pushed successfully%NC%
        )
    )
)

REM Handle cleanup option
if "%1"=="--cleanup" (
    echo.
    echo %BLUE%🧹 Cleaning up old images...%NC%
    docker image prune -f > "%BUILD_LOG_DIR%\cleanup.log" 2>&1
    echo %GREEN%✅ Cleanup completed%NC%
)

:end
cd /d "%PROJECT_ROOT%"
endlocal 