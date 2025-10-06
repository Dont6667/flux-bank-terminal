@echo off
echo ========================================
echo    ПРОВЕРКА СИСТЕМЫ
echo ========================================
echo.

echo Проверка Docker контейнеров...
docker-compose ps

echo.
echo Проверка доступности сервисов...

echo.
echo API Gateway (http://localhost:8080/actuator/health):
curl -s http://localhost:8080/actuator/health | findstr "UP" >nul
if %errorlevel% equ 0 (
    echo ✅ API Gateway - OK
) else (
    echo ❌ API Gateway - ОШИБКА
)

echo.
echo Account Service (http://localhost:8081/actuator/health):
curl -s http://localhost:8081/actuator/health | findstr "UP" >nul
if %errorlevel% equ 0 (
    echo ✅ Account Service - OK
) else (
    echo ❌ Account Service - ОШИБКА
)

echo.
echo Transaction Service (http://localhost:8082/actuator/health):
curl -s http://localhost:8082/actuator/health | findstr "UP" >nul
if %errorlevel% equ 0 (
    echo ✅ Transaction Service - OK
) else (
    echo ❌ Transaction Service - ОШИБКА
)

echo.
echo Card Service (http://localhost:8083/actuator/health):
curl -s http://localhost:8083/actuator/health | findstr "UP" >nul
if %errorlevel% equ 0 (
    echo ✅ Card Service - OK
) else (
    echo ❌ Card Service - ОШИБКА
)

echo.
echo Product Service (http://localhost:8085/actuator/health):
curl -s http://localhost:8085/actuator/health | findstr "UP" >nul
if %errorlevel% equ 0 (
    echo ✅ Product Service - OK
) else (
    echo ❌ Product Service - ОШИБКА
)

echo.
echo Prometheus (http://localhost:9090):
curl -s http://localhost:9090 >nul
if %errorlevel% equ 0 (
    echo ✅ Prometheus - OK
) else (
    echo ❌ Prometheus - ОШИБКА
)

echo.
echo Grafana (http://localhost:3000):
curl -s http://localhost:3000 >nul
if %errorlevel% equ 0 (
    echo ✅ Grafana - OK
) else (
    echo ❌ Grafana - ОШИБКА
)

echo.
echo ========================================
echo    ПРОВЕРКА ЗАВЕРШЕНА
echo ========================================
echo.
echo Для просмотра логов выполните:
echo docker-compose logs -f [service-name]
echo.
pause
