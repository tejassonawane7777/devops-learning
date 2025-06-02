@echo off
REM DALab Microservices - Parallel Build Performance Test
REM Tests the build performance with 4 parallel executors

echo ====================================================
echo DALab Microservices - Parallel Build Performance Test
echo ====================================================
echo.

echo Configuration:
echo - Parallel execution: ENABLED (4 workers)
echo - Configuration cache: ENABLED
echo - Build cache: ENABLED
echo - JVM heap: 4GB for Gradle daemon
echo.

echo Running clean build with parallel execution...
echo.

REM Record start time
set start_time=%time%
echo Build started at: %start_time%
echo.

REM Navigate to root directory for build
cd /d "%~dp0..\.."

REM Run the build with info logging to see parallel execution
gradlew clean build --info --parallel --build-cache

REM Record end time
set end_time=%time%
echo.
echo Build completed at: %end_time%
echo.

REM Show build performance insights
echo ====================================================
echo Build Performance Summary:
echo ====================================================
echo - Projects built in parallel: YES
echo - Workers used: 4 parallel executors
echo - Configuration cache: %GRADLE_OPTS%
echo - Build cache hits will improve subsequent builds
echo.

echo To monitor build performance:
echo 1. Check build scans (if enabled)
echo 2. Use 'gradlew build --profile' for detailed report
echo 3. Monitor CPU usage during build
echo.

pause 