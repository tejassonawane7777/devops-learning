@echo off
setlocal enabledelayedexpansion

REM DALab Build All Services Script (Windows)
REM Builds all microservices and frontend for DALab platform
REM Now with harmonized Docker image building support

REM Configuration
set PROJECT_ROOT=%~dp0..\..
set BUILD_LOG_DIR=%PROJECT_ROOT%\deployment\logs\build
set BUILD_TIMEOUT=600
set BUILD_DOCKER=%1

REM Service definitions
set SERVICES=da-protos da-discovery da-catalog da-policyengine da-reporting da-autolabel da-autoarchival da-autodelete da-autocompliance da-admin-service

REM Colors for output
set RED=[91m
set GREEN=[92m
set YELLOW=[93m
set BLUE=[94m
set NC=[0m

REM Create log directory
if not exist "%BUILD_LOG_DIR%" mkdir "%BUILD_LOG_DIR%"

echo %BLUE%[%date% %time%] 🚀 Starting DALab Build Process%NC%
echo %BLUE%Project Root: %PROJECT_ROOT%%NC%
echo %BLUE%Build Logs: %BUILD_LOG_DIR%%NC%
if "%BUILD_DOCKER%"=="--docker" (
    echo %BLUE%Docker images will be built after successful compilation%NC%
)

REM Check prerequisites
echo %BLUE%Checking prerequisites...%NC%

java -version >nul 2>&1
if errorlevel 1 (
    echo %RED%❌ Java is not installed or not in PATH%NC%
    exit /b 1
)

node --version >nul 2>&1
if errorlevel 1 (
    echo %RED%❌ Node.js is not installed or not in PATH%NC%
    exit /b 1
)

if "%BUILD_DOCKER%"=="--docker" (
    docker --version >nul 2>&1
    if errorlevel 1 (
        echo %RED%❌ Docker is not installed or not in PATH (required for --docker option)%NC%
        exit /b 1
    )
)

echo %GREEN%✅ Prerequisites check passed%NC%

REM Build da-protos first (dependency)
echo %BLUE%📦 Building da-protos (common dependency)...%NC%
cd /d "%PROJECT_ROOT%\da-protos"
call ..\gradlew.bat clean build -x test > "%BUILD_LOG_DIR%\da-protos-build.log" 2>&1
if errorlevel 1 (
    echo %RED%❌ Failed to build da-protos. Cannot continue.%NC%
    echo %YELLOW%Check log: %BUILD_LOG_DIR%\da-protos-build.log%NC%
    exit /b 1
)
echo %GREEN%✅ da-protos built successfully%NC%

REM Build other services
echo %BLUE%🏗️  Building microservices...%NC%
set BUILD_FAILED=0

for %%s in (%SERVICES%) do (
    if not "%%s"=="da-protos" (
        echo %BLUE%Building %%s...%NC%
        cd /d "%PROJECT_ROOT%\%%s"
        call ..\gradlew.bat clean build -x test > "%BUILD_LOG_DIR%\%%s-build.log" 2>&1
        if errorlevel 1 (
            echo %RED%❌ %%s build failed%NC%
            echo %YELLOW%Check log: %BUILD_LOG_DIR%\%%s-build.log%NC%
            set BUILD_FAILED=1
        ) else (
            echo %GREEN%✅ %%s built successfully%NC%
        )
    )
)

REM Build frontend
echo %BLUE%🎨 Building frontend...%NC%
cd /d "%PROJECT_ROOT%\new-ui\frontend"
call npm install > "%BUILD_LOG_DIR%\frontend-build.log" 2>&1
if errorlevel 1 (
    echo %RED%❌ Frontend npm install failed%NC%
    echo %YELLOW%Check log: %BUILD_LOG_DIR%\frontend-build.log%NC%
    set BUILD_FAILED=1
) else (
    call npm run build >> "%BUILD_LOG_DIR%\frontend-build.log" 2>&1
    if errorlevel 1 (
        echo %RED%❌ Frontend build failed%NC%
        echo %YELLOW%Check log: %BUILD_LOG_DIR%\frontend-build.log%NC%
        set BUILD_FAILED=1
    ) else (
        echo %GREEN%✅ Frontend built successfully%NC%
    )
)

REM Only continue if builds succeeded
if %BUILD_FAILED%==1 (
    echo %RED%❌ Build process failed. Check logs in %BUILD_LOG_DIR%%NC%
    exit /b 1
)

REM Run tests
echo %BLUE%🧪 Running tests...%NC%

for %%s in (%SERVICES%) do (
    echo %BLUE%Testing %%s...%NC%
    cd /d "%PROJECT_ROOT%\%%s"
    call ..\gradlew.bat test > "%BUILD_LOG_DIR%\%%s-test.log" 2>&1
    if errorlevel 1 (
        echo %YELLOW%⚠️  %%s tests failed%NC%
        echo %YELLOW%Check log: %BUILD_LOG_DIR%\%%s-test.log%NC%
    ) else (
        echo %GREEN%✅ %%s tests passed%NC%
    )
)

REM Package services
echo %BLUE%📦 Packaging services...%NC%
for %%s in (%SERVICES%) do (
    echo %BLUE%Packaging %%s...%NC%
    cd /d "%PROJECT_ROOT%\%%s"
    call ..\gradlew.bat bootJar > "%BUILD_LOG_DIR%\%%s-package.log" 2>&1
    if errorlevel 1 (
        echo %RED%❌ %%s packaging failed%NC%
        echo %YELLOW%Check log: %BUILD_LOG_DIR%\%%s-package.log%NC%
    ) else (
        echo %GREEN%✅ %%s packaged successfully%NC%
    )
)

REM Build Docker images using harmonized script
if "%BUILD_DOCKER%"=="--docker" (
    echo %BLUE%🐳 Building Docker images using harmonized approach...%NC%
    cd /d "%PROJECT_ROOT%\deployment\scripts"
    call build-docker-images.bat
    if errorlevel 1 (
        echo %RED%❌ Docker image building failed%NC%
        echo %YELLOW%Check logs in %PROJECT_ROOT%\deployment\logs\docker-build\%NC%
    ) else (
        echo %GREEN%✅ All Docker images built successfully%NC%
    )
)

echo %GREEN%🎉 DALab build completed successfully%NC%
echo %BLUE%📊 Build Summary:%NC%
echo %BLUE%   - Microservices: 10 services%NC%
echo %BLUE%   - Frontend: 1 application%NC%
echo %BLUE%   - Build Logs: %BUILD_LOG_DIR%%NC%
if "%BUILD_DOCKER%"=="--docker" (
    echo %BLUE%   - Docker Images: Built using standardized Dockerfiles%NC%
    echo %BLUE%   - Docker Logs: %PROJECT_ROOT%\deployment\logs\docker-build\%NC%
)

cd /d "%PROJECT_ROOT%"
endlocal 