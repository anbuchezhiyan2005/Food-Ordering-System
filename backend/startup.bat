set MAVEN_HOME=C:\Program Files\Maven\apache-maven-3.9.12
set PATH=%MAVEN_HOME%\bin;%PATH%

@echo off
REM Food Ordering System - Startup Script for Windows

echo.
echo ========================================
echo Food Ordering System - Startup Script
echo ========================================
echo.

REM Check if Maven is installed
where mvn >nul 2>nul
if %ERRORLEVEL% neq 0 (
    echo ERROR: Maven is not installed or not in PATH
    echo Please install Maven first
    exit /b 1
)

REM Build all modules
echo Building all modules...
call mvn clean install -DskipTests
if %ERRORLEVEL% neq 0 (
    echo ERROR: Build failed
    exit /b 1
)

echo.
echo Build successful!
echo.
echo Starting services...
echo.

REM Start services in separate terminals
start "Restaurant Service (8081)" cmd /k "cd restaurant-service && mvn spring-boot:run"
timeout /t 3 /nobreak

start "Order Service (8082)" cmd /k "cd order-service && mvn spring-boot:run"
timeout /t 3 /nobreak

start "Delivery Service (8083)" cmd /k "cd delivery-service && mvn spring-boot:run"
timeout /t 3 /nobreak

start "Notification Service (8084)" cmd /k "cd notification-service && mvn spring-boot:run"
timeout /t 3 /nobreak

start "API Gateway (8080)" cmd /k "cd api-gateway && mvn spring-boot:run"

echo.
echo All services are starting...
echo.
echo API Gateway: http://localhost:8080
echo Restaurant Service: http://localhost:8081
echo Order Service: http://localhost:8082
echo Delivery Service: http://localhost:8083
echo Notification Service: http://localhost:8084
echo.
