@echo off
echo ========================================
echo    БАНКОВСКАЯ СИСТЕМА - ЗАПУСК
echo ========================================
echo.

echo Проверка Docker...
docker --version >nul 2>&1
if %errorlevel% neq 0 (
    echo ОШИБКА: Docker не установлен или не запущен!
    echo Пожалуйста, установите Docker Desktop и запустите его.
    pause
    exit /b 1
)

echo Docker найден. Запуск системы...
echo.

echo Остановка существующих контейнеров...
docker-compose down

echo Сборка и запуск всех сервисов...
docker-compose up --build -d

echo.
echo ========================================
echo    СИСТЕМА ЗАПУЩЕНА!
echo ========================================
echo.
echo Доступные сервисы:
echo - API Gateway: http://localhost:8080
echo - Account Service: http://localhost:8081
echo - Transaction Service: http://localhost:8082
echo - Card Service: http://localhost:8083
echo - Product Service: http://localhost:8085
echo - Banking Terminal: http://localhost:8084
echo - PostgreSQL: localhost:5432
echo - Redis: localhost:6379
echo - Prometheus: http://localhost:9090
echo - Grafana: http://localhost:3000
echo.
echo Для запуска терминала выполните:
echo java -jar banking-terminal/target/banking-terminal-1.0.0.jar
echo.
echo Для остановки системы выполните:
echo docker-compose down
echo.
pause
