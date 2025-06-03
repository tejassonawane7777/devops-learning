@echo off
setlocal

set SERVICE=%1
set TECHNIQUE=%2
if "%TECHNIQUE%"=="" set TECHNIQUE=layered

if "%SERVICE%"=="" (
    echo Usage: %0 <service> [technique]
    echo Techniques: layered, alpine-jlink, native
    exit /b 1
)

set PROJECT_ROOT=%~dp0..\..
set SERVICE_PATH=%PROJECT_ROOT%\%SERVICE%

if "%TECHNIQUE%"=="layered" (
    echo 🔥 Building %SERVICE% with layered optimization...
    docker build -f "%SERVICE_PATH%\src\main\docker\Dockerfile.layered" -t "dalab/%SERVICE%:ultra-layered" "%SERVICE_PATH%"
) else if "%TECHNIQUE%"=="alpine-jlink" (
    echo 🔥 Building %SERVICE% with Alpine+jlink optimization...
    docker build -f "%SERVICE_PATH%\src\main\docker\Dockerfile.alpine-jlink" -t "dalab/%SERVICE%:ultra-alpine" "%SERVICE_PATH%"
) else if "%TECHNIQUE%"=="native" (
    echo 🔥 Building %SERVICE% with GraalVM native...
    docker build -f "%SERVICE_PATH%\src\main\docker\Dockerfile.native" -t "dalab/%SERVICE%:ultra-native" "%SERVICE_PATH%"
) else (
    echo ❌ Unknown technique: %TECHNIQUE%
    exit /b 1
)

echo 📊 Size comparison:
docker images | findstr "dalab/%SERVICE%"
