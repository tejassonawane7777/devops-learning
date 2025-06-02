@echo off
setlocal enabledelayedexpansion

REM DALab Build All Services Script (Windows)
REM Builds all microservices and frontend for DALab platform

REM Configuration
set PROJECT_ROOT=%~dp0..\..
set BUILD_LOG_DIR=%PROJECT_ROOT%\deployment\logs\build
set BUILD_TIMEOUT=600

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

docker --version >nul 2>&1
if errorlevel 1 (
    echo %RED%❌ Docker is not installed or not in PATH%NC%
    exit /b 1
)

REM Build da-protos first (dependency)
echo %BLUE%📦 Building da-protos (common dependency)...%NC%
cd /d "%PROJECT_ROOT%\da-protos"
call gradlew clean build -x test > "%BUILD_LOG_DIR%\da-protos-build.log" 2>&1
if errorlevel 1 (
    echo %RED%❌ Failed to build da-protos. Cannot continue.%NC%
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
        call gradlew clean build -x test > "%BUILD_LOG_DIR%\%%s-build.log" 2>&1
        if errorlevel 1 (
            echo %RED%❌ %%s build failed%NC%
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
    set BUILD_FAILED=1
) else (
    call npm run build >> "%BUILD_LOG_DIR%\frontend-build.log" 2>&1
    if errorlevel 1 (
        echo %RED%❌ Frontend build failed%NC%
        set BUILD_FAILED=1
    ) else (
        echo %GREEN%✅ Frontend built successfully%NC%
    )
)

REM Run tests if builds succeeded
if %BUILD_FAILED%==0 (
    echo %BLUE%🧪 Running tests...%NC%
    
    for %%s in (%SERVICES%) do (
        echo %BLUE%Testing %%s...%NC%
        cd /d "%PROJECT_ROOT%\%%s"
        call gradlew test > "%BUILD_LOG_DIR%\%%s-test.log" 2>&1
        if errorlevel 1 (
            echo %YELLOW%⚠️  %%s tests failed%NC%
        ) else (
            echo %GREEN%✅ %%s tests passed%NC%
        )
    )
    
    REM Package services
    echo %BLUE%📦 Packaging services...%NC%
    for %%s in (%SERVICES%) do (
        echo %BLUE%Packaging %%s...%NC%
        cd /d "%PROJECT_ROOT%\%%s"
        call gradlew bootJar > "%BUILD_LOG_DIR%\%%s-package.log" 2>&1
        if errorlevel 1 (
            echo %RED%❌ %%s packaging failed%NC%
        ) else (
            echo %GREEN%✅ %%s packaged successfully%NC%
        )
    )
    
    REM Build Docker images if requested
    if "%1"=="--docker" (
        echo %BLUE%🐳 Building Docker images...%NC%
        
        for %%s in (%SERVICES%) do (
            if exist "%PROJECT_ROOT%\%%s\Dockerfile" (
                echo %BLUE%Building Docker image for %%s...%NC%
                docker build -t dalab/%%s:latest "%PROJECT_ROOT%\%%s" > "%BUILD_LOG_DIR%\%%s-docker.log" 2>&1
                if errorlevel 1 (
                    echo %RED%❌ Docker build failed for %%s%NC%
                ) else (
                    echo %GREEN%✅ Docker image built for %%s%NC%
                )
            )
        )
        
        REM Build frontend Docker image
        if exist "%PROJECT_ROOT%\new-ui\frontend\Dockerfile" (
            echo %BLUE%Building Docker image for frontend...%NC%
            docker build -t dalab/frontend:latest "%PROJECT_ROOT%\new-ui\frontend" > "%BUILD_LOG_DIR%\frontend-docker.log" 2>&1
            if errorlevel 1 (
                echo %RED%❌ Frontend Docker build failed%NC%
            ) else (
                echo %GREEN%✅ Frontend Docker image built%NC%
            )
        )
    )
    
    echo %GREEN%🎉 DALab build completed successfully%NC%
    echo %BLUE%📊 Build Summary:%NC%
    echo %BLUE%   - Microservices: 10 services%NC%
    echo %BLUE%   - Frontend: 1 application%NC%
    echo %BLUE%   - Build Logs: %BUILD_LOG_DIR%%NC%
    
) else (
    echo %RED%❌ Build process failed. Check logs in %BUILD_LOG_DIR%%NC%
    exit /b 1
)

cd /d "%PROJECT_ROOT%"
endlocal 